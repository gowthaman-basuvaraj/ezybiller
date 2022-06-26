package ezybiller

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.int
import ezybiller.models.*
import gowthaman.info.javalin.vue.AutoReloadVuePlugin
import gowthaman.info.javalin.vue.ReloadVueRender
import io.javalin.Javalin
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.core.compression.CompressionStrategy
import io.javalin.http.*
import io.javalin.http.staticfiles.Location
import io.javalin.http.util.ContextUtil.isLocalhost
import io.javalin.plugin.json.JavalinJackson
import io.javalin.plugin.rendering.vue.JavalinVue
import io.javalin.plugin.rendering.vue.VueComponent
import io.javalin.plugin.rendering.vue.VueRenderer
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.HttpClients
import org.slf4j.LoggerFactory
import java.io.File

object Application {

    class App : CliktCommand() {
        private val port: Int by option(help = "port to run").int().required()
        private val dev: Boolean by option(help = "is dev?").flag()


        private val logger = LoggerFactory.getLogger("App")
        override fun run() {

            val app = Javalin.create {
                it.defaultContentType = "application/json"
                it.compressionStrategy(CompressionStrategy.NONE)
                it.jsonMapper(JavalinJackson(DB.om))
                it.enableCorsForAllOrigins()

                JavalinVue.isDevFunction = { dev }

                val staticFolder = System.getProperty("user.dir") + "/src/main/resources/static"
                val vueFolder = System.getProperty("user.dir") + "/src/main/resources/vue"
                logger.warn("Dev?[$dev] Folder[$staticFolder] Exists?[${File(staticFolder).exists()}]")
                if (dev) {
                    it.addStaticFiles(staticFolder, Location.EXTERNAL)
                } else {
                    it.addStaticFiles("/static", Location.CLASSPATH)

                }
                if (dev) {
                    it.registerPlugin(AutoReloadVuePlugin(File(vueFolder), File(staticFolder)))
                }
                it.accessManager { handler, ctx, routeRoles ->

                    if (routeRoles.isNotEmpty()) {
                        val header = "Authorization"
                        val authToken = ctx.cookie("authToken")
                            ?: ctx.queryParam(header)
                            ?: ctx.header(header)

                        val path = ctx.path()
                        logger.warn("Path[$path] AT?[$authToken]")
                        if (authToken == null &&
                            (path.startsWith("/app") || path.startsWith("/admin"))
                        ) {
                            throw LoginRequired
                        }


                        val claims = Login.parseJWT(authToken ?: throw UnauthorizedResponse("auth missing for $path"))


                        val appRole = claims.role

                        if (!routeRoles.contains(appRole)) {
                            throw UnauthorizedResponse("not allowed")
                        }

                        if (appRole != AppRole.SUPER_ADMIN) {
                            val u = DB.findUser(claims.mobile) ?: throw UnauthorizedResponse("user missing")
                            DB.setWhom(
                                Whom(
                                    mobile = u.mobile,
                                    id = u.id,
                                    tenantId = u.tenant.id,
                                    admin = u.admin,
                                    role = appRole
                                )
                            )
                        } else {
                            DB.setWhom(
                                Whom(
                                    mobile = claims.mobile,
                                    id = 0L,
                                    tenantId = 0L,
                                    admin = true,
                                    role = AppRole.SUPER_ADMIN
                                )
                            )
                        }


                    }
                    handler.handle(ctx)
                }
            }

            JavalinVue.stateFunction = {
                //default state function
                mapOf(
                    "state" to "global",
                    "whom" to DB.getWhom()
                )
            }

            app.routes {
                get("/") {
                    //todo: make a static page
                }
                get("/login", vue("login"))
                get("/logout", vue("logout"))
                path("/admin") {
                    get("") { it.redirect("/admin/tenants") }
                    get("/tenants", vue("tenants"), AppRole.SUPER_ADMIN)
                    get("/users", vue("users"), AppRole.SUPER_ADMIN)
                }
                path("/app") {
                    get("", vue("home"), AppRole.AUTH, AppRole.ADMIN)
                    get("/catalog", vue("items"), AppRole.AUTH, AppRole.ADMIN)
                    get("/customer", vue("customers"), AppRole.AUTH, AppRole.ADMIN)
                    get("/billing", vue("bills"), AppRole.AUTH, AppRole.ADMIN)
                    get("/setting", vue("settings"), AppRole.ADMIN)
                }


                path("/auth") {
                    post("/get") {
                        val b = it.bodyAsClass<Login>()
                        val otp = RandomString.generate(4)

                        jedis.sadd(b.otpKey(), otp)
                        //send otp

                        logger.warn("Host[${it.host()}] OTP for Login ${b.m} = $otp")
                        if (!it.isLocalhost()) {
                            HttpClients.createDefault()
                                .use { http ->
                                    http.execute(
                                        HttpGet(
                                            "https://2factor.in/API/V1/eadb740b-f1c1-11ea-9fa5-0200cd936042/SMS/${b.m}/$otp/EZYBILLER"
                                        )
                                    )
                                }
                        }

                        it.json(mapOf("status" to true))

                    }
                    post("/validate") {
                        val b = it.bodyAsClass<Login>()
                        if (jedis.smembers(b.otpKey()).contains(b.otp)) {
                            jedis.del(b.otpKey())
                            val u = if (b.isSuperAdmin()) User() else DB.findUser(b.m)
                                ?: throw UnauthorizedResponse("user missing")
                            val jwt = b.makeJwt(u)

                            it.json(mapOf("authToken" to jwt))
                                .cookie("authToken", jwt)

                        } else {
                            throw BadRequestResponse("otp mismatch")
                        }
                        //validate otp
                    }
                }

                //admin-apis
                before("/admin-api/*") {
                    //check admin auth
                }
                path("/admin-api") {
                    path("/tenants") {
                        get("") {
                            it.json(DB.getTenants())
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Tenant>())
                        }
                    }
                    path("/users") {
                        get("") {
                            it.json(DB.getAllUsers())
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<User>())
                        }
                    }
                }


