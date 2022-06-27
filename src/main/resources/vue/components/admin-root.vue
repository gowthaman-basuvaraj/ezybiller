<template id="admin-root">
  <section>
    <nav class="navbar navbar-expand-md navbar-dark fixed-top bg-dark">
      <div class="container-fluid">
        <a class="navbar-brand" href="/admin">
          <img src="/img/logo-white-img.png" alt="" width="30" class="d-inline-block align-text-top">
          EzyBiller
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarCollapse"
                aria-controls="navbarCollapse" aria-expanded="false" aria-label="Toggle navigation">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarCollapse">
          <ul class="navbar-nav me-auto mb-2 mb-md-0">
            <li class="nav-item">
              <a class="nav-link active" aria-current="page" href="/admin">
                <i class="fas fa-home"></i>
                Home</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/admin/tenants">
                <i class="fas fa-buildings"></i>
                Tenants</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/admin/users">
                <i class="fas fa-users"></i>
                Users</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/admin/stores">
                <i class="fas fa-store"></i>
                Stores
              </a>
            </li>
          </ul>
          <ul class="navbar-nav ms-auto mb-2 mb-md-0">
            <li class="nav-item">
              <a class="nav-link" href="/logout">
                <i class="fa-solid fa-right-from-bracket"></i>
                Logout</a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div class="container-fluid p-2 p-md-4" style="margin-top: 80px">
      <slot></slot>
    </div>
  </section>
</template>
<script>
Vue.component("admin-root", {
  template: "#admin-root"
});
</script>