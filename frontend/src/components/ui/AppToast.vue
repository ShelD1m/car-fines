<script setup>
import { toastState } from '../../stores/toast'
</script>

<template>
  <div v-if="toastState.visible" class="toast" :class="`toast-${toastState.type}`">
    {{ toastState.message }}
  </div>
</template>
