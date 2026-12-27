const STATUS_LABELS = {
  NOT_SUBMITTED: 'Not Submitted',
  PROCESSING: 'Processing',
  SUBMITTED: 'Submitted',
  GRADED: 'Graded',
  MISSING: 'Missing',
}

// LP-02: maps GET /classes/{classId}/progress?type=assignment&id={assignmentId},
// sharing submission, processing, and grading state with AS-06/07/08.
export function buildAssignmentProgress(response) {
  const rows = Array.isArray(response?.students) ? response.students : []
  const scored = []
  let submittedCount = 0
  let gradedCount = 0
  const students = rows.map((row) => {
    if (row.status === 'SUBMITTED' || row.status === 'GRADED') submittedCount++
    if (row.status === 'GRADED') gradedCount++
    const numericScore = row.status === 'GRADED' && row.score !== null && row.score !== undefined
      ? Number(row.score)
      : null
    if (numericScore !== null) scored.push(Math.round(numericScore * 100))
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
  const toComplete = rows.length
  const completed = submittedCount
  const average = scored.length ? (Math.round(scored.reduce((sum, cents) => sum + cents, 0) / scored.length) / 100).toFixed(2) : '—'
  const highest = scored.length ? (Math.max(...scored) / 100).toFixed(2) : '—'
  const lowest = scored.length ? (Math.min(...scored) / 100).toFixed(2) : '—'
  // Fill the existing cards from this roster; LP-03/04 server stats sign-off remains separate.
  return {
    item: response.item,
    serverTime: response.serverTime ?? null,
    toComplete,
    completed,
    notCompleted: toComplete - completed,
    average,
    highest,
    lowest,
    gradedCount,
    submittedCount,
    students,
  }
}
