<template id="tenants">
  <admin-root>
    <div class="d-flex justify-content-between my-3">
      <h1>Tenants</h1>
      <button class="btn btn-primary btn-lg"
              @click="editTenant(null)"
              data-bs-toggle="modal" data-bs-target="#tenantModal"
      >
        <i class="fas fa-plus"></i>
        New Tenant
      </button>
    </div>

    <hr>
    <table class="table my-3 table-striped">
      <thead class="">
      <tr>
        <th>Name</th>
        <th>Mobile</th>
        <th>&nbsp</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="t of tenants.data" :key="t.id">
        <td>{{ t.name }}</td>
        <td>{{ t.mobile }}</td>
        <td>{{ t.address }}</td>
        <td>
          <div class="w-100 text-end">
            <button class="btn btn-primary"
                    @click="editTenant(t)"
                    data-bs-toggle="modal" data-bs-target="#tenantModal"
            >
              <i class="fas fa-edit"></i>
              Edit
            </button>
          </div>
        </td>
      </tr>
      </tbody>
    </table>
    <div class="modal" tabindex="-1" id="tenantModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Add/Edit Tenant</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            <div class="form-floating mb-3">
              <input type="text" class="form-control" v-model="tenant.name">
              <label>Name</label>
            </div>
            <div class="form-floating mb-3">
              <input type="tel" class="form-control" v-model="tenant.mobile">
              <label>Mobile</label>
            </div>
            <div class="form-floating mb-3">
              <textarea rows="5" class="form-control" v-model="tenant.address"></textarea>
              <label>Address</label>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
              <i class="fas fa-times"></i>
              Close
            </button>
            <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveTenant">
              <i class="fas fa-save"></i>
              Save Changes
            </button>
          </div>
        </div>
      </div>
    </div>
  </admin-root>
</template>
<script>
Vue.component("tenants", {
  template: "#tenants",
  data() {
    return {
      tenant: {},
      tenants: new LoadableData("/admin-api/tenants")
    }
  },
  methods: {
    editTenant(t) {
      this.tenant = Object.assign({}, t || {name: '', mobile: ''})
    },
    async saveTenant() {
      await axios.post("/admin-api/tenants", this.tenant)
      this.tenants.refreshAll()
    }
  }
});
</script>