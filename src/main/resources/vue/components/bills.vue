<template id="bills">
  <app-root>
    <div class="d-flex flex-column">
      <div class="d-flex flex-column flex-md-row justify-content-between mb-3 align-content-center align-items-center">
        <h3>Bills/Quotations</h3>
        <div class="d-flex justify-content-end">
          <div class="d-flex">
            <input class="font-control from-control-lg" v-model="s.from" placeholder="From Date" type="date">
            <input class="font-control ms-2 me-2 from-control-lg" v-model="s.to" placeholder="To Date" type="date">
            <div style="width: 200px" class="from-control-lg">
              <v-select v-model="s.customer" :reduce="c => c.id" :options="customers.data" label="name"></v-select>
            </div>
          </div>

          <div class="btn-group ms-3 btn-group-sm">
            <button class="btn btn-primary" @click="editBill(null)"
                    data-bs-toggle="modal" data-bs-target="#itemModal">
              <i class="fas fa-plus"></i> New Bill/Quote
            </button>
            <button class="btn btn-success" @click="loadBills">
              <i class="fas fa-sync"></i> Refresh
            </button>
            <button class="btn btn-danger" @click="clearSearch">
              <i class="fas fa-times"></i> Clear
            </button>
          </div>
        </div>
      </div>

      <hr>

      <div class="d-flex flex-column flex-md-row mt-3">
        <div class="card me-md-3 mb-3" v-for="it of filterItems">
          <div class="card-header d-flex justify-content-between py-3">
            <div>
                <span class="badge"
                      v-bind:class="{'bg-primary': it.invoiceType === 'QUOTATION', 'bg-success': it.invoiceType === 'INVOICE'}">
                {{ it.invoiceType }}
              </span>
              #{{ it.sinvoiceNo }}
            </div>
            <span>
              <i class="fas fa-calendar"></i>
              {{ it.invoiceDate }}
            </span>
          </div>

          <div class="card-body ">
            <div class="d-flex justify-content-between flex-column h-100">
              <div class="list-group list-group-flush">
                <div
                    class="py-3 list-group-item d-flex justify-content-between align-content-center align-items-center">
                  <span><i class="fas fa-user-circle"></i>   {{ it.customer.name }}</span>
                  <a style="text-decoration: none; color: inherit"
                     :href="'tel:+91' + it.customer.mobile">
                    <i class="fas fa-phone-circle"></i> <span class="ms-1">{{ it.customer.mobile }}</span>
                  </a>
                </div>
                <div class="py-3 list-group-item d-flex justify-content-between" v-for="(v, idx) of it.lineItems">
                  <div class="d-flex align-content-center align-items-center">
                    <span style="font-size: x-small" class="badge bg-primary me-2">{{ idx + 1 }}</span>
                    <span>{{ productName(v) }} x {{ v.qty }}</span>
                  </div>
                  <div class="ms-5">
                    <rupee>{{ v.amount }}</rupee>
                  </div>
                </div>
                <div class="py-3 list-group-item list-group-item-info d-flex justify-content-between"
                     v-if="it.discount > 0">
                  <div class="">
                    Discount
                  </div>
                  <div class="ms-5">
                    &dash; <rupee>{{ it.discount }}</rupee>
                  </div>
                </div>
              </div>
              <div class="mt-5 mb-3">
                <hr>
                <div class="d-flex justify-content-between">
                  <div class="badge"
                       v-bind:class="{'bg-warning': it.cashOrCredit === 'CREDIT', 'bg-success': it.cashOrCredit === 'CASH'}">
                    {{ it.cashOrCredit }}
                  </div>
                  <rupee>{{ it.invoiceAmt }}</rupee>
                </div>
              </div>
            </div>
          </div>
          <div class="card-footer d-flex justify-content-end">
            <div class="btn-group my-3">
              <a class="btn btn-success" :href="'/api/print/?id='+it.id" target="_blank">
                <i class="fas fa-print"></i> Print
              </a>
              <button class="btn btn-primary" @click="editBill(it)"
                      data-bs-toggle="modal" data-bs-target="#itemModal"
                      :disabled="!isAdmin">
                <i class="fas fa-edit"></i> Edit
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="modal" tabindex="-1" id="itemModal">
        <div class="modal-dialog modal-xl">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">Add/Edit Bill</h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
              <div class="row row-cols-1 row-cols-md-3">
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Store</label>
                    <select class="form-select" v-model="item.store.id">
                      <option v-for="s of stores.data" :value="s.id">{{ s.name }}</option>
                    </select>
                  </div>
                </div>
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Type</label>
                    <select class="form-select" v-model="item.invoiceType">
                      <option value="QUOTATION">QUOTATION</option>
                      <option value="INVOICE">INVOICE</option>
                    </select>
                  </div>
                </div>
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Cash Or Credit</label>
                    <select class="form-select" v-model="item.cashOrCredit">
                      <option value="CASH">CASH</option>
                      <option value="CREDIT">CREDIT</option>
                    </select>
                  </div>
                </div>
              </div>
              <div class="row row-cols-1 row-cols-md-3">
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Customer Phone</label>
                    <input type="text" v-model="cPhone" @input="createOrSaveCustomer"
                           :readonly="item.id"
                           class="form-control"/>
                  </div>
                </div>
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Customer Name</label>
                    <input type="text" v-model="cName"
                           :disabled="!item.customer.id"
                           :readonly="item.id"
                           @change="updateCustomer" class="form-control"/>
                  </div>
                </div>
                <div class="col">
                  <div class="form-group mb-3">
                    <label for="" class="form-label">Customer Address</label>
                    <input type="text" v-model="cAddress"
                           :disabled="!item.customer.id"
                           :readonly="item.id"
                           @change="updateCustomer" class="form-control"/>
                  </div>
                </div>
              </div>

              <table class="table">
                <tr>
                  <td>Product</td>
                  <td>Size</td>
                  <td>Price</td>
                  <td>Qty</td>
                  <td>Amount</td>
                  <td>
                    <button class="btn btn-outline-primary" @click="item.lineItems.push({qty: 1})">
                      <i class="fas fa-plus"></i>
                    </button>
                  </td>
                </tr>
                <tr v-for="(pv, idx) of item.lineItems">
                  <td>
                    <div style="width: 200px">
                      <v-select v-model="pv.productId" :options="products.data"
                                label="name" :reduce="p =>p.id"/>
                    </div>
                  </td>
                  <td>
                    <div style="width: 200px">
                      <v-select v-model="pv.variant" :options="variants[pv.productId]"
                                @input="updatePrice(pv)"
                                label="name" :reduce="p =>p.name"/>
                    </div>
                  </td>
                  <td>
                    <input type="number" step="any" class="form-control"
                           style="max-width: 100px"
                           :readonly="!isAdmin"
                           v-model="pv.price" @input="calcAmt(pv)"/>
                  </td>
                  <td>
                    <input type="number" step="any"
                           style="max-width: 100px"
                           @input="calcAmt(pv)"
                           class="form-control" v-model="pv.qty"/>
                  </td>
                  <td>
                    <input type="number" step="any" class="form-control"
                           style="max-width: 100px"
                           readonly
                           v-model="pv.amount"/>
                  </td>
                  <td>
                    <button class="btn btn-sm btn-danger"
                            @click="removeItem(idx)">
                      <i class="fas fa-times"></i>
                    </button>
                  </td>
                </tr>
                <tfoot>
                <tr>
                  <td colspan="3">
                    Discount
                  </td>
                  <td colspan="3">
                    <input class="form-control text-end form-control-lg" v-model="item.discount"
                           @input="calcNet"
                           type="number"/>
                  </td>
                </tr>
                <tr>
                  <td colspan="5">
                    Total
                  </td>
                  <td>
                    {{ item.invoiceAmt }}
                  </td>
                </tr>
                </tfoot>
              </table>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
              <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveItem"><i
                  class="fas fa-save"></i> Save Changes
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-root>
</template>
<script>
let newInvoice = (s) => {
  return {
    customer: {id: null},
    lineItems: [
      {qty: 1, price: 0, amount: 0}
    ],
    store: {id: s},
    invoiceType: 'QUOTATION',
    cashOrCredit: 'CASH',
    discount: 0
  }
}
Vue.component("bills", {
  template: "#bills",
  data() {
    return {
      search: '',
      products: new LoadableData("/api/products"),
      stores: new LoadableData("/api/stores"),
      customers: new LoadableData("/api/customers"),
      variants: {},
      item: newInvoice(null),
      bills: [],
      cPhone: '',
      cName: '',
      cAddress: '',
      s: {
        from: dayjs().add(-7, 'days').format("YYYY-MM-DD"),
        to: dayjs().format("YYYY-MM-DD"),
        customer: null
      }
    }
  },
  methods: {
    productName(pv) {
      let ps = this.products.data.filter(p => p.id === pv.productId)
      if (ps.length === 0) return ""
      let vs = ps[0].variants.filter(v => v.name === pv.variant)
      if (vs.length === 0) return ps[0].name
      return `${ps[0].name} (${vs[0].name})`
    },
    async loadBills() {
      this.bills = (await axios.post("/api/invoices/q", this.s)).data
    },
    async createOrSaveCustomer() {
      if (this.cPhone.length === 10) {
        let e = this.customers.data.filter(f => f.mobile === this.cPhone)
        if (e.length === 0) {
          let w = (await axios.post("/api/customers", {mobile: this.cPhone, name: ''})).data
          this.customers.refresh()
          this.item.customer.id = w.id
        } else {
          this.item.customer.id = e[0].id
          this.cName = e[0].name
          this.cAddress = e[0].address
        }
      }
    },
    async updateCustomer() {
      let e = this.customers.data.filter(f => f.mobile === this.cPhone)
      if (this.cName !== e[0].name) {
        let newC = Object.assign({}, e[0])
        newC.name = this.cName
        newC.address = this.cAddress
        await axios.post("/api/customers", newC)
        this.customers.refresh()
      }
    },
    async editBill(e) {
      this.item = Object.assign({}, e || newInvoice(this.stores.data[0].id))
      if (!e) {
        //for new invoices we reser
        this.cName = ''
        this.cPhone = ''
      } else {
        this.cName = this.item.customer.name
        this.cPhone = this.item.customer.mobile
      }
      if (Object.keys(this.variants).length === 0) {
        this.products.data.forEach(p => {
          this.variants[p.id] = p.variants
        })
      }
    },
    async updatePrice(pv) {
      setTimeout(() => {
        console.log('updatePrice', pv.productId, pv.variant)

        let ll = this.products.data.filter(p => p.id == pv.productId)
        if (ll.length === 1) {
          let lll = ll[0].variants.filter(v => v.name === pv.variant)

          if (lll.length === 1) {
            Vue.set(pv, 'price', lll[0].price)
          } else {
            console.warn('nomatch for ', pv.productId, pv.variant)
          }

          this.calcAmt(pv)

        } else {
          console.warn('nomatch for ', pv.productId)
        }
      }, 200)
    },
    async calcAmt(pv) {
      pv.amount = pv.qty * pv.price
      await this.calcNet()
    },
    async calcNet(){
      this.item.invoiceAmt = this.item.lineItems.map(f => f.amount || 0).reduce((a, b) => a + b, 0) - this.item.discount
    },
    async removeItem(idx) {
      this.item.lineItems.splice(idx, 1)
      await this.calcNet()
    },
    async saveItem() {
      await axios.post("/api/invoices", this.item)
      this.item = newInvoice(this.stores.data[0].id)
      await this.loadBills()
    },
    async clearSearch() {
      this.s = {from: dayjs().format("YYYY-MM-DD"), to: dayjs().format("YYYY-MM-DD"), customer: null}
      await this.loadBills()
    }
  },
  async created() {
    await this.loadBills()
  },
  computed: {
    filterItems() {
      return this.bills
    },
    isAdmin() {
      return this.$javalin.state.whom.admin
    }
  }
});
</script>