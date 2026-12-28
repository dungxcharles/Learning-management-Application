const STATUS_LABELS = {
  NOT_SUBMITTED: 'Not Submitted',
  PROCESSING: 'Processing',
  SUBMITTED: 'Submitted',
  GRADED: 'Graded',
  MISSING: 'Missing',
}

export function normalizeProgressQueryType(value) {
  const normalized = typeof value === 'string' ? value.trim().toLowerCase() : ''
  if (normalized === 'assignment' || normalized === 'assignments') return 'assignments'
  if (normalized === 'quiz' || normalized === 'quizzes') return 'quizzes'
  return null
}

/**
 * Resolve active tab ('quizzes' | 'assignments') and selectedId from URL query params (?type=&id=).
 * Falls back to the default first available item when params are omitted or id does not exist.
 */
export function resolveInitialProgressSelection(items, queryType = null, queryId = null) {
  const quizzes = Array.isArray(items?.quizzes) ? items.quizzes : []
  const assignments = Array.isArray(items?.assignments) ? items.assignments : []
  const normalizedType = normalizeProgressQueryType(queryType)
  const rawId = queryId === null || queryId === undefined ? '' : String(queryId).trim()

  if (normalizedType === 'assignments') {
    if (rawId) {
      const matched = assignments.find((item) => String(item.id) === rawId)
      if (matched) return { activeType: 'assignments', selectedId: String(matched.id) }
    } else {
      return {
        activeType: 'assignments',
        selectedId: assignments.length > 0 ? String(assignments[0].id) : '',
      }
    }
  }

  if (normalizedType === 'quizzes') {
    if (rawId) {
      const matched = quizzes.find((item) => String(item.id) === rawId)
      if (matched) return { activeType: 'quizzes', selectedId: String(matched.id) }
    } else {
      return {
        activeType: 'quizzes',
        selectedId: quizzes.length > 0 ? String(quizzes[0].id) : '',
      }
    }
  }

  if (quizzes.length > 0) {
    return { activeType: 'quizzes', selectedId: String(quizzes[0].id) }
  }
  if (assignments.length > 0) {
    return { activeType: 'assignments', selectedId: String(assignments[0].id) }
  }
  return { activeType: 'quizzes', selectedId: '' }
}

export function buildProgressSearchParams(activeType, selectedId) {
  const type = activeType === 'assignments' ? 'assignment' : 'quiz'
  const cleanId = selectedId === null || selectedId === undefined ? '' : String(selectedId).trim()
  return cleanId ? { type, id: cleanId } : { type }
}

export function formatStatScore(value) {
  if (value === null || value === undefined) return '—'
  const numeric = Number(value)
  return Number.isFinite(numeric) ? numeric.toFixed(2) : '—'
}

function requireServerStats(response) {
  if (!response?.stats || typeof response.stats !== 'object') {
    throw new Error('Progress response is missing server stats.')
  }
  return response.stats
}

// LP-02/03/04: maps GET /classes/{classId}/progress?type=assignment&id={assignmentId},
// reading completion counts and score statistics directly from server stats.
export function buildAssignmentProgress(response) {
  const stats = requireServerStats(response)
  const rows = Array.isArray(response?.students) ? response.students : []
  const students = rows.map((row) => {
    const numericScore = row.status === 'GRADED' && row.score !== null && row.score !== undefined
      ? Number(row.score)
      : null
    return {
      studentId: row.studentId ?? null,
      username: row.username,
      displayName: row.displayName,
      joinedAt: row.joinedAt ?? null,
      rawStatus: row.status,
      status: STATUS_LABELS[row.status] || row.status,
      submissionId: row.submissionId ?? null,
      submittedAt: row.submittedAt ?? null,
      onTimeProcessing: Boolean(row.onTimeProcessing),
      score: numericScore === null ? '—' : numericScore.toFixed(2),
      numericScore,
      feedback: row.feedback ?? null,
      gradedAt: row.gradedAt ?? null,
    }
  })

  return {
    item: response.item,
    serverTime: response.serverTime ?? null,
    stats,
    toComplete: stats.eligible,
    completed: stats.completed,
    notCompleted: stats.incomplete,
    submittedCount: stats.submitted ?? stats.completed,
    gradedCount: stats.graded ?? 0,
    average: formatStatScore(stats.average),
    highest: formatStatScore(stats.max),
    lowest: formatStatScore(stats.min),
    students,
  }
}
