<script setup>
import { useRouter } from 'vue-router'
import { authState, isAdmin, logout } from '../../stores/auth'
import { showToast } from '../../stores/toast'

const router = useRouter()

async function handleLogout() {
  await logout()
  showToast('Вы вышли из системы')
  router.push('/login')
}
</script>

<template>
  <header class="header">
    <div>
      <router-link class="logo" to="/">Учет автомобилей и штрафов</router-link>
      <p class="header-subtitle">Клиент-серверное веб-приложение</p>
    </div>

    <nav class="nav" v-if="authState.user">
      <router-link to="/">Главная</router-link>
      <router-link to="/cabinet">Кабинет</router-link>
      <router-link to="/vehicles">Автомобили</router-link>
      <router-link to="/fines">Штрафы</router-link>
      <router-link v-if="isAdmin" to="/owners">Владельцы</router-link>
      <router-link v-if="isAdmin" to="/admin">Админ</router-link>
    </nav>

    <div class="header-actions">
      <template v-if="authState.user">
        <span class="user-label">{{ authState.user.username }} / {{ authState.user.role }}</span>
        <button class="link-button" @click="handleLogout">Выйти</button>
      </template>
      <template v-else>
        <router-link to="/login">Войти</router-link>
        <router-link to="/register">Регистрация</router-link>
      </template>
    </div>
  </header>
</template>