                //user-apis
                before("/api/*") {
                    //check auth?
                    val jwt =
                        (it.header("Authorization")
                            ?: it.cookie("Authorization")
                            ?: it.cookie("authToken")
                            ?: it.queryParam("Authorization")
                            ?: throw UnauthorizedResponse())
                    val l = Login.parseJWT(jwt)
                    DB.setWhom(l)
                }
                path("/api") {
                    get("/me") {
                        it.json(
                            DB.findUser(id = DB.getWhom().id) ?: throw NotFoundResponse()
                        )
                    }
                    get("/dashboard") {}
                    path("/categories") {
                        get("") {
                            it.json(DB.findList(Category::class.java))
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Category>())
                        }
                    }
                    path("/products") {
                        get("") {
                            it.json(DB.findProducts(it.queryParam("category_id")?.toLongOrNull()))
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Product>())
                        }
                    }
                    path("/invoices") {
                        post("/q") {
                            val invSearch = it.bodyAsClass<DB.InvoiceDB.InvoiceSearch>()

                            it.json(
                                DB.InvoiceDB.getInvoices(invSearch)
                            )
                        }
                        post("") {
                            DB.InvoiceDB.saveInvoice(it.bodyAsClass<Invoice>())
                        }
                    }
                    path("/users") {
                        get("") {
                            it.json(DB.findList(User::class.java))
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Product>())
                        }
                    }
                    path("/stores") {
                        get("") {
                            it.json(DB.findList(Store::class.java))
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Store>())
                        }
                    }
                    path("/customers") {
                        get("") {
                            it.json(DB.findList(Customer::class.java))
                        }
                        post("") {
                            DB.saveModel(it.bodyAsClass<Customer>())
                        }
                    }
                }
            }

            app.exception(LoginRequired::class.java) { _, ctx -> ctx.redirect("/login") }

            app.start(port)
        }


        private fun vue(c: String) = VueComponent(c, renderer = if (dev) ReloadVueRender() else VueRenderer())
    }

    @JvmStatic
    fun main(args: Array<String>) {
        App().main(args)
    }
}

object LoginRequired : Exception()