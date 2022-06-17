package ezybiller

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.int
import ezybiller.models.DB
import io.javalin.Javalin
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.core.compression.CompressionStrategy
import io.javalin.plugin.json.JavalinJackson

object Application {

    class App : CliktCommand() {
        private val port: Int by option(help = "port to run").int().required()

        override fun run() {

            val app = Javalin.create {
                it.defaultContentType = "application/json"
                it.compressionStrategy(CompressionStrategy.NONE)
                it.jsonMapper(JavalinJackson(DB.om))
                it.enableCorsForAllOrigins()
            }

            app.routes {
                get("/") {}
                path("/admin") {
                    get("/login") {}
                    get("/tenants") {}
                    get("/users") {}
                    get("/products") {}
                    get("/categories") {}
                    get("/invoices") {}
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