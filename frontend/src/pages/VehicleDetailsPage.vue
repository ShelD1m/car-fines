<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { vehicleApi } from '../api/vehicleApi'

const route = useRoute()
const vehicle = ref(null)
const loading = ref(true)
const error = ref('')

async function loadVehicle() {
  try {
    vehicle.value = await vehicleApi.getById(route.params.id)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(loadVehicle)
</script>

<template>
  <Loader v-if="loading" />
  <ErrorMessage :message="error" />
  <BaseCard v-if="vehicle">
    <template #header>
      <h1>Карточка автомобиля</h1>
    </template>
    <div class="details-grid">
      <p><strong>Госномер:</strong> {{ vehicle.plate }}</p>
      <p><strong>VIN:</strong> {{ vehicle.vin }}</p>
      <p><strong>Марка:</strong> {{ vehicle.brand }}</p>
      <p><strong>Модель:</strong> {{ vehicle.model }}</p>
      <p><strong>Категория:</strong> {{ vehicle.category }}</p>
      <p><strong>Цвет:</strong> {{ vehicle.color }}</p>
      <p><strong>Год выпуска:</strong> {{ vehicle.productionYear }}</p>
      <p><strong>Дата регистрации:</strong> {{ vehicle.registeredAt }}</p>
      <p><strong>Владелец:</strong> {{ vehicle.ownerName }}</p>
    </div>
  </BaseCard>
</template>
