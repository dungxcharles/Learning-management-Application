import axios from 'axios'

// Shared API client. Base path matches backend context-path (application.yml).
const api = axios.create({
  baseURL: '/api/v1',
})

// Attach JWT to every request (Spec §10.2 / AU-04).
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('jwt')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Global error handling per Spec §9.2 (UI-01.05):
//  - 401 → clear local session, redirect to /login (already handled)
//  - 403 → expose error so caller can toast "You don't have permission to access this"
//  - 409 → expose conflict reason so caller can toast + refresh data
// Error body shape is the unified format of Spec §10.2 (errorCode, message, fieldErrors).
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      localStorage.removeItem('jwt')
      window.location.href = '/login'
    }
    // 403 and 409 are re-thrown with the response body attached so callers
    // can show toast messages per Spec §9.2.
    return Promise.reject(error)
  },
)

export default api
