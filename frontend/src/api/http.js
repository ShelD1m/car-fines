const API_BASE = import.meta.env.VITE_API_URL || 'http://127.0.0.1:8080/api'

export async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    }
  })

  if (response.status === 204) {
    return null
  }

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    const fieldMessage = data?.fields ? Object.values(data.fields).join(', ') : ''
    const message = fieldMessage || data?.message || 'Ошибка запроса'
    throw new Error(message)
  }

  return data
}

export function toQuery(params) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== null && value !== undefined && String(value).trim() !== '') {
      search.append(key, value)
    }
  })
  const query = search.toString()
  return query ? `?${query}` : ''
}
