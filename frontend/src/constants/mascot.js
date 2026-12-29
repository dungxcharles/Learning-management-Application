/**
 * Mascot Constants — ui-spec §4.5, FE-MO-03 §4, §6, §7, §8, §12
 * Orange cat mascot behaviors, pointer reaction zones, weighted effect pools, and timers.
 */

export const EFFECTS = {
  submit: [
    { id: 'paw-stamp', weight: 3, durationMs: 2400 },
    { id: 'cardboard-box', weight: 1, durationMs: 2800 },
    { id: 'crumple-paper', weight: 1, durationMs: 2600 },
    { id: 'knock-cup', weight: 1, durationMs: 2600 },
    { id: 'mouse-run', weight: 1, durationMs: 2800 },
  ],
  assign: [
    { id: 'fish-catch', weight: 1, durationMs: 3000 },
  ],
}

export const IDLE_BEHAVIORS = ['lick-fur', 'lick-paw', 'stretch']

export const SLEEP_VARIANTS = ['loaf', 'sleep-curl']

export const HIDDEN_SECTIONS = ['auth', 'quiz-taking', 'standalone']

// Sections where the mascot floats at the bottom right. In every other section it lives in the app sidebar.
export const FLOATING_SECTIONS = ['welcome', 'demo']

// The sidebar has free space for the mascot. Keep equal to the dock rule in styles/mascot.css.
export const MASCOT_DOCK_QUERY = '(min-width: 1024px) and (min-height: 580px)'

/** FE-D-36: outside Welcome the mascot appears only when it is docked in the sidebar, so it never covers a control. */
export function isMascotHidden(section, canDock) {
  if (HIDDEN_SECTIONS.includes(section)) return true
  return !FLOATING_SECTIONS.includes(section) && !canDock
}

// Pointer reaction thresholds (measured from center of mascot box)
export const RADIUS_NEAR = 150
export const RADIUS_FAR = 400
export const HYSTERESIS = 20
export const RADIUS_NEAR_EXIT = RADIUS_NEAR + HYSTERESIS // 170px
export const RADIUS_FAR_EXIT = 430 // 430px per FE-MO-03 §7.1 & TC-FE-MO-03-17

// Behavior timers
export const IDLE_MIN_MS = 5000
export const IDLE_MAX_MS = 10000
export const SLEEP_AFTER_MS = 30000
export const WAKE_DURATION_MS = 400
export const HISS_MAX_MS = 3000
export const TAP_DURATION_MS = 1200
export const TAP_COOLDOWN_MS = 1500
export const ENTRANCE_DELAY_MS = 1500
export const CHIP_DISMISS_MS = 3500
export const EFFECT_FALLBACK_MS = 3000

/**
 * Picks an effect id from a weighted pool, excluding lastId when pool has >= 2 entries.
 */
export function pickEffect(pool, lastId) {
  if (!pool || pool.length === 0) return null
  if (pool.length === 1) return pool[0].id

  const candidates = pool.filter((item) => item.id !== lastId)
  const list = candidates.length > 0 ? candidates : pool

  const totalWeight = list.reduce((sum, item) => sum + (item.weight || 1), 0)
  let roll = Math.random() * totalWeight

  for (const item of list) {
    roll -= item.weight || 1
    if (roll <= 0) {
      return item.id
    }
  }

  return list[list.length - 1].id
}

/**
 * Extracts mascot section key from URL pathname according to FE-MO-03 §5.
 */
export function getSectionFromPathname(pathname = '') {
  const path = String(pathname || '').trim().toLowerCase()

  if (path === '' || path === '/') {
    return 'welcome'
  }

  if (path.startsWith('/login') || path.startsWith('/register')) {
    return 'auth'
  }

  // Pages without the app sidebar
  if (['/401', '/403', '/404', '/409', '/network-error'].includes(path)) {
    return 'standalone'
  }
  if (path === '/demo-states') {
    return 'demo'
  }

  const classMatch = path.match(/^\/classes\/([^/]+)(?:\/(.*))?$/)
  if (classMatch) {
    const sub = (classMatch[2] || '').trim()

    if (sub === '' || sub === 'stream' || sub.startsWith('stream/')) {
      return 'stream'
    }
    if (sub === 'documents' || sub.startsWith('documents/')) {
      return 'documents'
    }
    if (sub === 'quizzes/take' || sub.startsWith('quizzes/take/')) {
      return 'quiz-taking'
    }
    if (sub === 'quizzes' || sub.startsWith('quizzes/')) {
      return 'quizzes'
    }
    if (sub === 'assignments' || sub.startsWith('assignments/')) {
      return 'assignments'
    }
    if (sub === 'members' || sub.startsWith('members/')) {
      return 'members'
    }
    if (sub === 'progress' || sub.startsWith('progress/')) {
      return 'progress'
    }

    return 'default'
  }

  return 'default'
}

/**
 * Finds effect metadata by event and id.
 */
export function getEffectMeta(event, id) {
  const pool = EFFECTS[event]
  if (!pool) return null
  return pool.find((item) => item.id === id) || null
}
