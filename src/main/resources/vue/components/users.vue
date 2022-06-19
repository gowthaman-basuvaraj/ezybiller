<template id="users">
  <admin-root>
    <div class="d-flex justify-content-between my-3">
      <h2>Users</h2>
      <button class="btn btn-primary">
        New User
      </button>
    </div>

    <table class="table my-3">
      <thead class="table-dark">
      <tr>
        <th>Name</th>
        <th>Mobile</th>
        <th>Tenant</th>
        <th>&nbsp</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="t of users.data" :key="t.id">
        <td>{{ t.name }}</td>
        <td>{{ t.mobile }}</td>
        <td>{{ t.tenant.name }}</td>
        <td>
          <button class="btn btn-sm btn-info">Edit</button>
        </td>
      </tr>
      </tbody>
    </table>
  </admin-root>
</template>
<script>
Vue.component("users", {
  template: "#users",
  data() {
    return {
      users: new LoadableData("/admin-api/users")
    }
  }
});
</script>