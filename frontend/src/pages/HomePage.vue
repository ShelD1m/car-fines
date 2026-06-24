<script setup>
import { onMounted, ref } from 'vue'
import BaseCard from '../components/ui/BaseCard.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { statsApi } from '../api/statsApi'

const stats = ref(null)
const loading = ref(true)
const error = ref('')

async function loadStats() {
  loading.value = true
  error.value = ''
  try {
    stats.value = await statsApi.get()
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<template>
  <div class="stack">
    <BaseCard>
      <template #header>
        <h1>Главная страница</h1>
      </template>
      <p>
        Система предназначена для учета транспортных средств, владельцев автомобилей
        и контроля административных штрафов.
      </p>
    </BaseCard>

    <Loader v-if="loading" />
    <ErrorMessage :message="error" />

    <div v-if="stats" class="stats-grid">
      <BaseCard><h3>Автомобили</h3><p class="stat-value">{{ stats.vehicleCount }}</p></BaseCard>
      <BaseCard><h3>Владельцы</h3><p class="stat-value">{{ stats.ownerCount }}</p></BaseCard>
      <BaseCard><h3>Штрафы</h3><p class="stat-value">{{ stats.fineCount }}</p></BaseCard>
      <BaseCard><h3>Не оплачено</h3><p class="stat-value">{{ stats.unpaidAmount }} руб.</p></BaseCard>
    </div>

    <BaseCard v-if="stats?.lastFines?.length">
      <template #header>
        <h2>Последние штрафы</h2>
      </template>
      <table class="table">
        <thead>
          <tr>
            <th>Автомобиль</th>
            <th>Описание</th>
            <th>Сумма</th>
            <th>Статус</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="fine in stats.lastFines" :key="fine.id">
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
