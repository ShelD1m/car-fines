import { computed, reactive } from 'vue'
import { authApi } from '../api/authApi'

export const authState = reactive({
  user: null,
  loading: false,
  initialized: false
})

export const isAdmin = computed(() => authState.user?.role === 'ADMIN')
export const isAuthenticated = computed(() => Boolean(authState.user))

export async function initAuth() {
  if (authState.loading) return
  authState.loading = true
  try {
    const user = await authApi.me()
    authState.user = user?.authenticated ? user : null
  } catch {
    authState.user = null
  } finally {
    authState.initialized = true
    authState.loading = false
  }
}

export async function login(data) {
  const user = await authApi.login(data)
  authState.user = user?.authenticated ? user : null
  authState.initialized = true
  return authState.user
}

export async function register(data) {
  return authApi.register(data)
}

export async function logout() {
  await authApi.logout()
  authState.user = null
}
