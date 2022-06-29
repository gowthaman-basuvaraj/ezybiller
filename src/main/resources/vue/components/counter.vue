<template id="counter">
  <span class="badge bg-primary">
    <slot></slot>
  </span>
</template>
<script>
Vue.component("counter", {
  template: "#counter",
  data() {
    return {

    }
  },
  methods: {

  },
  async created() {

  },
  computed: {

  }
});
</script>