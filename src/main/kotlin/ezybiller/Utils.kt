package ezybiller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import ezybiller.models.User
import ezybiller.models.Whom
import io.javalin.Javalin
import io.javalin.core.plugin.Plugin
import io.javalin.core.plugin.PluginLifecycleInit
import io.javalin.core.security.RouteRole
import io.javalin.http.Context
import io.javalin.http.UnauthorizedResponse
import io.javalin.http.sse.SseClient
import io.javalin.plugin.rendering.vue.VueRenderer
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.aeonbits.owner.Config
import org.aeonbits.owner.ConfigFactory
import org.aeonbits.owner.Reloadable
import org.slf4j.LoggerFactory
import redis.clients.jedis.JedisPooled
import java.io.File
import java.io.IOException
import java.nio.file.FileSystems
import java.nio.file.StandardWatchEventKinds.*
import java.nio.file.WatchKey
import java.security.SecureRandom
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread


enum class AppRole : RouteRole {
    ANON, AUTH, SUPER_ADMIN, ADMIN
}

const val SIGN_KEY = "TheLandOfMakeBelieve-BugsFizz-StarsInYourEyesLittleOne-2022"

data class Login(val m: String, val otp: String = "") {
    fun makeJwt(u: User): String = Jwts.builder()
        .addClaims(
            Whom(
                mobile = m,
                admin = ((m == appConfig.superAdminMobile()) || u.admin),
                role = if (m == appConfig.superAdminMobile()) AppRole.SUPER_ADMIN else if (u.admin) AppRole.ADMIN else AppRole.AUTH,
                tenantId = if (m == appConfig.superAdminMobile()) 0L else u.tenant.id,
                id = if (m == appConfig.superAdminMobile()) 0L else u.id
            ).asMap()
        )
        .signWith(Keys.hmacShaKeyFor(SIGN_KEY.toByteArray()))
        .compact()


    fun otpKey() = "OTP:${m}"

    fun isSuperAdmin() = m == appConfig.superAdminMobile()

    companion object {
        private val logger = LoggerFactory.getLogger("Login")
        fun parseJWT(j: String): Whom {
            val claims =
                Jwts.parserBuilder().setSigningKey(Keys.hmacShaKeyFor(SIGN_KEY.toByteArray())).build().parseClaimsJws(j)

            val b = claims.body as Map<String, Any>
            logger.warn("for $j => $b")
            return Whom(
                role = AppRole.valueOf((b["role"] as String?) ?: throw UnauthorizedResponse("role missing")),
                tenantId = (b["tenantId"] as Int?)?.toLong() ?: throw UnauthorizedResponse("tenantId missing"),
                id = (b["id"] as Int?)?.toLong() ?: throw UnauthorizedResponse("id missing"),
                admin = b["admin"] as Boolean? ?: throw UnauthorizedResponse("admin missing"),
                mobile = b["mobile"] as String? ?: throw UnauthorizedResponse("mobile missing"),
            )
        }
    }
}


class ReloadVueRender() : VueRenderer() {
    override fun preRender(layout: String, ctx: Context) = layout // no changes by default
    override fun postRender(layout: String, ctx: Context) =
        layout + "<script src='/js/reload.js'></script>" // no changes by default
}

data class FileChanged(
    val c: Boolean = false,
    val f: String = ""
)

class AutoReloadVuePlugin(private val vueFilesFolder: File) : Plugin, PluginLifecycleInit {

    companion object {
        private val fileChanged = AtomicReference<FileChanged>(FileChanged())
        private val om = jacksonObjectMapper()
        private val logger = LoggerFactory.getLogger("AutoReload")
        private val sessions = arrayListOf<SseClient>()
    }

    override fun apply(app: Javalin) {
        app.sse("/reload") {
            logger.warn("SSE Opened -> $it")
            sessions.add(it)

            it.onClose {
                logger.warn("SSE Closed -> $it")
                sessions.remove(it)
            }
        }
    }

    override fun init(app: Javalin) {
        startWatcher(vueFilesFolder)
        vueFilesFolder
            .listFiles { f -> f.isDirectory }
            ?.forEach {
                startWatcher(it)
            }


        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate({

            try {
                val fc = fileChanged.get()
                if (fc.c) {
                    logger.warn("Will Send Events => ${fc.f} -> ${sessions.size}")
                    val remove = arrayListOf<SseClient>()
                    sessions.forEach {
                        try {
                            it.sendEvent(om.writeValueAsString(fc))
                        } catch (e: Exception) {
                            logger.warn("Exception in sending to $it ${e.message}")
                            remove.add(it)
                        }
                    }

                    sessions.removeAll(remove.toSet())
                    fileChanged.set(FileChanged())
                }
            } catch (e: Exception) {
                logger.warn("Exception in sending to sse", e)
            }

        }, 500, 500, TimeUnit.MILLISECONDS)

    }

    private fun startWatcher(f: File) {
        thread(start = true) {
            try {
                logger.warn("${f.absolutePath} Exists? ${f.exists()}")
                val dir = f.toPath()
                val watcher = FileSystems.getDefault().newWatchService()

                dir.register(
                    watcher,
                    ENTRY_CREATE,
                    ENTRY_DELETE,
                    ENTRY_MODIFY
                )

                var key: WatchKey
                while (watcher.take().also { key = it } != null) {
                    for (event in key.pollEvents()) {
                        val fileName = "${event.context()}"
                        logger.warn("FileChanged @ $f --> ${event.count()} -> $fileName")
                        if (!fileName.endsWith("~")) {
                            fileChanged.set(FileChanged(true, fileName))
                        }
                    }
                    key.reset()
                }
            } catch (x: IOException) {
                System.err.println(x)
            }
        }
    }

}


@Config.Sources(
    "file:///var/tmp/ezy-biller.conf"
)
@Config.HotReload()
interface AppConfig : Config, Reloadable {
    @Config.Key("app.super_admin.mobile")
    @Config.DefaultValue("9844816712")
    fun superAdminMobile(): String
}

object RandomString {
    private const val ALPHABET = "0123456789"
    private val RANDOM = SecureRandom()

    fun generate(count: Int): String {
        val sb = StringBuilder()
        for (i in 0 until count) {
            sb.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)])
        }
        return sb.toString()
    }
}

val jedis = JedisPooled()
val appConfig = ConfigFactory.create(AppConfig::class.java)