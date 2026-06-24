import { request } from './http'

export const statsApi = {
  get: () => request('/stats')
}
