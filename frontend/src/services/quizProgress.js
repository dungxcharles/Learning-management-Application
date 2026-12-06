import { buildAssignmentProgress } from './assignmentProgress.js'

const STATUS_LABELS = {
  NOT_STARTED: 'Not Started', IN_PROGRESS: 'In Progress', SUBMITTED: 'Submitted', EXPIRED: 'Expired',
}

export function buildQuizProgress(response) {
  const scored = []
  const students = response.students.map((row) => {
    const numericScore = row.status === 'SUBMITTED' && row.score != null ? Number(row.score) : null
    if (numericScore != null) scored.push(Math.round(numericScore * 100))
    return { ...row, status: STATUS_LABELS[row.status], numericScore,
      score: numericScore == null ? '—' : numericScore.toFixed(2) }
  })
  const completed = response.students.filter((row) => row.status === 'SUBMITTED').length
  // Fill the existing cards from this roster; LP-03/04 sign-off remains separate.
  return {
    item: response.item, serverTime: response.serverTime, students,
    toComplete: students.length, completed, notCompleted: students.length - completed,
    average: scored.length ? (Math.round(scored.reduce((sum, value) => sum + value, 0) / scored.length) / 100).toFixed(2) : '—',
    highest: scored.length ? (Math.max(...scored) / 100).toFixed(2) : '—',
    lowest: scored.length ? (Math.min(...scored) / 100).toFixed(2) : '—',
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
        if (String(response.item.classId) !== String(classId) || String(response.item.id) !== String(itemId)) throw notFound()
        return buildQuizProgress(response)
      }
      if (itemType === 'assignment') {
        const [assignment, rows] = await Promise.all([
          source.readAssignment(itemId), source.listTeacherSubmissions(itemId),
        ])
        if (String(assignment.classId) !== String(classId) || assignment.status !== 'PUBLISHED') throw notFound()
        return buildAssignmentProgress({ id: assignment.id, title: assignment.title, type: 'assignment', deadline: assignment.deadline }, rows)
      }
      throw notFound()
    },
  }
}
