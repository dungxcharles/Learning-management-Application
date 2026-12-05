import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'
import { assignmentService } from './assignmentService.js'
import { buildAssignmentProgress } from './assignmentProgress.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

export const progressService = {
  async getProgressItems(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const mockClass = db.classes.find((c) => c.id === classId)
    const quizzes = mockClass ? db.quizzes
      .filter((q) => q.classId === classId && q.status === 'PUBLISHED')
      .map((q) => ({ id: q.id, title: q.title, type: 'quiz', deadline: q.deadline })) : []

    const assignmentSource = mockClass ? db.assignments : await assignmentService.listAssignments(classId)
    const assignments = assignmentSource
      .filter((a) => (mockClass ? a.classId === classId : true) && a.status === 'PUBLISHED')
      .map((a) => ({ id: a.id, title: a.title, type: 'assignment', deadline: a.deadline }))

    return {
      quizzes,
      assignments,
      all: [...quizzes, ...assignments],
    }
  },

  async getItemProgress(classId, itemId, itemType = 'quiz') {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const cls = db.classes.find((c) => c.id === classId)
    if (!cls && itemType === 'assignment') {
      const [assignment, rows] = await Promise.all([
        assignmentService.readAssignment(itemId),
        assignmentService.listTeacherSubmissions(itemId),
      ])
      if (String(assignment.classId) !== String(classId) || assignment.status !== 'PUBLISHED') {
        const err = new Error('Assignment not found')
        err.status = 404
        throw err
      }
      return buildAssignmentProgress({ id: assignment.id, title: assignment.title, type: 'assignment', deadline: assignment.deadline }, rows)
    }
    if (!cls) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }

    let item = null
    if (itemType === 'quiz') {
      item = db.quizzes.find((q) => q.id === itemId)
    } else {
      item = db.assignments.find((a) => a.id === itemId)
    }

    if (!item) {
      const err = new Error('Item not found')
      err.status = 404
      throw err
    }

    const deadline = new Date(item.deadline)
    const isPastDeadline = deadline < new Date()

    // LP-02 rule: only students whose joinedAt <= deadline are eligible
    const eligibleMembers = cls.members.filter(
      (m) => new Date(m.joinedAt) <= deadline
    )

    const studentRows = []
    const scores = []
    let completedCount = 0
    let gradedCount = 0
    let submittedCount = 0

    if (itemType === 'quiz') {
      eligibleMembers.forEach((member) => {
        const attempt = db.quizAttempts.find(
          (a) => a.quizId === itemId && a.username === member.username
        )

        let status = 'Not Started'
        let score = null
        let submittedAt = null

        if (attempt) {
          if (attempt.status === 'SUBMITTED') {
            status = 'Submitted'
            score = attempt.score
            submittedAt = attempt.submittedAt
            completedCount++
            if (score !== null && score !== undefined) {
              scores.push(score)
            }
          } else if (attempt.status === 'IN_PROGRESS') {
            status = 'In Progress'
          }
        } else if (isPastDeadline) {
          status = 'Expired'
        }

        studentRows.push({
          username: member.username,
          displayName: member.displayName,
          status,
          score: score !== null ? score.toFixed(2) : '—',
          numericScore: score,
          submittedAt,
        })
      })
    } else {
      // Assignment
      eligibleMembers.forEach((member) => {
        const sub = db.assignmentSubmissions.find(
          (s) => s.assignmentId === itemId && s.username === member.username
        )

        let status = 'Not Submitted'
        let score = null
        let submittedAt = null

        if (sub) {
          submittedCount++
          submittedAt = sub.submittedAt
          if (sub.grade !== null) {
            status = 'Graded'
            score = sub.grade
            gradedCount++
            completedCount++
            scores.push(score)
          } else {
            status = 'Submitted'
            completedCount++
          }
        } else if (isPastDeadline) {
          status = 'Missing'
        }

        studentRows.push({
          username: member.username,
          displayName: member.displayName,
          status,
          score: score !== null ? score.toFixed(2) : '—',
          numericScore: score,
          submittedAt,
        })
      })
    }

    const toComplete = eligibleMembers.length
    const notCompleted = Math.max(0, toComplete - completedCount)

    let average = '—'
    let highest = '—'
    let lowest = '—'

    if (scores.length > 0) {
      const sum = scores.reduce((acc, v) => acc + v, 0)
      average = (sum / scores.length).toFixed(2)
      highest = Math.max(...scores).toFixed(2)
      lowest = Math.min(...scores).toFixed(2)
    }

    return {
      item,
      toComplete,
      completed: completedCount,
      notCompleted,
      average,
      highest,
      lowest,
      gradedCount,
      submittedCount,
      students: studentRows,
    }
  },
}

