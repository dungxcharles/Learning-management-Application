const STATUS_LABELS = {
  NOT_SUBMITTED: 'Not Submitted',
  PROCESSING: 'Processing',
  SUBMITTED: 'Submitted',
  GRADED: 'Graded',
  MISSING: 'Missing',
}

// AS-08 reads the same current submissions used by the Teacher grading table.
export function buildAssignmentProgress(item, rows) {
  const scored = []
  let submittedCount = 0
  let gradedCount = 0
  const students = rows.map((row) => {
    if (row.status === 'SUBMITTED' || row.status === 'GRADED') submittedCount++
    if (row.status === 'GRADED') gradedCount++
    const numericScore = row.score == null ? null : Number(row.score)
    if (row.status === 'GRADED' && numericScore !== null) scored.push(Math.round(numericScore * 100))
    return {
      username: row.username,
      displayName: row.displayName,
      status: STATUS_LABELS[row.status] || row.status,
      score: numericScore === null ? '—' : numericScore.toFixed(2),
      numericScore,
      feedback: row.feedback ?? null,
      submittedAt: row.submittedAt,
    }
  })
  const toComplete = rows.length
  const completed = submittedCount
  const average = scored.length ? (Math.round(scored.reduce((sum, cents) => sum + cents, 0) / scored.length) / 100).toFixed(2) : '—'
  const highest = scored.length ? (Math.max(...scored) / 100).toFixed(2) : '—'
  const lowest = scored.length ? (Math.min(...scored) / 100).toFixed(2) : '—'
  return {
    item, toComplete, completed, notCompleted: toComplete - completed,
    average, highest, lowest, gradedCount, submittedCount, students,
  }
}
