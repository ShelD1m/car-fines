<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { vehicleApi } from '../api/vehicleApi'
import { isAdmin } from '../stores/auth'
import { showToast } from '../stores/toast'

const vehicles = ref([])
const loading = ref(false)
const error = ref('')
const filters = reactive({ query: '', category: '' })

async function loadVehicles() {
  loading.value = true
  error.value = ''
  try {
    vehicles.value = await vehicleApi.getAll(filters)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function removeVehicle(id) {
  if (!confirm('Удалить автомобиль?')) return
  try {
    await vehicleApi.delete(id)
    showToast('Автомобиль удален')
    await loadVehicles()
  } catch (e) {
    showToast(e.message, 'error')
  }
}

onMounted(loadVehicles)
</script>

<template>
  <div class="stack">
    <BaseCard>
      <template #header>
        <div class="card-title-row">
          <h1>Автомобили</h1>
          <RouterLink v-if="isAdmin" class="button button-primary" to="/vehicles/new">Добавить автомобиль</RouterLink>
        </div>
      </template>

      <div class="toolbar">
        <input v-model="filters.query" class="input" placeholder="Поиск по номеру, марке или модели" />
        <select v-model="filters.category" class="input">
          <option value="">Все категории</option>
          <option>Седан</option>
          <option>Хэтчбек</option>
          <option>Универсал</option>
          <option>Лифтбек</option>
        </select>
        <BaseButton @click="loadVehicles">Найти</BaseButton>
      </div>
    </BaseCard>

    <Loader v-if="loading" />
    <ErrorMessage :message="error" />

    <BaseCard v-if="!loading">
      <table class="table">
        <thead>
          <tr>
            <th>Госномер</th>
            <th>Марка</th>
            <th>Модель</th>
            <th>Категория</th>
            <th>Год</th>
            <th>Владелец</th>
            <th>Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="vehicle in vehicles" :key="vehicle.id">
            <td>{{ vehicle.plate }}</td>
            <td>{{ vehicle.brand }}</td>
            <td>{{ vehicle.model }}</td>
            <td>{{ vehicle.category }}</td>
            <td>{{ vehicle.productionYear }}</td>
            <td>{{ vehicle.ownerName }}</td>
            <td class="table-actions">
              <RouterLink :to="`/vehicles/${vehicle.id}`">Открыть</RouterLink>
              <RouterLink v-if="isAdmin" :to="`/vehicles/${vehicle.id}/edit`">Изменить</RouterLink>
              <button v-if="isAdmin" class="link-button danger" @click="removeVehicle(vehicle.id)">Удалить</button>
            </td>
          </tr>
          <tr v-if="!vehicles.length">
            <td colspan="7">Автомобили не найдены</td>
          </tr>
        </tbody>
      </table>
    </BaseCard>
  </div>
</template>
