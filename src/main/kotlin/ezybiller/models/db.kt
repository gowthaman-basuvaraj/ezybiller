package ezybiller.models

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.ebean.DatabaseFactory
import io.ebean.config.DatabaseConfig

object DB {

    val om = jacksonObjectMapper()

    val db = DatabaseFactory.create(
        DatabaseConfig().apply {
            loadFromProperties()
            addPackage("ezybiller.models")
            isDefaultServer = true
        }
    )

    fun getTenants() = db.find(Tenant::class.java).findList()
    fun saveTenant(t: Tenant) = t.save()
}