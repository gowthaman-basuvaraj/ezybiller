package ezybiller

import ezybiller.models.User
import ezybiller.models.Whom
import io.javalin.core.security.RouteRole
import io.javalin.http.UnauthorizedResponse
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.aeonbits.owner.Config
import org.aeonbits.owner.ConfigFactory
import org.aeonbits.owner.Reloadable
import org.slf4j.LoggerFactory
import redis.clients.jedis.JedisPooled
import java.security.SecureRandom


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