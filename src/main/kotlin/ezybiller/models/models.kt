package ezybiller.models

import io.ebean.Model
import io.ebean.annotation.*
import io.ebean.dbmigration.DbMigration
import java.time.LocalDate
import java.time.LocalDateTime
import javax.persistence.*
import javax.persistence.Index


@MappedSuperclass
open class Base : Model() {

    @Id
    @GeneratedValue
    var id: Long = 0L

    @SoftDelete
    var deleted: Boolean = false

    @Version
    var version: Int = 0

    @WhenCreated
    var createdAt: LocalDateTime = LocalDateTime.now()

    @WhenModified
    var modifiedAt: LocalDateTime = LocalDateTime.now()

    @WhoCreated
    var createdBy: Long = 0

    @WhoModified
    var modifiedBy: Long = 0

    override fun save() {
        if (this.id == 0L) super.save()
        else super.update()
    }
}

@Entity
open class Tenant : Base() {
    var name: String = ""
    var mobile: String = ""
    var email: String = ""
    var address: String = ""
}

@MappedSuperclass
open class TenantBase : Base() {
    @ManyToOne
    @TenantId
    var tenant: Tenant = Tenant()
}

@Entity
open class Store : TenantBase() {
    var name: String = ""
}

@Entity
@Table(name = "users", indexes = [Index(name = "uniq_mob", columnList = "mobile", unique = true)])
open class User : TenantBase() {
    var name: String = ""
    var mobile: String = ""
    var admin: Boolean = false

    @DbArray
    var stores: List<Long> = emptyList()
}

@Entity
open class Customer : TenantBase() {
    var name: String = ""
    var mobile: String = ""
    var address: String = ""
}

@Entity
open class Category : TenantBase() {
    var name: String = ""

    @Column(columnDefinition = "text")
    var image: String = ""
}

data class ProductVariant(
    val name: String,
    val price: Double,
)

@Entity
open class Product : TenantBase() {
    var name: String = ""
    var uom: String = ""

    var purchase: Double = 0.0
    var taxPct: Double = 0.0

    @Column(columnDefinition = "text")
    var image: String = ""

    @ManyToOne
    var category: Category = Category()

    @DbJsonB
    var variants: List<ProductVariant> = emptyList()
}

enum class InvoiceType {
    QUOTATION, INVOICE
}

enum class CashCredit {
    CASH, CREDIT
}

@Entity
@io.ebean.annotation.Index(
    name = "uniq_inv_no",
    unique = true,
    columnNames = ["invoice_no", "fy", "tenant_id", "store_id", "invoice_type"]
)
open class Invoice : TenantBase() {

    @ManyToOne
    var customer: Customer = Customer()

    @ManyToOne
    var store: Store = Store()

    @Enumerated(EnumType.STRING)
    @DbDefault("QUOTATION")
    var invoiceType: InvoiceType = InvoiceType.QUOTATION

    @DbDefault("")
    var fy: String = ""
    var invoiceNo: Int = 0
    var sInvoiceNo: String = ""

    var invoiceDateTime: LocalDateTime = LocalDateTime.now()
    var invoiceDate: LocalDate = LocalDate.now()

    var gst: Boolean = false

    @DbDefault("CASH")
    @Enumerated(EnumType.STRING)
    var cashOrCredit: CashCredit = CashCredit.CASH

    var invoiceAmt: Double = 0.0
    var taxableAmt: Double = 0.0
    var taxAmt: Double = 0.0
    var discount: Double = 0.0

    @DbJsonB
    var lineItems: List<LineItem> = arrayListOf()
}

data class LineItem(
    val productId: Long,
    val variant: String,
    val qty: Double,
    val price: Double,
    val taxPct: Double = 0.0,
    val amount: Double = 0.0
) {
    @com.fasterxml.jackson.annotation.JsonIgnore
    fun product() = DB.findModel(Product::class.java, productId) as Product
}


object GenMigration {
    @JvmStatic
    fun main(args: Array<String>) {
        val dbMigration: DbMigration = DbMigration.create()
        dbMigration.setPlatform(Platform.POSTGRES)

        dbMigration.generateMigration()

    }
}
