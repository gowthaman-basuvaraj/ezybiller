package ezybiller

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.int
import e2e.upload.FileUpload
import ezybiller.models.*
import gowthaman.info.javalin.vue.AutoReloadVuePlugin
import gowthaman.info.javalin.vue.AutoReloadVuePlugin.Companion.reloadableVue
import io.javalin.Javalin
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.core.compression.CompressionStrategy
import io.javalin.http.*
import io.javalin.http.staticfiles.Location
import io.javalin.http.util.ContextUtil.isLocalhost
import io.javalin.plugin.json.JavalinJackson
import io.javalin.plugin.rendering.vue.JavalinVue
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.HttpClients
import org.apache.http.util.EntityUtils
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
                    it.render("index.jte")
                }
                get("/login", reloadableVue("login", dev))
                get("/logout", reloadableVue("logout", dev))
                path("/admin") {
                    get("") { it.redirect("/admin/tenants") }
                    get("/tenants", reloadableVue("tenants", dev), AppRole.SUPER_ADMIN)
                    get("/users", reloadableVue("users", dev), AppRole.SUPER_ADMIN)
                    get("/stores", reloadableVue("stores", dev), AppRole.SUPER_ADMIN)
                }
                path("/app") {
                    get("", reloadableVue("home", dev), AppRole.AUTH, AppRole.ADMIN)
                    get("/catalog", reloadableVue("items", dev), AppRole.AUTH, AppRole.ADMIN)
                    get("/customer", reloadableVue("customers", dev), AppRole.AUTH, AppRole.ADMIN)
                    get("/billing", reloadableVue("bills", dev), AppRole.AUTH, AppRole.ADMIN)
                    get("/setting", reloadableVue("settings", dev), AppRole.ADMIN)
                }


                path("/auth") {
                    post("/get") {
                        val b = it.bodyAsClass<Login>()
                        val otp = RandomString.generate(4)

                        jedis.sadd(b.otpKey(), otp)
                        //send otp

                        logger.warn("Host[${it.host()}] OTP for Login ${b.m} = $otp")
                        if (!dev) {
                            HttpClients.createDefault()
                                .use { http ->
                                    http.execute(
                                        HttpGet(
                                            "https://2factor.in/API/V1/eadb740b-f1c1-11ea-9fa5-0200cd936042/SMS/${b.m}/$otp/EZYBILLER"
                                        )
                                    ).use {
                                        logger.warn("Send OTP Response ${EntityUtils.toString(it.entity)}")
                                    }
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
                            it.json(DB.saveModel(it.bodyAsClass<Tenant>()))
                        }
                    }
                    path("/users") {
                        get("") {
                            it.json(DB.getAllUsers())
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<User>()))
                        }
                    }
                    path("/stores") {
                        get("") {
                            it.json(DB.getAllStores())
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Store>()))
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
                    get("/print") {
                        val id = it.queryParam("id")?.toLongOrNull() ?: throw BadRequestResponse()
                        val invoice = (DB.findModel(Invoice::class.java, id) as Invoice?) ?: throw BadRequestResponse()
                        it.render(
                            "print.jte",
                            mapOf(
                                "invoice" to invoice,
                                "tenant" to DB.findModel(Tenant::class.java, DB.getWhom().tenantId!!) as Tenant
                            )
                        )
                    }
                    get("/dashboard") {}
                    path("/categories") {
                        get("") {
                            it.json(DB.findList(Category::class.java))
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Category>()))
                        }
                    }
                    path("/products") {
                        get("") {
                            it.json(DB.findProducts(it.queryParam("category_id")?.toLongOrNull()))
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Product>()))
                        }
                    }
                    path("/invoices") {
                        get("") {

                            it.json(
                                DB.InvoiceDB.getInvoices(
                                    DB.InvoiceDB.InvoiceSearch(
                                        limit = it.queryParam("limit")?.toIntOrNull() ?: 20,
                                        order = it.queryParam("order") ?: "invoiceNo",
                                        orderBy = it.queryParam("orderBy") ?: "desc"
                                    )
                                )
                            )
                        }
                        post("/q") {
                            val invSearch = it.bodyAsClass<DB.InvoiceDB.InvoiceSearch>()

                            it.json(
                                DB.InvoiceDB.getInvoices(invSearch)
                            )
                        }
                        post("") {
                            it.json(DB.InvoiceDB.saveInvoice(it.bodyAsClass()))
                        }
                    }
                    path("/users") {
                        get("") {
                            it.json(DB.findList(User::class.java))
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Product>()))
                        }
                    }
                    path("/stores") {
                        get("") {
                            it.json(DB.findList(Store::class.java))
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Store>()))
                        }
                    }
                    path("/customers") {
                        get("") {
                            it.json(DB.findList(Customer::class.java))
                        }
                        post("") {
                            it.json(DB.saveModel(it.bodyAsClass<Customer>()))
                        }
                    }

                    post("/file") { ctx ->
                        val f = ctx.uploadedFile("file") ?: throw BadRequestResponse()

                        File("/tmp", f.filename).let {
                            it.writeBytes(f.content.readBytes())

                            val url = fu.upload(it, it.absolutePath)

                            ctx.json(mapOf("name" to url))
                        }

                    }
                }
            }

            app.exception(LoginRequired::class.java) { _, ctx -> ctx.redirect("/login") }

            app.start(port)
        }

        private val fu = FileUpload("PMTNFV4YUU9PG707TQRR", "PDVRTGWVQJSD5SK1RB7YCGIAETSCVZG4LCLBN2VK", "ezy-biller")


    }

    @JvmStatic
    fun main(args: Array<String>) {
        App().main(args)
    }
}

object LoginRequired : Exception()