import { request } from './http'

export const ownerApi = {
  getAll: () => request('/owners'),
  getById: (id) => request(`/owners/${id}`),
  create: (data) => request('/owners', { method: 'POST', body: JSON.stringify(data) }),
  update: (id, data) => request(`/owners/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id) => request(`/owners/${id}`, { method: 'DELETE' })
}
