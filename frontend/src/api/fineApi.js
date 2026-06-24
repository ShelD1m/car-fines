import { request, toQuery } from './http'

export const fineApi = {
  getAll: (filters = {}) => request(`/fines${toQuery(filters)}`),
  getById: (id) => request(`/fines/${id}`),
  create: (data) => request('/fines', { method: 'POST', body: JSON.stringify(data) }),
  update: (id, data) => request(`/fines/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id) => request(`/fines/${id}`, { method: 'DELETE' }),
  pay: (id) => request(`/fines/${id}/pay`, { method: 'PATCH' })
}
