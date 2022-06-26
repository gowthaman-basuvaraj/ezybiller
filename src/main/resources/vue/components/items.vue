<template id="items">
  <app-root>
    <div class="d-flex flex-column">
      <div class="d-flex flex-column flex-md-row justify-content-between">
        <h1>Items</h1>
        <button class="btn btn-primary" @click="editItem(null)"
                data-bs-toggle="modal" data-bs-target="#itemModal"
                v-if="isAdmin">
          <i class="fas fa-plus"></i> New Item
        </button>
      </div>

      <div class="form-floating my-3">
        <input class="font-control form-control-lg" v-model="search">
        <label>Search Items</label>
      </div>

      <div class="d-flex flex-column flex-md-row">
        <div class="card me-md-3 mb-3" v-for="it of filterItems">
          <div class="card-header">{{it.name}}</div>

          <div class="card-body">
            <div class="list-group">
              <div class="list-group-item list-group-item-primary">{{it.category.name}}</div>
              <div class="list-group-item" v-if="isAdmin">Purchase Price: {{it.purchase}}</div>
              <div class="list-group-item" v-for="v of it.variants">
                {{v.name}} &ndash; {{v.price}}
              </div>
            </div>
          </div>
          <div class="card-footer d-flex justify-content-end">
            <button class="btn btn-primary" @click="editItem(it)"
                    data-bs-toggle="modal" data-bs-target="#itemModal"
                    v-if="isAdmin">
              <i class="fas fa-edit"></i> Edit
            </button>
          </div>
        </div>
      </div>

      <div class="modal" tabindex="-1" id="itemModal">
        <div class="modal-dialog">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">Add/Edit Item</h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
              <div class="form-floating mb-3">
                <input type="text" class="form-control" v-model="item.name">
                <label>Name</label>
              </div>
              <div class="form-floating mb-3">
                <input type="text" class="form-control" v-model="item.purchase">
                <label>Purchase Price</label>
              </div>
              <div class="form-floating mb-3">
                <select class="form-select" v-model="item.category.id">
                  <option v-for="c of categories.data" :value="c.id">{{c.name}}</option>
                </select>
                <label>Category</label>
              </div>


              <table class="table">
                <tr>
                  <td>Size</td>
                  <td>Price</td>
                  <td>
                    <button class="btn btn-outline-primary" @click="item.variants.push({})">
                      <i class="fas fa-plus"></i>
                    </button>
                  </td>
                </tr>
                <tr v-for="(pv, idx) of item.variants">
                  <td>
                    <input type="text" class="form-control" v-model="pv.name" />
                  </td>
                  <td>
                    <input type="number" step="any" class="form-control" v-model="pv.price" />
                  </td>
                  <td>
                    <button class="btn btn-sm btn-danger" @click="item.variants.splice(idx, 1)">
                      <i class="fas fa-times"></i>
                    </button>
                  </td>
                </tr>
              </table>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
              <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveItem"><i class="fas fa-save"></i>Save Changes</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-root>
</template>
<script>
Vue.component("items", {
  template: "#items",
  data() {
    return {
      search: '',
      item: {
        name: '',
        variants: [],
        category: {}
      },
      items: new LoadableData("/api/products"),
      categories: new LoadableData("/api/categories")
    }
  },
  methods: {
    async editItem(it){
      this.item = Object.assign(it || {name: '', category: {}, variants: []})
    },
    async saveItem(){

    }
  },
  async created() {

  },
  computed: {
    filterItems() {
      let searchString = this.search.toLowerCase();
      if(searchString === '') return _.take(this.items, 20)
      return _.take(this.items.filter(it => it.name.toLowerCase().indexOf(searchString) > -1), 20)
    },
    isAdmin() {
      return this.$javalin.state.whom.admin
    }
  }
});
</script>