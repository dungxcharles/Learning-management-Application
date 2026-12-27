import { formatDateTimeGmt7 } from '../../utils/dateTime.js'

export const QUIZ_TIME_LIMIT_PRESETS = Object.freeze([15, 30, 45, 60, 90])
export const QUIZ_TIME_LIMIT_MIN = 1
export const QUIZ_TIME_LIMIT_MAX = 180

export function isQuizTimeLimitLocked(quiz) {
  return Boolean(quiz?.isLocked)
}

export function applyQuizTimeLimitPreset(currentValue, presetMinutes, { isLocked = false } = {}) {
  if (isLocked) return currentValue
  const numeric = Number(presetMinutes)
  if (!QUIZ_TIME_LIMIT_PRESETS.includes(numeric)) return currentValue
  return String(numeric)
}

export function isValidQuizTimeLimit(rawValue, { required = false } = {}) {
  const text = rawValue === null || rawValue === undefined ? '' : String(rawValue).trim()
  if (!text) return !required
  if (!/^\d+$/.test(text)) return false
  const numeric = Number(text)
  return Number.isInteger(numeric) && numeric >= QUIZ_TIME_LIMIT_MIN && numeric <= QUIZ_TIME_LIMIT_MAX
}

export function formatQuizDeadlineLabel(iso, noDeadlineLabel = 'No deadline') {
  if (!iso) return noDeadlineLabel
  const formatted = formatDateTimeGmt7(iso)
  return formatted === '—' ? noDeadlineLabel : `Deadline: ${formatted} GMT+7`
}
