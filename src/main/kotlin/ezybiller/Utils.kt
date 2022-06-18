package ezybiller

import ezybiller.models.User
import io.javalin.core.security.RouteRole
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.aeonbits.owner.Config
import org.aeonbits.owner.ConfigFactory
import org.aeonbits.owner.Reloadable
import redis.clients.jedis.JedisPooled
import java.security.SecureRandom

fun String.parseJwt(): Claims {
    return Jwts.parserBuilder()
        .setSigningKey(Keys.hmacShaKeyFor(SIGN_KEY.toByteArray()))
        .build().parseClaimsJws(this).body
}

enum class AppRole : RouteRole {
    ANON, AUTH, SUPER_ADMIN, ADMIN
}

const val SIGN_KEY = "TheLandOfMakeBelieve-BugsFizz-StarsInYourEyesLittleOne-2022"

data class Login(val m: String, val otp: String = "") {
    fun makeJwt(u: User) = Jwts.builder()
        .addClaims(
            mapOf(
                "mobile" to m,
                "role" to if (m == appConfig.superAdminMobile()) AppRole.SUPER_ADMIN else if (u.admin) AppRole.ADMIN else AppRole.AUTH,
                "tenantId" to if (m == appConfig.superAdminMobile()) 0L else u.tenant.id
            )
        )
        .signWith(Keys.hmacShaKeyFor(SIGN_KEY.toByteArray()))
        .compact()


    fun otpKey() = "OTP:${m}"

    fun isSuperAdmin() = m == appConfig.superAdminMobile()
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