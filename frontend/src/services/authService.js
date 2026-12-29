import api from '../api/axios.js'
import { clearSessionStorage } from './sessionStorage.js'

// FE-API-01 — authService nối API thật (backend port 8080, prefix /api/v1).
// JWT lưu ở localStorage['jwt'] (axios.js đọc key này — KHÔNG đổi key),
// user object cache ở localStorage['learnclass_auth_user'] để route guard đọc đồng bộ.

const AUTH_STORAGE_KEY = 'learnclass_auth_user'
const JWT_KEY = 'jwt'
const userListeners = new Set()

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
  if (!pathname || !pathname.startsWith('/') || /^\/[/\\]/.test(pathname) || pathname.includes('\\')) {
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
  /** Identifies the signed-in session, so late results of an earlier session can be dropped. */
  getSessionToken() {
    return localStorage.getItem(JWT_KEY)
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

  // AU-03.01 — GET /users/me: khôi phục hoặc kiểm lại phiên khi F5.
  // 401 thì interceptor của axios.js tự dọn token + về /login (AU-03.02).
  async fetchMe() {
    const token = localStorage.getItem(JWT_KEY)
    const cachedBefore = localStorage.getItem(AUTH_STORAGE_KEY)
    const res = await api.get('/users/me')
    // Bỏ qua phản hồi cũ nếu trong lúc chờ đã đổi phiên hoặc hồ sơ đã được cập nhật
    const unchanged = localStorage.getItem(JWT_KEY) === token
      && localStorage.getItem(AUTH_STORAGE_KEY) === cachedBefore
    if (unchanged && JSON.stringify(res.data) !== cachedBefore) cacheUser(res.data)
    return res.data
  },

  // Gọi một lần khi app khởi động (App.jsx). Có cache thì dùng ngay để không nhấp nháy và kiểm lại phiên ở nền:
  // 401 do interceptor xử lý, lỗi khác giữ nguyên phiên (SUP-10). Chưa có cache thì phải chờ /users/me.
  async initSession() {
    if (!localStorage.getItem(JWT_KEY)) return null
    const cached = this.getCurrentUser()
    if (cached) {
      this.fetchMe().catch(() => {
        if (!localStorage.getItem(JWT_KEY)) cacheUser(null)
      })
      return cached
    }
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
}
