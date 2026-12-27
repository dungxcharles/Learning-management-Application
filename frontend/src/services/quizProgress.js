import { buildAssignmentProgress, formatStatScore } from './assignmentProgress.js'

const STATUS_LABELS = {
  NOT_STARTED: 'Not Started', IN_PROGRESS: 'In Progress', SUBMITTED: 'Submitted', EXPIRED: 'Expired',
}

// LP-01/03/04: maps GET /classes/{classId}/progress?type=quiz&id={quizId},
// reading completion counts and score statistics directly from server stats.
export function buildQuizProgress(response) {
  if (!response?.stats || typeof response.stats !== 'object') {
    throw new Error('Progress response is missing server stats.')
  }
  const { stats } = response
  const rows = Array.isArray(response?.students) ? response.students : []
  const students = rows.map((row) => {
    const numericScore = row.status === 'SUBMITTED' && row.score != null ? Number(row.score) : null
    return {
      ...row,
      status: STATUS_LABELS[row.status] || row.status,
      numericScore,
      score: numericScore == null ? '—' : numericScore.toFixed(2),
    }
  })
  return {
    item: response.item,
    serverTime: response.serverTime ?? null,
    stats,
    students,
    toComplete: stats.eligible,
    completed: stats.completed,
    notCompleted: stats.incomplete,
    average: formatStatScore(stats.average),
    highest: formatStatScore(stats.max),
    lowest: formatStatScore(stats.min),
  }
}

function notFound() {
  const error = new Error('The selected item is no longer available in this class.')
  error.status = 404
  return error
}

export function createProgressReader(source) {
  return {
    async getProgressItems(classId) {
      const [quizRows, assignmentRows] = await Promise.all([
        source.listQuizzes(classId), source.listAssignments(classId),
      ])
      const map = (rows, type) => rows.filter((row) => row.status === 'PUBLISHED')
        .map((row) => ({ id: row.id, title: row.title, deadline: row.deadline, type }))
      const quizzes = map(quizRows, 'quiz'), assignments = map(assignmentRows, 'assignment')
      return { quizzes, assignments, all: [...quizzes, ...assignments] }
    },
    async getItemProgress(classId, itemId, itemType = 'quiz') {
      if (itemType === 'quiz') {
        const response = await source.readQuizProgress(classId, itemId)
        if (!response?.item || String(response.item.classId) !== String(classId) || String(response.item.id) !== String(itemId)) throw notFound()
        return buildQuizProgress(response)
      }
      if (itemType === 'assignment') {
        const response = await source.readAssignmentProgress(classId, itemId)
        if (!response?.item || response.item.type !== 'assignment'
          || String(response.item.classId) !== String(classId)
          || String(response.item.id) !== String(itemId)) throw notFound()
        return buildAssignmentProgress(response)
      }
      throw notFound()
    },
  }
}
