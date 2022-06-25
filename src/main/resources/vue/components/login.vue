<template id="login">
  <div class="login text-center" style="height: 100vh">
    <div class="form-signin w-100 m-auto">
      <form>
        <img class="mb-4" src="/img/logo-dark.svg" alt="" style="width: 150px">
        <h1 class="h3 mb-3 fw-normal">Please sign in</h1>

        <div class="form-floating">
          <input type="tel" class="form-control" id="floatingInput" placeholder="9888888888" v-model="login.m">
          <label for="floatingInput">Phone</label>
        </div>
        <div class="form-floating">
          <input type="number" class="form-control" id="floatingPassword"
                 v-model="login.otp"
                 placeholder="OTP" :disabled="state === 'INIT'">
          <label for="floatingPassword">OTP</label>
        </div>
        <div v-if="error" class="alert alert-danger" role="alert" style="text-transform: uppercase">
          {{ error }}
        </div>

        <button class="w-100 btn btn-lg btn-primary" type="button" @click.prevent="doLogin()" :disabled="invalidMobile">
          <span v-if="state === 'INIT'">Get OTP</span>
          <span v-else>Login</span>
        </button>
        <p class="mt-5 mb-3 text-muted">&copy; 2017 &ndash; 2022</p>
      </form>
    </div>
  </div>
</template>
<script>
Vue.component("login", {
  template: "#login",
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
    //todo, if loggedin send to correct page
  },
  methods: {
    async doLogin() {
      let next = '', url = ''
      if (this.state === 'INIT') {
        next = 'OTP'
        url = '/auth/get'
      } else {
        url = '/auth/validate'
      }

      try {
        let resBody = await wretch(url)
            .post(this.login)
            .json()


        console.log('get otp', resBody, 'next=', next)

        if (next === 'OTP') {
          this.state = 'OTP'
        } else {
          localStorage.setItem('AUTH_TOKEN', resBody.authToken)
          let at = jwt_decode(resBody.authToken)
          if (at.role === 'SUPER_ADMIN') {
            window.location.href = '/admin'
          }
          if (at.role === 'ADMIN' || at.role === 'AUTH') {
            window.location.href = '/app'
          }
        }
      } catch (e) {
        console.error('error in doLogin', e)
        this.error = JSON.parse(e.text).title
      }
    }
  },
  computed: {
    invalidMobile() {
      return this.login.m.length !== 10
    }
  }
});
</script>