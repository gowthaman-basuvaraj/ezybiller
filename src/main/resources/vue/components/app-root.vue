<template id="app-root">
  <div class="container">
    <slot></slot>
  </div>
</template>
<script>
Vue.component("app-root", {
  template: "#app-root"
});
</script>