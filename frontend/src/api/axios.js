import axios from 'axios'
import { clearSessionStorage } from '../services/sessionStorage.js'
import { buildLoginUrl } from '../services/loginRedirect.js'

// Shared API client. Base path matches backend context-path (application.yml).
const api = axios.create({
  baseURL: '/api/v1',
})

function isCurrentToken(config) {
  const token = localStorage.getItem('jwt')
  return (config?.headers?.Authorization ?? '') === (token ? `Bearer ${token}` : '')
}

// Attach JWT to every request (Spec §10.2 / AU-04).
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('jwt')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Global error handling per Spec §9.2 (UI-01.05):
//  - Login AUTH_INVALID → let the form show its error without reloading
//  - Private API 401 → clear local session, redirect to /login?from=<current page>. Only when the rejected token
//    is still the stored one: a late 401 for an old token must not end a newer session (SUP-10).
//  - 503 and other failures say nothing about the session, so they never clear it (SUP-23)
//  - 403 → expose error so caller can toast "You don't have permission to access this"
//  - 409 → expose conflict reason so caller can toast + refresh data
// Error body shape is the unified format of Spec §10.2 (errorCode, message, fieldErrors).
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    const loginCredentialError = error.config?.handleLoginErrorLocally === true
      && error.response?.data?.errorCode === 'AUTH_INVALID'
    if (status === 401 && !loginCredentialError && isCurrentToken(error.config)) {
      clearSessionStorage()
      const loginUrl = buildLoginUrl(window.location)
      if (loginUrl) window.location.href = loginUrl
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
