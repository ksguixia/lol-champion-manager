import http from './http'

export const authApi = {
  login(data) {
    return http.post('/auth/login', data)
  },
  register(data) {
    return http.post('/auth/register', data)
  },
  me() {
    return http.get('/auth/me')
  }
}

export const metaApi = {
  forces() {
    return http.get('/meta/forces')
  },
  roles() {
    return http.get('/meta/roles')
  },
  lanes() {
    return http.get('/meta/lanes')
  }
}

export const heroApi = {
  list(params) {
    return http.get('/heroes', { params })
  },
  featured(limit = 4) {
    return http.get('/heroes/featured', { params: { limit } })
  },
  detail(id) {
    return http.get(`/heroes/${id}`)
  },
  create(data) {
    return http.post('/heroes', data)
  },
  update(id, data) {
    return http.put(`/heroes/${id}`, data)
  },
  remove(id) {
    return http.delete(`/heroes/${id}`)
  },
  exportCsv(params) {
    return http.get('/heroes/export.csv', { params, responseType: 'blob' })
  },
  importCsv(file) {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/heroes/import', formData)
  }
}

export const guideApi = {
  list(params) {
    return http.get('/guides', { params })
  },
  mine(params) {
    return http.get('/guides/mine', { params })
  },
  detail(id) {
    return http.get(`/guides/${id}`)
  },
  create(data) {
    return http.post('/guides', data)
  },
  update(id, data) {
    return http.put(`/guides/${id}`, data)
  },
  submit(id) {
    return http.post(`/guides/${id}/submit`)
  },
  review(id, data) {
    return http.post(`/guides/${id}/review`, data)
  },
  remove(id) {
    return http.delete(`/guides/${id}`)
  }
}

export const favoriteApi = {
  list() {
    return http.get('/favorites')
  },
  ids() {
    return http.get('/favorites/ids')
  },
  add(championId) {
    return http.post(`/favorites/${championId}`)
  },
  remove(championId) {
    return http.delete(`/favorites/${championId}`)
  }
}

export const statsApi = {
  overview() {
    return http.get('/stats/overview')
  }
}
