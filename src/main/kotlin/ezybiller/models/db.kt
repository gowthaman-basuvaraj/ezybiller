package ezybiller.models

import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import ezybiller.AppRole
import ezybiller.models.query.QUser
import io.ebean.DatabaseFactory
import io.ebean.config.DatabaseConfig
import io.ebean.config.TenantMode
import java.time.LocalDate
import kotlin.reflect.full.memberProperties

data class Whom(
    val mobile: String,
    val id: Long,
    val tenantId: Long?,
    val admin: Boolean,
    val role: AppRole
) {

    fun asMap(): Map<String, Any?> {
        val props = Whom::class.memberProperties.associateBy { it.name }
        return props.keys.associateWith { props[it]?.get(this) }
    }

}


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

    val om = jacksonObjectMapper().apply {
        findAndRegisterModules()
        disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    }

    private val db = DatabaseFactory.create(
        DatabaseConfig().apply {
            loadFromProperties()

            addPackage("ezybiller.models")

            isDefaultServer = true
            tenantMode = TenantMode.PARTITION

            setCurrentUserProvider { whom.get().id }
            setCurrentTenantProvider {
                whom.get().tenantId.run {
                    if (this == 0L) null
                    else this
                }
            }

            objectMapper = om
        }
    )

    fun getTenants() = db.find(Tenant::class.java).findList()
    fun getAllUsers() = db.find(User::class.java).findList()
    fun getAllStores() = db.find(Store::class.java).findList()

    fun findUser(m: String? = null, id: Long? = null) =
        if (m != null) QUser().mobile.eq(m).findOne()
        else if (id != null) db.find(User::class.java, id)
        else null


    fun saveModel(c: Base): Base {
        if (c.id == 0L) c.save()
        else c.update()
        return c
    }

    fun findList(b: Class<out Base>) = db.find(b).findList()

    fun findProducts(c: Long? = null) =
        if (c == null) db.find(Product::class.java).findList()
        else db.find(Product::class.java)
            .where()
            .eq("category.id", c)
            .findList()


    object InvoiceDB {

        data class InvoiceSearch(
            val from: LocalDate? = null,
            val to: LocalDate? = null,
            val customer: Long? = null,
            val store: Long? = null,
            var limit: Int? = null,
            val order: String = "invoiceNo",
            val orderBy: String = "desc"
        )

        fun getInvoices(s: InvoiceSearch): MutableList<Invoice> {

            var q = db.find(Invoice::class.java).where()
            if (s.from != null) {
                q = q.ge("invoiceDate", s.from)
            }
            if (s.to != null) {
                q = q.le("invoiceDate", s.to)
            }
            if (s.from == null && s.to == null && s.limit == null) {
                q = q.between("invoiceDate", LocalDate.now().minusDays(7), LocalDate.now().plusDays(1))
            }
            if (s.customer != null) {
                q = q.eq("customer", db.find(Customer::class.java, s.customer))
            }
            if (s.store != null) {
                q = q.eq("store", db.find(Store::class.java, s.store))
            }

            q = q.orderBy("${s.order} ${s.orderBy}")

            if (s.limit != null) {
                q = q.setMaxRows(s.limit!!)
            }
            return q.findList()

        }

        fun saveInvoice(i: Invoice): Invoice {
            db.beginTransaction().use {
                val fy = getCurrFY()

                if (i.id == 0L) {
                    val lastInv = db.find(Invoice::class.java)
                        .where()
                        .eq("fy", fy)
                        .eq("invoiceType", i.invoiceType)
                        .eq("store.id", i.store.id)
                        .orderBy("invoiceNo desc")
                        .setMaxRows(1)
                        .findList()

                    i.fy = fy
                    i.invoiceNo = (lastInv.firstOrNull()?.invoiceNo ?: 0) + 1
                    i.sInvoiceNo =
                        if (i.gst) "GST/${i.invoiceNo.toString().padStart(4, '0')}"
                        else i.invoiceNo.toString()

                    i.save()
                } else {
                    i.update()
                }

                it.commit()
            }
            return i
        }
    }

    fun getCurrFY(): String {

        //if date after apr-01, then curr-year and next year
        val dt = LocalDate.now()
        return getFYForDate(dt)

    }

    private fun getFYForDate(dt: LocalDate): String {
        val m = dt.monthValue
        val y = dt.year

        return if (m >= 4) {
            "$y-${y + 1}"
        } else {
            "${y - 1}-$y"
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {


        val dt = LocalDate.parse("2022-04-01")
        (0..11).forEach {
            val md = dt.plusMonths(it.toLong())
            println("$md => ${getFYForDate(md)}")
        }
    }

    fun findModel(java: Class<out Base>, id: Long) = db.find(java, id)
}