import { reactive } from 'vue'
import { authApi } from '../api'

function readUser() {
  try {
    const raw = localStorage.getItem('lol_user')
    return raw ? JSON.parse(raw) : null
  } catch (error) {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem('lol_token') || '',
  user: readUser(),
  refreshing: false
})

export const authStore = {
  state,
  get isLoggedIn() {
    return Boolean(state.token)
  },
  get isAdmin() {
    return state.user?.role === 'ADMIN'
  },
  setAuth(token, user) {
    state.token = token
    state.user = user
    localStorage.setItem('lol_token', token)
    localStorage.setItem('lol_user', JSON.stringify(user))
  },
  logout() {
    state.token = ''
    state.user = null
    localStorage.removeItem('lol_token')
    localStorage.removeItem('lol_user')
  },
  async login(payload) {
    const { data } = await authApi.login(payload)
    this.setAuth(data.token, data.user)
    return data.user
  },
  async register(payload) {
    const { data } = await authApi.register(payload)
    this.setAuth(data.token, data.user)
    return data.user
  },
  async refresh() {
    if (!state.token || state.refreshing) {
      return
    }
    state.refreshing = true
    try {
      const { data } = await authApi.me()
      state.user = data
      localStorage.setItem('lol_user', JSON.stringify(data))
    } catch (error) {
      if (error.response?.status === 401) {
        this.logout()
      }
    } finally {
      state.refreshing = false
    }
  }
}
