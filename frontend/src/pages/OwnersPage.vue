<script setup>
import { onMounted, reactive, ref } from 'vue'
import BaseCard from '../components/ui/BaseCard.vue'
import BaseButton from '../components/ui/BaseButton.vue'
import BaseInput from '../components/ui/BaseInput.vue'
import Loader from '../components/ui/Loader.vue'
import ErrorMessage from '../components/ui/ErrorMessage.vue'
import { ownerApi } from '../api/ownerApi'
import { showToast } from '../stores/toast'

const owners = ref([])
const loading = ref(false)
const error = ref('')
const editingId = ref(null)
const form = reactive({
  lastName: '',
  firstName: '',
  middleName: '',
  phone: '',
  email: '',
  birthDate: ''
})

function resetForm() {
  editingId.value = null
  Object.assign(form, { lastName: '', firstName: '', middleName: '', phone: '', email: '', birthDate: '' })
}

async function loadOwners() {
  loading.value = true
  error.value = ''
  try {
    owners.value = await ownerApi.getAll()
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function editOwner(owner) {
  editingId.value = owner.id
  Object.assign(form, owner)
}

async function submit() {
  error.value = ''
  try {
    if (editingId.value) {
      await ownerApi.update(editingId.value, form)
      showToast('Владелец обновлен')
    } else {
      await ownerApi.create(form)
      showToast('Владелец создан')
    }
    resetForm()
    await loadOwners()
  } catch (e) {
    error.value = e.message
  }
}

async function removeOwner(id) {
  if (!confirm('Удалить владельца?')) return
  try {
    await ownerApi.delete(id)
    showToast('Владелец удален')
    await loadOwners()
  } catch (e) {
    showToast(e.message, 'error')
  }
}

onMounted(loadOwners)
</script>

<template>
  <div class="stack">
    <BaseCard>
      <template #header>
        <h1>Владельцы</h1>
      </template>
      <form class="form form-grid" @submit.prevent="submit">
        <BaseInput v-model="form.lastName" label="Фамилия" required />
        <BaseInput v-model="form.firstName" label="Имя" required />
        <BaseInput v-model="form.middleName" label="Отчество" />
        <BaseInput v-model="form.phone" label="Телефон" required />
        <BaseInput v-model="form.email" label="Email" type="email" required />
        <BaseInput v-model="form.birthDate" label="Дата рождения" type="date" />
        <ErrorMessage :message="error" />
        <div class="form-actions wide">
          <BaseButton type="submit">{{ editingId ? 'Сохранить изменения' : 'Добавить владельца' }}</BaseButton>
          <BaseButton v-if="editingId" variant="secondary" @click="resetForm">Отменить</BaseButton>
        </div>
      </form>
    </BaseCard>

    <Loader v-if="loading" />
    <BaseCard v-else>
      <table class="table">
        <thead>
          <tr><th>ФИО</th><th>Телефон</th><th>Email</th><th>Дата рождения</th><th>Действия</th></tr>
        </thead>
        <tbody>
          <tr v-for="owner in owners" :key="owner.id">
            <td>{{ owner.fullName }}</td>
            <td>{{ owner.phone }}</td>
            <td>{{ owner.email }}</td>
            <td>{{ owner.birthDate || '-' }}</td>
            <td class="table-actions">
              <button class="link-button" @click="editOwner(owner)">Изменить</button>
              <button class="link-button danger" @click="removeOwner(owner.id)">Удалить</button>
            </td>
          </tr>
        </tbody>
      </table>
    </BaseCard>
  </div>
</template>
