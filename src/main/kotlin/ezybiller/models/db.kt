package ezybiller.models

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import ezybiller.AppRole
import ezybiller.models.query.QUser
import io.ebean.DatabaseFactory
import io.ebean.config.DatabaseConfig
import io.ebean.config.TenantMode

data class Whom(
    val mobile: String,
    val id: Long,
    val tenantId: Long?,
    val admin: Boolean,
    val role: AppRole
)

object DB {

    private val whom = object : ThreadLocal<Whom>() {
        override fun initialValue(): Whom {
            return Whom("", 0L, null, false, AppRole.ANON)
        }
    }

    fun setWhom(w: Whom) {
        whom.set(w)
    }

    fun getWhom() = whom.get()

    val om = jacksonObjectMapper()

    private val db = DatabaseFactory.create(
        DatabaseConfig().apply {
            loadFromProperties()

            addPackage("ezybiller.models")

            isDefaultServer = true
            tenantMode = TenantMode.PARTITION

            setCurrentUserProvider { whom.get().id }
            setCurrentTenantProvider { whom.get().tenantId }
        }
    )

    fun getTenants() = db.find(Tenant::class.java).findList()
    fun getAllUsers() = db.find(User::class.java).findList()

    fun findUser(m: String) = QUser().mobile.eq(m).findOne()
}