<template id="stores">
  <admin-root>
    <div class="d-flex justify-content-between my-3">
      <h1>Stores</h1>
      <button class="btn btn-primary btn-lg"
              @click="editStore(null)"
              data-bs-toggle="modal"
              data-bs-target="#userModal">
        <i class="fas fa-plus"></i>
        New Store
      </button>
    </div>
    <hr>
    <table class="table my-3 table-striped" v-if="stores.loaded">
      <thead class="">
      <tr>
        <th>Name</th>
        <th>Tenant</th>
        <th>&nbsp;</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="t of stores.data" :key="t.id">
        <td>{{ t.name }}</td>
        <td>{{ t.tenant.name }}</td>
        <td>
          <button class="btn btn-primary"
                  @click="editStore(t)"
                  data-bs-toggle="modal"
                  data-bs-target="#userModal">
            <i class="fas fa-edit"></i>
            Edit
          </button>
        </td>
      </tr>
      </tbody>
    </table>
    <div class="modal" tabindex="-1" id="userModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Add/Edit Store</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            <div class="form-floating mb-3">
              <input type="text" class="form-control" v-model="user.name">
              <label>Name</label>
            </div>
            <div class="form-floating mb-3">
              <select class="form-select" v-model="user.tenant.id">
                <option v-for="t of tenants.data" :value="t.id">{{ t.name }}</option>
              </select>
              <label>Tenant</label>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
              <i class="fas fa-times"></i>
              Close
            </button>
            <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveStore">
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
Vue.component("stores", {
  template: "#stores",
  data() {
    return {
      user: {tenant: {}},
      stores: new LoadableData("/admin-api/stores"),
      tenants: new LoadableData("/admin-api/tenants"),
    }
  },
  methods: {
    editStore(t) {
      this.user = Object.assign({}, t || {name: '', tenant: {}})
    },
    async saveStore() {
      await axios.post("/admin-api/stores", this.user)
      this.stores.refreshAll()
    }
  }
});
</script>