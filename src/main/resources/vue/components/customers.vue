<template id="customers">
  <app-root>
    <div class="d-flex flex-column">
      <div class="d-flex flex-column flex-md-row justify-content-between mb-3 align-content-center align-items-center">
        <h1>Customers</h1>
        <div class="d-flex justify-content-end">
          <input class="font-control form-control-lg" v-model="search" placeholder="Search Items">

          <div class="btn-group ms-3">
            <button class="btn btn-primary" @click="editItem(null)"
                    data-bs-toggle="modal" data-bs-target="#itemModal"
                    v-if="isAdmin">
              <i class="fas fa-plus"></i> New Customer
            </button>
            <button class="btn btn-success" @click="customers.refresh()">
              <i class="fas fa-sync"></i> Refresh
            </button>
          </div>
        </div>
      </div>

      <hr>

      <div class="d-flex flex-column flex-md-row mt-3">
        <div class="card me-md-3 mb-3" v-for="it of filterItems">
          <div class="card-header">{{ it.name }}</div>

          <div class="card-body">
            <div class="list-group list-group-flush">
              <div class="list-group-item"><i class="fas fa-phone"></i> {{ it.mobile }}</div>
              <div class="list-group-item"><i class="fas fa-building"></i> {{ it.address }}</div>
            </div>
          </div>
          <div class="card-footer d-flex justify-content-end" v-if="isAdmin">
            <button class="btn btn-primary" @click="editItem(it)"
                    data-bs-toggle="modal" data-bs-target="#itemModal">
              <i class="fas fa-edit"></i> Edit
            </button>
          </div>
        </div>
      </div>
      <div class="modal" tabindex="-1" id="itemModal">
        <div class="modal-dialog">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">Add/Edit Customer</h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
              <div class="form-floating mb-3">
                <input type="text" class="form-control" v-model="customer.name">
                <label>Name</label>
              </div>
              <div class="form-floating mb-3">
                <input type="text" class="form-control" v-model="customer.mobile" :readonly="customer.id">
                <label>Phone</label>
              </div>
              <div class="form-floating mb-3">
                <textarea class="form-control" v-model="customer.address"></textarea>
                <label>Address</label>
              </div>

            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
              <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveItem">
                <i class="fas fa-save"></i> Save Changes
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-root>
</template>
<script>
let newCustomer = () => {
  return {
    name: '',
    mobile: '',
    address: ''
  }
}
Vue.component("customers", {
  template: "#customers",
  data() {
    return {
      search: '',
      customers: new LoadableData("/api/customers"),
      customer: newCustomer()
    }
  },
  methods: {
    async editItem(it) {
      this.customer = Object.assign({}, it || newCustomer())
    },
    async saveItem() {
      await axios.post("/api/customers", this.customer)
      this.customers.refresh()
    }
  },
  async created() {

  },
  computed: {
    filterItems() {
      let searchString = this.search.toLowerCase();
      if (searchString === '') return _.take(this.customers.data, 20)
      return _.take(this.customers.data.filter(it => it.name.toLowerCase().indexOf(searchString) > -1), 20)
    },
    isAdmin() {
      return this.$javalin.state.whom.admin
    }
  }
});
</script>