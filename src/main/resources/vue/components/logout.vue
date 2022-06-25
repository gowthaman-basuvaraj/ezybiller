<template id="logout">
  <div class="login text-center" style="height: 100vh">
    <div class="form-signin w-100 m-auto">
      <form>
        <img class="mb-4" src="/img/logo-dark.svg" alt="" style="width: 150px">
        <h1 class="h3 mb-3 fw-normal">Logging Out...</h1>


        <p class="mt-5 mb-3 text-muted">&copy; 2017 &ndash; 2022</p>
      </form>
    </div>
  </div>
</template>
<script>
Vue.component("logout", {
  template: "#logout",
  data() {
    return {
      state: 'INIT',
      error: null,
      login: {
        m: '',
        otp: ''
      }
    }
  },
  async created() {
    var cookies = document.cookie.split(";");

    for (var i = 0; i < cookies.length; i++) {
      var cookie = cookies[i];
      var eqPos = cookie.indexOf("=");
      var name = eqPos > -1 ? cookie.substr(0, eqPos) : cookie;
      document.cookie = name + "=;expires=Thu, 01 Jan 1970 00:00:00 GMT";
    }
    localStorage.removeItem('AUTH_TOKEN')
    window.location.href = '/login'
  },
  methods: {

  },
  computed: {

  }
});
</script>