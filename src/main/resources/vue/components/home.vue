<template id="home">
  <app-root>
    <h1 class="text-center">Welcome to EzyBiller</h1>
    <hr class="my-5">
    <div class="d-flex flex-column flex-md-row justify-content-center">
      <div class="card me-md-3 mb-3" style="min-width: 330px">
        <div class="card-header text-center">
          <h5>Recent Quotations</h5>
        </div>
        <div class="card-body">
          <div class="list-group list-group-flush">
            <div class="list-group-item d-flex flex-row justify-content-between" v-for="(q, idx) of quotations.data">
              <span><counter>{{ idx + 1 }}</counter> {{ q.customer.name }}</span> <span class="ms-5"><rupee>{{ q.invoiceAmt }}</rupee></span>
            </div>
          </div>
        </div>
        <div class="card-footer text-end">
          <a class="btn btn-primary" href="/app/billing">More ...</a>
        </div>
      </div>
      <div class="card me-md-3 mb-3" style="min-width: 330px">
        <div class="card-header text-center">
          <h5>Recent Items</h5>
        </div>
        <div class="card-body">
          <div class="list-group list-group-flush">
            <div class="list-group-item d-flex flex-row justify-content-between" v-for="(q, idx) of items.data">
              <span><counter>{{ idx + 1 }}</counter> {{ q.name }}</span>
            </div>
          </div>
        </div>

        <div class="card-footer text-end">
          <a class="btn btn-primary" href="/app/catalog">More ...</a>
        </div>
      </div>
      <div class="card me-md-3 mb-3" style="min-width: 330px">
        <div class="card-header text-center">
          <h5>Recent Customers</h5>
        </div>
        <div class="card-body">
          <div class="list-group list-group-flush">
            <div class="list-group-item d-flex flex-row justify-content-between" v-for="(q, idx) of customers.data">
              <span><counter>{{ idx + 1 }}</counter> {{ q.name }}</span>
              <span class="ms-5">
                <i class="far fa-phone"></i>
                {{ q.mobile }}
              </span>
            </div>
          </div>
        </div>

        <div class="card-footer text-end">
          <a class="btn btn-primary" href="/app/customer">More ...</a>
        </div>
      </div>
    </div>
  </app-root>
</template>
<script>
Vue.component("home", {
  template: "#home",
  data() {
    return {
      quotations: new LoadableData("/api/invoices?limit=20&order=createdAt&orderBy=desc&invoiceType=QUOTATION"),
      items: new LoadableData("/api/products?limit=20&order=createdAt&orderBy=desc"),
      customers: new LoadableData("/api/customers?limit=20&order=createdAt&orderBy=desc"),
    }
  },
  methods: {},
  async created() {

  },
  computed: {}
});
</script>