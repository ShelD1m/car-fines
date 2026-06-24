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
        <h1>Панель администратора</h1>
      </template>
      <p>Раздел предназначен для быстрого просмотра состояния системы.</p>
    </BaseCard>

    <Loader v-if="loading" />
    <ErrorMessage :message="error" />

    <div v-if="stats" class="stats-grid">
      <BaseCard><h3>Автомобили</h3><p class="stat-value">{{ stats.vehicleCount }}</p></BaseCard>
      <BaseCard><h3>Владельцы</h3><p class="stat-value">{{ stats.ownerCount }}</p></BaseCard>
      <BaseCard><h3>Штрафы</h3><p class="stat-value">{{ stats.fineCount }}</p></BaseCard>
      <BaseCard><h3>Неоплаченные</h3><p class="stat-value">{{ stats.unpaidFineCount }}</p></BaseCard>
    </div>

    <BaseCard v-if="stats?.lastFines?.length">
      <template #header>
        <h2>Последние добавленные штрафы</h2>
      </template>
      <table class="table">
        <thead><tr><th>Дата</th><th>Автомобиль</th><th>Владелец</th><th>Сумма</th><th>Статус</th></tr></thead>
        <tbody>
          <tr v-for="fine in stats.lastFines" :key="fine.id">
            <td>{{ fine.violationDate }}</td>
            <td>{{ fine.vehiclePlate }}</td>
            <td>{{ fine.ownerName }}</td>
            <td>{{ fine.amount }} руб.</td>
            <td>{{ fine.status }}</td>
          </tr>
        </tbody>
      </table>
    </BaseCard>
  </div>
</template>
