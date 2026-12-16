import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('lol_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && localStorage.getItem('lol_token')) {
      localStorage.removeItem('lol_token')
      localStorage.removeItem('lol_user')
      if (!window.location.pathname.startsWith('/login')) {
        const redirect = window.location.pathname + window.location.search
        window.location.href = `/login?redirect=${encodeURIComponent(redirect)}`
      }
    }
    return Promise.reject(error)
  }
)

export function apiMessage(error, fallback = '操作失败，请稍后重试') {
  return error?.response?.data?.message || fallback
}

export default http
