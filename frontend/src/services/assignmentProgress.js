const STATUS_LABELS = {
  NOT_SUBMITTED: 'Not Submitted',
  PROCESSING: 'Processing',
  SUBMITTED: 'Submitted',
  GRADED: 'Graded',
  MISSING: 'Missing',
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
