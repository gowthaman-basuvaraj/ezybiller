package ezybiller.models

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import ezybiller.models.query.QUser
import io.ebean.DatabaseFactory
import io.ebean.config.DatabaseConfig
import io.ebean.config.TenantMode

data class Whom(
    val mobile: String,
    val id: Long,
    val tenantId: Long?,
    val admin: Boolean
)

object DB {

    private val whom = object : ThreadLocal<Whom>() {
        override fun initialValue(): Whom {
            return Whom("", 0L, null, false)
        }
    }

    fun setWhom(w: Whom) {
        whom.set(w)
    }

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

    fun findUser(m: String) = QUser().mobile.eq(m).findOne()
}