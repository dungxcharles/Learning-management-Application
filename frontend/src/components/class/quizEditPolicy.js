import { formatDateTimeGmt7 } from '../../utils/dateTime.js'

export function toQuizDeadlineInput(iso) {
  const formatted = formatDateTimeGmt7(iso)
  if (formatted === '—') return ''
  const [date, time] = formatted.split(' ')
  const [day, month, year] = date.split('/')
  return `${year}-${month}-${day}T${time}`
}

export function resolveQuizDeadline(value, originalDeadline) {
  // Preserve seconds/fractions when the displayed minute has not changed.
  if (originalDeadline && value === toQuizDeadlineInput(originalDeadline)) return originalDeadline
  return value ? new Date(`${value}:00+07:00`).toISOString() : null
}

export function isQuizDeadlineLocked(quiz) {
  if (!quiz?.isLocked) return false
  const now = Date.parse(quiz.serverTime)
  const deadline = Date.parse(quiz.deadline)
  return !Number.isFinite(now) || !Number.isFinite(deadline) || now > deadline
}
