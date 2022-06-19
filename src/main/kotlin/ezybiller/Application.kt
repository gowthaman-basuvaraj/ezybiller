package ezybiller

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.int
import ezybiller.models.DB
import ezybiller.models.Tenant
import ezybiller.models.User
import io.javalin.Javalin
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.core.compression.CompressionStrategy
import io.javalin.http.BadRequestResponse
import io.javalin.http.UnauthorizedResponse
import io.javalin.http.staticfiles.Location
import io.javalin.http.util.ContextUtil.isLocalhost
import io.javalin.plugin.json.JavalinJackson
import io.javalin.plugin.rendering.vue.JavalinVue
import io.javalin.plugin.rendering.vue.VueComponent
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
                val staticFldr = System.getProperty("user.dir") + "/src/main/resources/static"
                logger.warn("Dev?[$dev] Folder[$staticFldr] Exists?[${File(staticFldr).exists()}]")

                if (dev) {
                    it.addStaticFiles(staticFldr, Location.EXTERNAL)
                } else {
                    it.addStaticFiles("/static", Location.CLASSPATH)

                }
                it.accessManager { handler, ctx, routeRoles ->

                    if (routeRoles.isNotEmpty()) {
                        val header = "Authorization"
                        val authToken = ctx.cookie("authToken")
                            ?: ctx.queryParam(header)
                            ?: ctx.header(header)
                            ?: throw UnauthorizedResponse("auth missing for ${ctx.path()}")


                        val claims = authToken.parseJwt()
                        val mobile = (claims["mobile"] as String?) ?: throw UnauthorizedResponse("mobile missing")
                        val role = (claims["role"] as String?) ?: throw UnauthorizedResponse("role missing")

                        val appRole = AppRole.valueOf(role)

                        if (!routeRoles.contains(appRole)) throw UnauthorizedResponse("not allowed")

                        if (appRole != AppRole.SUPER_ADMIN) {
                            val u = DB.findUser(mobile) ?: throw UnauthorizedResponse("user missing")
                        }


                    }
                    handler.handle(ctx)
                }
            }

            JavalinVue.stateFunction = {
                //default state function
                mapOf("state" to "global")
            }

            app.routes {
                get("/") {}

                get("/login", VueComponent("login"))
                path("/admin") {
                    get("") { it.redirect("/admin/tenants") }
                    get("/tenants", VueComponent("tenants"), AppRole.SUPER_ADMIN)
                    get("/users", VueComponent("users"), AppRole.SUPER_ADMIN)
                }
                path("/app") {
                    get("", VueComponent("dashboard"), AppRole.AUTH)
                    get("/catalog", VueComponent("catalog"), AppRole.AUTH)
                    get("/customer", VueComponent("customer"), AppRole.AUTH)
                    get("/billing", VueComponent("billing"), AppRole.AUTH)
                    get("/setting", VueComponent("setting"), AppRole.ADMIN)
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
                            it.bodyAsClass<Tenant>().save()
                        }
                    }
                    path("/users") {
                        get("") {
                            it.json(DB.getAllUsers())
                        }
                        post("") {
                            it.bodyAsClass<User>().save()
                        }
                    }
                }


                //user-apis
                before("/api/*") {
                    //check auth?
                }
                path("/api") {
                    get("/me") {}
                    get("/dashboard") {}
                    path("/categories") {
                        get("") {}
                        post("") {}
                    }
                    path("/products") {
                        get("") {}
                        post("") {}
                    }
                    path("/invoices") {
                        get("") {}
                        post("") {}
                    }
                    path("/users") {
                        get("") {}
                        post("") {}
                    }
                    path("/stores") {
                        get("") {}
                        post("") {}
                    }
                    path("/customers") {
                        get("") {}
                        post("") {}
                    }
                }
            }


            app.start(port)
        }

    }

    @JvmStatic
    fun main(args: Array<String>) {
        App().main(args)
    }
}