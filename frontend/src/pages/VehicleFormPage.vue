<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import BaseInput from '../components/ui/BaseInput.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { vehicleApi } from '../api/vehicleApi'
import { ownerApi } from '../api/ownerApi'
import { showToast } from '../stores/toast'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))
const owners = ref([])
const loading = ref(false)
const error = ref('')

const form = reactive({
  plate: '',
  vin: '',
  brand: '',
  model: '',
  category: 'Седан',
  color: '',
  productionYear: new Date().getFullYear(),
  registeredAt: new Date().toISOString().slice(0, 10),
  ownerId: ''
})

async function loadData() {
  loading.value = true
  try {
    owners.value = await ownerApi.getAll()
    if (isEdit.value) {
      const vehicle = await vehicleApi.getById(route.params.id)
      Object.assign(form, vehicle, { ownerId: vehicle.ownerId })
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function submit() {
  error.value = ''
  const payload = { ...form, ownerId: Number(form.ownerId), productionYear: Number(form.productionYear) }
  try {
    if (isEdit.value) {
      await vehicleApi.update(route.params.id, payload)
      showToast('Автомобиль обновлен')
    } else {
      await vehicleApi.create(payload)
      showToast('Автомобиль создан')
    }
    router.push('/vehicles')
  } catch (e) {
    error.value = e.message
  }
}

onMounted(loadData)
</script>

<template>
  <Loader v-if="loading" />
  <BaseCard v-else>
    <template #header>
      <h1>{{ isEdit ? 'Редактирование автомобиля' : 'Создание автомобиля' }}</h1>
    </template>

    <form class="form" @submit.prevent="submit">
      <BaseInput v-model="form.plate" label="Госномер" required />
      <BaseInput v-model="form.vin" label="VIN" required />
      <BaseInput v-model="form.brand" label="Марка" required />
      <BaseInput v-model="form.model" label="Модель" required />
      <label class="field">
        <span>Категория</span>
        <select v-model="form.category" required>
          <option>Седан</option>
          <option>Хэтчбек</option>
          <option>Универсал</option>
          <option>Лифтбек</option>
        </select>
      </label>
      <BaseInput v-model="form.color" label="Цвет" />
      <BaseInput v-model="form.productionYear" label="Год выпуска" type="number" required />
      <BaseInput v-model="form.registeredAt" label="Дата регистрации" type="date" required />
      <label class="field">
        <span>Владелец</span>
        <select v-model="form.ownerId" required>
          <option value="" disabled>Выберите владельца</option>
          <option v-for="owner in owners" :key="owner.id" :value="owner.id">{{ owner.fullName }}</option>
        </select>
      </label>
      <ErrorMessage :message="error" />
      <div class="form-actions">
        <BaseButton type="submit">Сохранить</BaseButton>
        <RouterLink class="button button-secondary" to="/vehicles">Назад</RouterLink>
      </div>
    </form>
  </BaseCard>
</template>
