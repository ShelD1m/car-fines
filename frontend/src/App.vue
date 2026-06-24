<script setup>
import { onMounted } from 'vue'
import AppHeader from './components/layout/AppHeader.vue'
import AppToast from './components/ui/AppToast.vue'
import { initAuth } from './stores/auth'

onMounted(() => {
  initAuth()
})
</script>

<template>
  <div class="app-shell">
    <AppHeader />
    <main class="page-content">
      <router-view />
    </main>
    <footer class="footer">
      Учебное веб-приложение для учета автомобилей и контроля штрафов
    </footer>
    <AppToast />
  </div>
</template>
