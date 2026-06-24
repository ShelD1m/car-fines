import { reactive } from 'vue'

export const toastState = reactive({
  visible: false,
  message: '',
  type: 'success'
})

let timer

export function showToast(message, type = 'success') {
  toastState.message = message
  toastState.type = type
  toastState.visible = true
  clearTimeout(timer)
  timer = setTimeout(() => {
    toastState.visible = false
  }, 3500)
}
