import { createRouter, createWebHistory } from 'vue-router'
import HomePage from '../pages/HomePage.vue'
import LoginPage from '../pages/LoginPage.vue'
import RegisterPage from '../pages/RegisterPage.vue'
import CabinetPage from '../pages/CabinetPage.vue'
import VehiclesPage from '../pages/VehiclesPage.vue'
import VehicleFormPage from '../pages/VehicleFormPage.vue'
import VehicleDetailsPage from '../pages/VehicleDetailsPage.vue'
import OwnersPage from '../pages/OwnersPage.vue'
import FinesPage from '../pages/FinesPage.vue'
import FineFormPage from '../pages/FineFormPage.vue'
import AdminPage from '../pages/AdminPage.vue'
import { authState, initAuth } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: HomePage, meta: { auth: true } },
  { path: '/login', name: 'login', component: LoginPage },
  { path: '/register', name: 'register', component: RegisterPage },
  { path: '/cabinet', name: 'cabinet', component: CabinetPage, meta: { auth: true } },
  { path: '/vehicles', name: 'vehicles', component: VehiclesPage, meta: { auth: true } },
  { path: '/vehicles/new', name: 'vehicle-new', component: VehicleFormPage, meta: { auth: true, admin: true } },
  { path: '/vehicles/:id', name: 'vehicle-details', component: VehicleDetailsPage, meta: { auth: true } },
  { path: '/vehicles/:id/edit', name: 'vehicle-edit', component: VehicleFormPage, meta: { auth: true, admin: true } },
  { path: '/owners', name: 'owners', component: OwnersPage, meta: { auth: true, admin: true } },
  { path: '/fines', name: 'fines', component: FinesPage, meta: { auth: true } },
  { path: '/fines/new', name: 'fine-new', component: FineFormPage, meta: { auth: true, admin: true } },
  { path: '/fines/:id/edit', name: 'fine-edit', component: FineFormPage, meta: { auth: true, admin: true } },
  { path: '/admin', name: 'admin', component: AdminPage, meta: { auth: true, admin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  if (!authState.initialized) {
    await initAuth()
  }
  if (to.meta.auth && !authState.user) {
    return { name: 'login' }
  }
  if (to.meta.admin && authState.user?.role !== 'ADMIN') {
    return { name: 'home' }
  }
  if ((to.name === 'login' || to.name === 'register') && authState.user) {
    return { name: 'home' }
  }
  return true
})

export default router
