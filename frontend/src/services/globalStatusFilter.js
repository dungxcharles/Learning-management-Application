/**
 * PB-06.01 (G07) — Pure advanced status filtering for /quizzes and /assignments.
 * Strictly relies on backend status fields and serverTime (NEVER Date.now() / client clock).
 */

export const READY_TO_GRADE_MAX_CONCURRENCY = 4

const STUDENT_OPTIONS = Object.freeze([
  { id: 'all', label: 'All' },
  { id: 'upcoming', label: 'Upcoming' },
  { id: 'past_due', label: 'Past due' },
  { id: 'submitted_returned', label: 'Submitted / Returned' },
])

const TEACHER_QUIZ_OPTIONS = Object.freeze([
  { id: 'all', label: 'All' },
  { id: 'upcoming', label: 'Upcoming' },
  { id: 'draft', label: 'Draft' },
  { id: 'past_due', label: 'Past due' },
])

const TEACHER_ASSIGNMENT_OPTIONS = Object.freeze([
  { id: 'all', label: 'All' },
  { id: 'upcoming', label: 'Upcoming' },
  { id: 'ready_to_grade', label: 'Ready to grade' },
  { id: 'draft', label: 'Draft' },
  { id: 'past_due', label: 'Past due' },
])

const ISO_UTC_PATTERN = /^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2})(?:\.(\d+))?(Z|[+-]\d{2}:\d{2})$/

export function getStatusFilterOptions(kind, role) {
  if (role === 'TEACHER') {
    return kind === 'assignments' ? TEACHER_ASSIGNMENT_OPTIONS : TEACHER_QUIZ_OPTIONS
  }
  return STUDENT_OPTIONS
}

export function normalizeStatusFilter(value, kind, role) {
  const options = getStatusFilterOptions(kind, role)
  const candidate = typeof value === 'string' ? value.trim().toLowerCase() : ''
  return options.some((opt) => opt.id === candidate) ? candidate : 'all'
}

export function buildGlobalFilterParams({ classId = '', status = 'all' } = {}) {
  const next = {}
  const cleanClassId = String(classId ?? '').trim()
  if (cleanClassId) next.classId = cleanClassId
  const cleanStatus = String(status ?? '').trim().toLowerCase()
  if (cleanStatus && cleanStatus !== 'all') next.status = cleanStatus
  return next
}

/**
 * Parses an ISO-8601 timestamp into exact epoch microseconds (BigInt) without calling Date.now().
 * Returns null if invalid or missing.
 */
export function parseServerTimestamp(iso) {
  if (typeof iso !== 'string' || !iso.trim()) return null
  const trimmed = iso.trim()
  const match = ISO_UTC_PATTERN.exec(trimmed)
  if (match) {
    const baseMs = Date.parse(`${match[1]}${match[3]}`)
    if (!Number.isFinite(baseMs)) return null
    const frac = (match[2] || '').padEnd(6, '0').slice(0, 6)
    return BigInt(baseMs) * 1000n + BigInt(frac)
  }
  const ms = Date.parse(trimmed)
  if (!Number.isFinite(ms)) return null
  return BigInt(ms) * 1000n
}

export function resourceProgressKey(item) {
  return `${item.classId}:${item.id}`
}

/**
 * Compares deadline against serverTime strictly using server timestamps.
 * Matches Spec.md §5.2 & backend `now.isAfter(deadline)`:
 * returns true if deadline < serverTime (serverTime > deadline), false if serverTime <= deadline, null if indeterminate.
 */
export function isPastDueByServerTime(deadline, serverTime) {
  const deadlineUs = parseServerTimestamp(deadline)
  const serverUs = parseServerTimestamp(serverTime)
  if (deadlineUs === null || serverUs === null) return null
  return deadlineUs < serverUs
}

export function isAssignmentReadyToGrade(item, progressStats, fallbackServerTime = null) {
  if (!item || item.status !== 'PUBLISHED') return false
  const pastDue = isPastDueByServerTime(item.deadline, item.serverTime || fallbackServerTime)
  if (pastDue !== true) return false
  if (!progressStats || typeof progressStats !== 'object') return false
  const submitted = Number(progressStats.submitted)
  const graded = Number(progressStats.graded)
  if (!Number.isFinite(submitted) || !Number.isFinite(graded)) return false
  return submitted > graded
}

