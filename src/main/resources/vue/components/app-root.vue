<template id="app-root">
  <section class="p-3">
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
              <a class="nav-link active" aria-current="page" href="/app">
                <i class="fas fa-home"></i>
                Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/app/catalog">
                <i class="fas fa-shelves"></i>
                Items</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/app/customer">
                <i class="fas fa-users"></i>
                Customers
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/app/billing">
                <i class="fa-solid fa-indian-rupee-sign"></i>
                Bills
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="/app/setting">
                <i class="fas fa-cogs"></i>
                Settings
              </a>
            </li>
          </ul>

          <ul class="navbar-nav ms-auto mb-2 mb-md-0">
            <li class="nav-item">
              <a class="nav-link" href="/logout">
                <i class="fa-solid fa-arrow-right-from-bracket"></i>
                Logout
              </a>
            </li>
          </ul>

        </div>
      </div>
    </nav>
    <div class="container-fluid" style="margin-top: 80px">
      <slot></slot>
    </div>
  </section>
</template>
<script>
Vue.component("app-root", {
  template: "#app-root"
});
</script>