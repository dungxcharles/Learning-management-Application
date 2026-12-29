import { formatDateTimeGmt7 } from '../../utils/dateTime.js'

export function toQuizDeadlineInput(iso) {
  const formatted = formatDateTimeGmt7(iso)
  if (formatted === '—') return ''
  const [date, time] = formatted.split(' ')
  const [day, month, year] = date.split('/')
  return `${year}-${month}-${day}T${time}`
}

/** ISO string, null when there is no deadline, or undefined when `value` is not a date the API accepts. */
export function resolveQuizDeadline(value, originalDeadline) {
  // Preserve seconds/fractions when the displayed minute has not changed.
  if (originalDeadline && value === toQuizDeadlineInput(originalDeadline)) return originalDeadline
  if (!value) return null
  const parsed = new Date(`${value}:00+07:00`)
  return Number.isNaN(parsed.getTime()) ? undefined : parsed.toISOString()
}

/**
 * PM-01: a half-typed datetime-local field reports value '' with validity.badInput = true,
 * so an invalid deadline must not be mistaken for an empty one.
 */
export function readQuizDeadline({ value, badInput = false, originalDeadline = null }) {
  const deadline = badInput ? undefined : resolveQuizDeadline(value, originalDeadline)
  return deadline === undefined ? { deadline: null, invalid: true } : { deadline, invalid: false }
}

export function isQuizDeadlineLocked(quiz) {
  if (!quiz?.isLocked) return false
  const now = Date.parse(quiz.serverTime)
  const deadline = Date.parse(quiz.deadline)
  return !Number.isFinite(now) || !Number.isFinite(deadline) || now > deadline
}
