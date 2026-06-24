<script setup>
import { onMounted, ref } from 'vue'
import BaseCard from '../components/ui/BaseCard.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { authState } from '../stores/auth'
import { statsApi } from '../api/statsApi'
import { vehicleApi } from '../api/vehicleApi'
import { fineApi } from '../api/fineApi'

const stats = ref(null)
const vehicles = ref([])
const fines = ref([])
const loading = ref(true)
const error = ref('')

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const [statsResult, vehiclesResult, finesResult] = await Promise.all([
      statsApi.get(),
      vehicleApi.getAll(),
      fineApi.getAll()
    ])
    stats.value = statsResult
    vehicles.value = vehiclesResult
    fines.value = finesResult
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="stack">
    <BaseCard>
      <template #header>
        <h1>Личный кабинет</h1>
      </template>
      <p><strong>Пользователь:</strong> {{ authState.user?.username }}</p>
      <p><strong>Email:</strong> {{ authState.user?.email }}</p>
      <p><strong>Роль:</strong> {{ authState.user?.role }}</p>
      <p v-if="authState.user?.ownerName"><strong>Владелец:</strong> {{ authState.user.ownerName }}</p>
    </BaseCard>

    <Loader v-if="loading" />
    <ErrorMessage :message="error" />

    <div v-if="stats" class="stats-grid">
      <BaseCard><h3>Мои автомобили</h3><p class="stat-value">{{ stats.vehicleCount }}</p></BaseCard>
      <BaseCard><h3>Мои штрафы</h3><p class="stat-value">{{ stats.fineCount }}</p></BaseCard>
      <BaseCard><h3>Оплачено</h3><p class="stat-value">{{ stats.paidFineCount }}</p></BaseCard>
      <BaseCard><h3>К оплате</h3><p class="stat-value">{{ stats.unpaidAmount }} руб.</p></BaseCard>
    </div>

    <BaseCard v-if="vehicles.length">
      <template #header><h2>Автомобили</h2></template>
      <table class="table">
        <thead><tr><th>Госномер</th><th>Марка</th><th>Модель</th><th>Год</th></tr></thead>
        <tbody>
          <tr v-for="vehicle in vehicles" :key="vehicle.id">
            <td>{{ vehicle.plate }}</td>
            <td>{{ vehicle.brand }}</td>
            <td>{{ vehicle.model }}</td>
            <td>{{ vehicle.productionYear }}</td>
          </tr>
        </tbody>
      </table>
    </BaseCard>

    <BaseCard v-if="fines.length">
      <template #header><h2>Штрафы</h2></template>
      <table class="table">
        <thead><tr><th>Автомобиль</th><th>Нарушение</th><th>Сумма</th><th>Статус</th></tr></thead>
        <tbody>
          <tr v-for="fine in fines" :key="fine.id">
            <td>{{ fine.vehiclePlate }}</td>
            <td>{{ fine.description }}</td>
            <td>{{ fine.amount }} руб.</td>
            <td>{{ fine.status }}</td>
          </tr>
        </tbody>
      </table>
    </BaseCard>
  </div>
</template>
