<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<template>
  <div class="admin-app">
    <RouterView />
  </div>
</template>

<style scoped lang="scss">
.admin-app {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}
</style>
