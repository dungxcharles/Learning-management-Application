import api from '../api/axios.js'
import { clearSessionStorage } from './sessionStorage.js'

// FE-API-01 — authService nối API thật (backend port 8080, prefix /api/v1).
// JWT lưu ở localStorage['jwt'] (axios.js đọc key này — KHÔNG đổi key),
// user object cache ở localStorage['learnclass_auth_user'] để route guard đọc đồng bộ.

const AUTH_STORAGE_KEY = 'learnclass_auth_user'
const JWT_KEY = 'jwt'
const userListeners = new Set()

// Demo accounts có thật trong DB (dùng cho trang /demo-states)
const DEMO_PASSWORD = 'demo123'

function cacheUser(user) {
  if (user) localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(user))
  userListeners.forEach((listener) => listener(user))
}

/**
 * Resolve post-login destination from router location.state.from, preserving query string
 * while ensuring only internal relative paths starting with a single '/' are accepted.
 */
export function resolvePostLoginRedirect(fromLocation) {
  const pathname = typeof fromLocation?.pathname === 'string' ? fromLocation.pathname : ''
  if (!pathname || !pathname.startsWith('/') || pathname.startsWith('//')) {
    return '/classes'
  }
  const search = typeof fromLocation?.search === 'string' && fromLocation.search.startsWith('?')
    ? fromLocation.search
    : ''
  return `${pathname}${search}`
}

export const authService = {
  subscribe(listener) {
    userListeners.add(listener)
    return () => userListeners.delete(listener)
  },
  getCurrentUser() {
    try {
      const saved = localStorage.getItem(AUTH_STORAGE_KEY)
      return saved ? JSON.parse(saved) : null
    } catch {
      return null
    }
  },

  // AU-02.04 — POST /auth/login → 200 { accessToken, user }.
  // Lưu JWT rồi cache user; định tuyến theo role ở routes (home = /classes cho cả 2 role, U-18).
  async login(username, password) {
    const res = await api.post('/auth/login', {
      username: (username || '').trim(),
      password,
    }, { handleLoginErrorLocally: true })
    const { accessToken, user } = res.data
    localStorage.setItem(JWT_KEY, accessToken)
    cacheUser(user)
    return user
  },

  // AU-01.05 — POST /auth/register → 201. Trả về bản tóm tắt để trang register điều hướng về /login.
  async register({ username, password, confirmPassword, displayName, role }) {
    await api.post('/auth/register', {
      username: (username || '').trim(),
      password,
      confirmPassword,
      displayName: (displayName || '').trim(),
      role,
    })
    return {
      username: (username || '').trim().toLowerCase(),
      displayName: (displayName || '').trim(),
      role,
    }
  },

  // AU-03.01 — GET /users/me: khôi phục phiên khi F5 (có jwt mà chưa có cache user).
  // 401 thì interceptor của axios.js tự dọn token + về /login (AU-03.02).
  async fetchMe() {
    const res = await api.get('/users/me')
    cacheUser(res.data)
    return res.data
  },

  // Gọi một lần khi app khởi động (App.jsx): nếu có jwt thì khôi phục user từ /users/me.
  async initSession() {
    if (!localStorage.getItem(JWT_KEY)) return null
    const cached = this.getCurrentUser()
    if (cached) return cached
    try {
      return await this.fetchMe()
    } catch {
      return null
    }
  },

  // AU-05.04 — PUT /users/me { displayName } → 200 user mới (username/role chỉ đọc, backend tự bỏ qua).
  async updateProfile({ displayName }) {
    const res = await api.put('/users/me', { displayName: (displayName || '').trim() })
    cacheUser(res.data)
    return res.data
  },

  // AU-06.04 — PUT /users/me/password → 200 { accessToken, user }.
  // CHỈ khi nhận 200 mới thay token trong localStorage bằng accessToken mới.
  async changePassword({ currentPassword, newPassword, confirmPassword }) {
    const res = await api.put('/users/me/password', {
      currentPassword,
      newPassword,
      confirmPassword,
    })
    const { accessToken, user } = res.data
    if (accessToken) localStorage.setItem(JWT_KEY, accessToken)
    if (user) cacheUser(user)
    return res.data
  },

  // AU-03.04 — POST /auth/logout (có JWT) → 200; sau đó mới xóa token + cache ở trình duyệt.
  async logout() {
    try {
      await api.post('/auth/logout')
    } finally {
      clearSessionStorage()
      userListeners.forEach((listener) => listener(null))
    }
  },

  // PB-06.02 (G06) — Switch account strictly executes AU-03 server logout + full session wipe.
  // Never stores parallel JWTs or retains previous account cache.
  async switchAccount() {
    return this.logout()
  },

  // Chỉ còn cho trang /demo-states: đăng nhập tài khoản demo thật (demo_teacher/demo_student).
  async loginAs(username) {
    return this.login(username, DEMO_PASSWORD)
  },
}
