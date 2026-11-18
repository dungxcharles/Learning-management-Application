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
      localStorage.removeItem('learnclass_auth_user')
      window.location.href = '/login'
    }
    // Normalize the unified error body of Spec §10.2 onto the axios error so
    // callers can read err.status / err.code / err.fieldErrors / err.message:
    //   { timestamp, status, errorCode, message, fieldErrors }
    // 400 → fieldErrors per field; 403/409 → message shown via toast (§9.2).
    const data = error.response?.data
    if (data && typeof data === 'object') {
      error.status = status
      error.code = data.errorCode
      error.fieldErrors = data.fieldErrors
      if (data.message) error.message = data.message
    } else if (!error.status) {
      error.status = status
    }
    return Promise.reject(error)
  },
)

export default api
