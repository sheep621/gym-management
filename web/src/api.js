import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: Number(import.meta.env.VITE_API_TIMEOUT || 3000),
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('gym_token')
  if (token && token !== 'demo-token') config.headers.Authorization = `Bearer ${token}`
  return config
})

export default api
