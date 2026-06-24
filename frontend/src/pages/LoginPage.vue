<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import BaseInput from '../components/ui/BaseInput.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { login } from '../stores/auth'
import { showToast } from '../stores/toast'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await login(form)
    showToast('Вход выполнен')
    router.push('/')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <BaseCard class="auth-card">
    <template #header>
      <h1>Вход</h1>
    </template>
    <form class="form" @submit.prevent="submit">
      <BaseInput v-model="form.username" label="Логин" required />
      <BaseInput v-model="form.password" label="Пароль" type="password" required />
      <ErrorMessage :message="error" />
      <BaseButton type="submit" :disabled="loading">Войти</BaseButton>
      <p class="hint">Администратор: admin / admin123</p>
      <p class="hint">Пользователь: user / user123</p>
    </form>
  </BaseCard>
</template>
