<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import BaseInput from '../components/ui/BaseInput.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { register } from '../stores/auth'
import { showToast } from '../stores/toast'

const router = useRouter()
const form = reactive({
  username: '',
  email: '',
  password: '',
  lastName: '',
  firstName: '',
  middleName: '',
  phone: ''
})
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await register(form)
    showToast('Пользователь зарегистрирован. Теперь выполните вход')
    router.push('/login')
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
      <h1>Регистрация</h1>
    </template>
    <form class="form" @submit.prevent="submit">
      <BaseInput v-model="form.username" label="Логин" required />
      <BaseInput v-model="form.email" label="Email" type="email" required />
      <BaseInput v-model="form.password" label="Пароль" type="password" required />
      <BaseInput v-model="form.lastName" label="Фамилия" required />
      <BaseInput v-model="form.firstName" label="Имя" required />
      <BaseInput v-model="form.middleName" label="Отчество" />
      <BaseInput v-model="form.phone" label="Телефон" required />
      <ErrorMessage :message="error" />
      <BaseButton type="submit" :disabled="loading">Зарегистрироваться</BaseButton>
    </form>
  </BaseCard>
</template>
