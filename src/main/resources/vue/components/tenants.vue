<template id="tenants">
  <admin-root>
    <div class="d-flex justify-content-between my-3">
      <h2>Tenants</h2>
      <button class="btn btn-primary">
        New Tenant
      </button>
    </div>

    <table class="table my-3">
      <thead class="table-dark">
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
        <td>
          <button class="btn btn-sm btn-info">Edit</button>
        </td>
      </tr>
      </tbody>
    </table>
  </admin-root>
</template>
<script>
Vue.component("tenants", {
  template: "#tenants",
  data() {
    return {
      tenants: new LoadableData("/admin-api/tenants")
    }
  }
});
</script>