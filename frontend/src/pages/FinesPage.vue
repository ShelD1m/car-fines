<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { fineApi } from '../api/fineApi'
import { isAdmin } from '../stores/auth'
import { showToast } from '../stores/toast'

const fines = ref([])
const loading = ref(false)
const error = ref('')
const filters = reactive({ query: '', status: '' })

async function loadFines() {
  loading.value = true
  error.value = ''
  try {
    fines.value = await fineApi.getAll(filters)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function payFine(id) {
  if (!confirm('Подтвердить учебную оплату штрафа?')) return
  try {
    const result = await fineApi.pay(id)
    showToast(result.message || 'Штраф оплачен')
    await loadFines()
  } catch (e) {
    showToast(e.message, 'error')
  }
}

async function removeFine(id) {
  if (!confirm('Удалить штраф?')) return
  try {
    await fineApi.delete(id)
    showToast('Штраф удален')
    await loadFines()
  } catch (e) {
    showToast(e.message, 'error')
  }
}

onMounted(loadFines)
</script>

<template>
  <div class="stack">
    <BaseCard>
      <template #header>
        <div class="card-title-row">
          <h1>Штрафы</h1>
          <RouterLink v-if="isAdmin" class="button button-primary" to="/fines/new">Добавить штраф</RouterLink>
        </div>
      </template>
      <div class="toolbar">
        <input v-model="filters.query" class="input" placeholder="Поиск по номеру, месту или описанию" />
        <select v-model="filters.status" class="input">
          <option value="">Все статусы</option>
          <option value="UNPAID">Не оплачен</option>
          <option value="PAID">Оплачен</option>
          <option value="OVERDUE">Просрочен</option>
          <option value="CANCELLED">Отменен</option>
        </select>
        <BaseButton @click="loadFines">Найти</BaseButton>
      </div>
    </BaseCard>

    <Loader v-if="loading" />
    <ErrorMessage :message="error" />

    <BaseCard v-if="!loading">
      <table class="table">
        <thead>
          <tr>
            <th>Дата</th>
            <th>Автомобиль</th>
            <th>Владелец</th>
            <th>Нарушение</th>
            <th>Сумма</th>
            <th>Статус</th>
            <th>Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="fine in fines" :key="fine.id">
            <td>{{ fine.violationDate }}</td>
            <td>{{ fine.vehiclePlate }}</td>
            <td>{{ fine.ownerName }}</td>
            <td>{{ fine.description }}</td>
            <td>{{ fine.amount }} руб.</td>
            <td><span class="status" :class="`status-${fine.status.toLowerCase()}`">{{ fine.status }}</span></td>
            <td class="table-actions">
              <button v-if="fine.status !== 'PAID' && fine.status !== 'CANCELLED'" class="link-button" @click="payFine(fine.id)">Оплатить</button>
              <RouterLink v-if="isAdmin" :to="`/fines/${fine.id}/edit`">Изменить</RouterLink>
              <button v-if="isAdmin" class="link-button danger" @click="removeFine(fine.id)">Удалить</button>
            </td>
          </tr>
          <tr v-if="!fines.length">
            <td colspan="7">Штрафы не найдены</td>
          </tr>
        </tbody>
      </table>
    </BaseCard>
  </div>
</template>
