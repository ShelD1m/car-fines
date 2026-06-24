<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import BaseInput from '../components/ui/BaseInput.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { fineApi } from '../api/fineApi'
import { vehicleApi } from '../api/vehicleApi'
import { ownerApi } from '../api/ownerApi'
import { showToast } from '../stores/toast'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))
const vehicles = ref([])
const owners = ref([])
const loading = ref(false)
const error = ref('')
const form = reactive({
  vehicleId: '',
  ownerId: '',
  violationDate: new Date().toISOString().slice(0, 10),
  location: '',
  description: '',
  amount: 500,
  status: 'UNPAID',
  dueDate: new Date().toISOString().slice(0, 10)
})

async function loadData() {
  loading.value = true
  try {
    const [vehiclesResult, ownersResult] = await Promise.all([
      vehicleApi.getAll(),
      ownerApi.getAll()
    ])
    vehicles.value = vehiclesResult
    owners.value = ownersResult
    if (isEdit.value) {
      const fine = await fineApi.getById(route.params.id)
      Object.assign(form, fine, { vehicleId: fine.vehicleId, ownerId: fine.ownerId })
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function submit() {
  error.value = ''
  const payload = {
    ...form,
    vehicleId: Number(form.vehicleId),
    ownerId: form.ownerId ? Number(form.ownerId) : null,
    amount: Number(form.amount)
  }
  try {
    if (isEdit.value) {
      await fineApi.update(route.params.id, payload)
      showToast('Штраф обновлен')
    } else {
      await fineApi.create(payload)
      showToast('Штраф создан')
    }
    router.push('/fines')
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
      <h1>{{ isEdit ? 'Редактирование штрафа' : 'Создание штрафа' }}</h1>
    </template>

    <form class="form" @submit.prevent="submit">
      <label class="field">
        <span>Автомобиль</span>
        <select v-model="form.vehicleId" required>
          <option value="" disabled>Выберите автомобиль</option>
          <option v-for="vehicle in vehicles" :key="vehicle.id" :value="vehicle.id">
            {{ vehicle.plate }} — {{ vehicle.brand }} {{ vehicle.model }}
          </option>
        </select>
      </label>
      <label class="field">
        <span>Владелец</span>
        <select v-model="form.ownerId">
          <option value="">Определить по автомобилю</option>
          <option v-for="owner in owners" :key="owner.id" :value="owner.id">{{ owner.fullName }}</option>
        </select>
      </label>
      <BaseInput v-model="form.violationDate" label="Дата нарушения" type="date" required />
      <BaseInput v-model="form.location" label="Место нарушения" required />
      <BaseInput v-model="form.description" label="Описание нарушения" required />
      <BaseInput v-model="form.amount" label="Сумма" type="number" required />
      <label class="field">
        <span>Статус</span>
        <select v-model="form.status" required>
          <option value="UNPAID">Не оплачен</option>
          <option value="PAID">Оплачен</option>
          <option value="OVERDUE">Просрочен</option>
          <option value="CANCELLED">Отменен</option>
        </select>
      </label>
      <BaseInput v-model="form.dueDate" label="Срок оплаты" type="date" required />
      <ErrorMessage :message="error" />
      <div class="form-actions">
        <BaseButton type="submit">Сохранить</BaseButton>
        <RouterLink class="button button-secondary" to="/fines">Назад</RouterLink>
      </div>
    </form>
  </BaseCard>
</template>
