<template id="items">
  <app-root>
    <div class="d-flex flex-column">
      <div class="d-flex flex-column flex-md-row justify-content-between mb-3 align-content-center align-items-center">
        <h1>Items</h1>
        <div class="d-flex justify-content-end">
          <input class="font-control form-control-lg" v-model="search" placeholder="Search Items">

          <div class="btn-group ms-3">
            <button class="btn btn-info"
                    data-bs-toggle="modal" data-bs-target="#categoryModal"
                    v-if="isAdmin">
              <i class="fas fa-plus"></i> New Category
            </button>
            <button class="btn btn-primary" @click="editItem(null)"
                    data-bs-toggle="modal" data-bs-target="#itemModal"
                    v-if="isAdmin">
              <i class="fas fa-plus"></i> New Item
            </button>
            <button class="btn btn-success" @click="items.refresh()">
              <i class="fas fa-sync"></i> Refresh
            </button>
          </div>
        </div>
      </div>

      <hr>

      <div class="d-flex flex-column flex-md-row mt-3">
        <div class="card me-md-3 mb-3" v-for="it of filterItems">
          <div class="card-header">{{ it.name }}</div>

          <div class="card-body">
            <div class="list-group">
              <div class="list-group-item list-group-item-success text-center">
                {{ it.category.name }}
              </div>
              <div class="list-group-item" v-if="isAdmin">
                Purchase Price
                <span class="ms-5"><rupee>{{ it.purchase }}</rupee></span>
              </div>
              <div class="list-group-item d-flex justify-content-between" v-for="v of it.variants">
                <span>{{ v.name }}</span>
                <span>
                  <rupee>{{ v.price }}</rupee>
                </span>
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
                  <option v-for="c of categories.data" :value="c.id">{{ c.name }}</option>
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
                    <input type="text" class="form-control" v-model="pv.name"/>
                  </td>
                  <td>
                    <input type="number" step="any" class="form-control" v-model="pv.price"/>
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
              <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveItem"><i
                  class="fas fa-save"></i> Save Changes
              </button>
            </div>
          </div>
        </div>
      </div>
      <div class="modal" tabindex="-1" id="categoryModal">
        <div class="modal-dialog">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">Add/Edit Category</h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
              <div class="form-floating mb-3">
                <input type="text" class="form-control" v-model="category.name">
                <label>Name</label>
              </div>

            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
              <button type="button" class="btn btn-primary" data-bs-dismiss="modal" @click="saveCategory"><i
                  class="fas fa-save"></i> Save Changes
              </button>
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
      category: {
        name: '',
      },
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
    async editItem(it) {
      this.item = Object.assign(it || {name: '', category: {}, variants: []})
    },
    async saveItem() {
      await axios.post("/api/products", this.item)
      eventBus.publish('toast', 'Item Saved')
      this.items.refresh()
    },
    async saveCategory(){
      await axios.post("/api/categories", this.category)
      eventBus.publish('toast', 'Category Saved')
      this.categories.refresh()
    }
  },
  async created() {

  },
  computed: {
    filterItems() {
      let searchString = this.search.toLowerCase();
      if (searchString === '') return _.take(this.items.data, 20)
      return _.take(this.items.data.filter(it => it.name.toLowerCase().indexOf(searchString) > -1), 20)
    },
    isAdmin() {
      console.log(this.$javalin.state.whom)
      return this.$javalin.state.whom.admin
    }
  }
});
</script>