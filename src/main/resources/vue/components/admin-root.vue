<template id="admin-root">
  <div class="container">
    <slot></slot>
  </div>
</template>
<script>
Vue.component("admin-root", {
  template: "#admin-root"
});
</script>