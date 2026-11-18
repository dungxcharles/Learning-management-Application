import { mockDb } from '../mock/db.js'

const AUTH_STORAGE_KEY = 'learnclass_auth_user'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

export const authService = {
  getCurrentUser() {
    try {
      const saved = localStorage.getItem(AUTH_STORAGE_KEY)
      return saved ? JSON.parse(saved) : null
    } catch {
      return null
    }
  },

  async login(username, password) {
    await delay()
    const db = mockDb.get()
    const user = db.users.find((u) => u.username === username && u.password === password)

    if (!user) {
      const error = new Error('Invalid username or password.')
      error.status = 401
      error.code = 'INVALID_CREDENTIALS'
      throw error
    }

    const session = {
      username: user.username,
      displayName: user.displayName,
      role: user.role,
    }
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session))
    return session
  },

  async demoLogin(role = 'TEACHER') {
    await delay(150)
    const db = mockDb.get()
    const user = db.users.find((u) => u.role === role)
    if (!user) {
      throw new Error('Demo account not found')
    }
    const session = {
      username: user.username,
      displayName: user.displayName,
      role: user.role,
    }
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session))
    return session
  },

  async loginAs(username) {
    await delay(150)
    const db = mockDb.get()
    const user = db.users.find((u) => u.username === username)
    if (!user) {
      throw new Error(`Demo account ${username} not found`)
    }
    const session = {
      username: user.username,
      displayName: user.displayName,
      role: user.role,
    }
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session))
    return session
  },

  async register({ username, password, displayName, role }) {
    await delay()
    const db = mockDb.get()

    // Validation
    if (!/^[a-z0-9_]{3,50}$/.test(username)) {
      const error = new Error('Username must be 3-50 alphanumeric characters or underscores.')
      error.status = 400
      error.code = 'INVALID_USERNAME'
      throw error
    }

    if (db.users.some((u) => u.username.toLowerCase() === username.toLowerCase())) {
      const error = new Error('Username is already taken.')
      error.status = 409
      error.code = 'USERNAME_TAKEN'
      throw error
    }

    if (!password || password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password)) {
      const error = new Error('Password must be at least 8 characters and contain both letters and numbers.')
      error.status = 400
      error.code = 'INVALID_PASSWORD'
      throw error
    }

    if (!displayName || displayName.trim().length < 2 || displayName.trim().length > 100) {
      const error = new Error('Display name must be between 2 and 100 characters.')
      error.status = 400
      error.code = 'INVALID_DISPLAY_NAME'
      throw error
    }

    const newUser = {
      username,
      password,
      displayName: displayName.trim(),
      role: role === 'TEACHER' ? 'TEACHER' : 'STUDENT',
    }

    db.users.push(newUser)

    return {
      username: newUser.username,
      displayName: newUser.displayName,
      role: newUser.role,
    }
  },

  async updateProfile({ displayName }) {
    await delay()
    const current = this.getCurrentUser()
    if (!current) {
      const error = new Error('Unauthorized')
      error.status = 401
      throw error
    }

    if (!displayName || displayName.trim().length < 2 || displayName.trim().length > 100) {
      const error = new Error('Display name must be between 2 and 100 characters.')
      error.status = 400
      error.code = 'INVALID_DISPLAY_NAME'
      throw error
    }

    const db = mockDb.get()
    const user = db.users.find((u) => u.username === current.username)
    if (user) {
      user.displayName = displayName.trim()
    }

    const updatedSession = { ...current, displayName: displayName.trim() }
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(updatedSession))
    return updatedSession
  },

  async changePassword({ currentPassword, newPassword }) {
    await delay()
    const current = this.getCurrentUser()
    if (!current) {
      const error = new Error('Unauthorized')
      error.status = 401
      throw error
    }

    const db = mockDb.get()
    const user = db.users.find((u) => u.username === current.username)
    if (!user || user.password !== currentPassword) {
      const error = new Error('Current password is incorrect.')
      error.status = 400
      error.code = 'WRONG_CURRENT_PASSWORD'
      throw error
    }

    if (!newPassword || newPassword.length < 8 || !/[A-Za-z]/.test(newPassword) || !/[0-9]/.test(newPassword)) {
      const error = new Error('New password must be at least 8 characters and contain both letters and numbers.')
      error.status = 400
      error.code = 'INVALID_NEW_PASSWORD'
      throw error
    }

    user.password = newPassword
    return { success: true }
  },

  logout() {
    localStorage.removeItem(AUTH_STORAGE_KEY)
  },
}