export function matchesStatusFilter(item, statusFilter, { kind, role, serverTime = null, progressByKey = null } = {}) {
  const normalized = normalizeStatusFilter(statusFilter, kind, role)
  if (normalized === 'all') return true
  if (!item || typeof item !== 'object') return false

  const effectiveServerTime = item.serverTime || serverTime
  const pastDue = isPastDueByServerTime(item.deadline, effectiveServerTime)

  if (role === 'TEACHER') {
    if (normalized === 'draft') {
      return item.status === 'DRAFT'
    }
    if (item.status !== 'PUBLISHED') return false
    if (normalized === 'upcoming') {
      return pastDue === false
    }
    if (normalized === 'past_due') {
      return pastDue === true
    }
    if (normalized === 'ready_to_grade') {
      if (kind !== 'assignments') return false
      const entry = progressByKey instanceof Map
        ? progressByKey.get(resourceProgressKey(item))
        : progressByKey?.[resourceProgressKey(item)]
      return isAssignmentReadyToGrade(item, entry?.stats, effectiveServerTime)
    }
    return false
  }

  // Student grouping strictly from server status + serverTime
  const studentStatus = item.studentStatus
  const hasSubmittedOrGraded = kind === 'assignments'
    ? studentStatus === 'SUBMITTED' || studentStatus === 'GRADED' || Boolean(item.ownSubmission)
    : studentStatus === 'SUBMITTED'

  if (normalized === 'submitted_returned') {
    return hasSubmittedOrGraded
  }

  // Late-join ineligible items (studentStatus == null) belong only to 'all'
  if (studentStatus == null || hasSubmittedOrGraded) {
    return false
  }

  if (normalized === 'upcoming') {
    if (studentStatus === 'EXPIRED' || studentStatus === 'MISSING') return false
    return item.status === 'PUBLISHED' && pastDue === false
  }

  if (normalized === 'past_due') {
    if (studentStatus === 'EXPIRED' || studentStatus === 'MISSING') return true
    return item.status === 'PUBLISHED' && pastDue === true
  }

  return false
}

export function filterResourcesByStatus(items, statusFilter, options) {
  const list = Array.isArray(items) ? items : []
  const normalized = normalizeStatusFilter(statusFilter, options?.kind, options?.role)
  if (normalized === 'all') return list
  return list.filter((item) => matchesStatusFilter(item, normalized, options))
}

export function countResourcesByStatus(items, options) {
  const list = Array.isArray(items) ? items : []
  const optionsList = getStatusFilterOptions(options?.kind, options?.role)
  const counts = {}
  for (const opt of optionsList) {
    counts[opt.id] = opt.id === 'all'
      ? list.length
      : list.filter((item) => matchesStatusFilter(item, opt.id, options)).length
  }
  return counts
}

/**
 * Fetches LP-02..04 progress stats ONLY for Teacher past-due PUBLISHED assignments
 * to compute Ready to grade accurately (concurrency <= 4, AbortController, partial-error retry).
 */
export async function collectReadyToGradeProgress(
  assignments,
  readProgress,
  { signal, previousMap = null, serverTime = null } = {},
) {
  const nextMap = new Map()
  const candidates = (Array.isArray(assignments) ? assignments : []).filter((item) => (
    item &&
    item.status === 'PUBLISHED' &&
    isPastDueByServerTime(item.deadline, item.serverTime || serverTime) === true
  ))

  if (candidates.length === 0 || signal?.aborted) {
    return { map: nextMap, failures: [] }
  }

  const pending = []
  for (const item of candidates) {
    const key = resourceProgressKey(item)
    const kept = previousMap instanceof Map ? previousMap.get(key) : null
    if (kept && !kept.error && kept.stats) {
      nextMap.set(key, kept)
    } else {
      pending.push(item)
    }
  }

  const failures = []
  if (pending.length > 0) {
    let cursor = 0
    async function worker() {
      while (cursor < pending.length && !signal?.aborted) {
        const item = pending[cursor++]
        const key = resourceProgressKey(item)
        try {
          const response = await readProgress(item.classId, item.id, signal)
          if (signal?.aborted) return
          if (!response || typeof response !== 'object' || !response.stats) {
            throw new Error('Invalid assignment progress response')
          }
          nextMap.set(key, {
            classId: item.classId,
            assignmentId: item.id,
            title: item.title,
            className: item.className,
            stats: response.stats,
            serverTime: response.serverTime || null,
          })
        } catch (error) {
          if (signal?.aborted) throw error
          const failure = {
            key,
            classId: item.classId,
            assignmentId: item.id,
            title: item.title,
            className: item.className,
            error,
          }
          nextMap.set(key, failure)
          failures.push(failure)
        }
      }
    }
    await Promise.all(
      Array.from({ length: Math.min(READY_TO_GRADE_MAX_CONCURRENCY, pending.length) }, worker),
    )
  }

  return { map: nextMap, failures }
}
