// Unrouted prototype pages only. Global production pages use overviewService.js.
import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'
import { buildClassEvents } from './legacyStreamService.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

function getUserClassesFromDb(db, currentUser) {
  if (!currentUser) return []
  if (currentUser.role === 'TEACHER') {
    return (db.classes || []).filter((c) => c.teacherId === currentUser.username)
  }
  return (db.classes || []).filter((c) =>
    (c.members || []).some((m) => m.username === currentUser.username)
  )
}

export const legacyOverviewService = {
  /**
   * Returns list of classes accessible by current user.
   */
  async getUserClasses() {
    await delay(100)
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    return getUserClassesFromDb(db, currentUser)
  },

  /**
   * Home aggregate: recent activity (up to 15 events) + upcoming deadlines (up to 6 items).
   */
  async getHome() {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const classes = getUserClassesFromDb(db, currentUser)
    const classIds = classes.map((c) => c.id)
    const classMap = {}
    classes.forEach((c) => {
      classMap[c.id] = c.name
    })

    // 1. Recent activity across user's classes
    let allEvents = []
    classes.forEach((cls) => {
      const events = buildClassEvents(db, cls.id)
      events.forEach((ev) => {
        allEvents.push({
          ...ev,
          className: cls.name,
        })
      })
    })
    allEvents.sort((a, b) => new Date(b.postedAt) - new Date(a.postedAt))
    const activity = allEvents.slice(0, 15)

    // 2. Upcoming deadlines: published quizzes & assignments with deadline > now
    const now = new Date()
    const deadlines = []

    classes.forEach((cls) => {
      // Quizzes
      const quizzes = (db.quizzes || []).filter(
        (q) => q.classId === cls.id && q.status === 'PUBLISHED'
      )
      quizzes.forEach((q) => {
        if (new Date(q.deadline) > now) {
          // If student, check if already submitted
          if (currentUser?.role === 'STUDENT') {
            const attempt = (db.quizAttempts || []).find(
              (a) => a.quizId === q.id && a.username === currentUser.username
            )
            if (attempt?.status === 'SUBMITTED') {
              return
            }
          }
          deadlines.push({
            id: q.id,
            type: 'Quiz',
            title: q.title,
            classId: cls.id,
            className: cls.name,
            deadline: q.deadline,
            targetPath: `/classes/${cls.id}/quizzes`,
          })
        }
      })

      // Assignments
      const assignments = (db.assignments || []).filter(
        (a) => a.classId === cls.id && a.status === 'PUBLISHED'
      )
      assignments.forEach((a) => {
        if (new Date(a.deadline) > now) {
          // If student, check if already submitted
          if (currentUser?.role === 'STUDENT') {
            const sub = (db.assignmentSubmissions || []).find(
              (s) => s.assignmentId === a.id && s.username === currentUser.username
            )
            if (sub) {
              return
            }
          }
          deadlines.push({
            id: a.id,
            type: 'Assignment',
            title: a.title,
            classId: cls.id,
            className: cls.name,
            deadline: a.deadline,
            targetPath: `/classes/${cls.id}/assignments`,
          })
        }
      })
    })

    deadlines.sort((a, b) => new Date(a.deadline) - new Date(b.deadline))
    const upcomingDeadlines = deadlines.slice(0, 6)

    return {
      activity,
      deadlines: upcomingDeadlines,
    }
  },

  /**
   * Documents across all user classes (or filtered classId).
   */
  async getAllDocuments({ classId } = {}) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    let classes = getUserClassesFromDb(db, currentUser)
    if (classId) {
      classes = classes.filter((c) => c.id === classId)
    }
    const classIds = classes.map((c) => c.id)
    const classMap = {}
    classes.forEach((c) => {
      classMap[c.id] = c.name
    })

    const docs = (db.documents || [])
      .filter((d) => classIds.includes(d.classId))
      .map((d) => ({
        ...d,
        className: classMap[d.classId] || d.classId,
      }))
      .sort((a, b) => new Date(b.uploadedAt) - new Date(a.uploadedAt))

    return docs
  },

  /**
   * Quizzes across user classes:
   * Teacher: draft & published
   * Student: published with own status and score
   */
  async getAllQuizzes({ classId } = {}) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    let classes = getUserClassesFromDb(db, currentUser)
    if (classId) {
      classes = classes.filter((c) => c.id === classId)
    }
    const classIds = classes.map((c) => c.id)
    const classMap = {}
    classes.forEach((c) => {
      classMap[c.id] = c.name
    })

    const isTeacher = currentUser?.role === 'TEACHER'
    const now = new Date()

    const rawQuizzes = (db.quizzes || []).filter((q) => classIds.includes(q.classId))

    if (isTeacher) {
      return rawQuizzes
        .map((q) => ({
          id: q.id,
          title: q.title,
          classId: q.classId,
          className: classMap[q.classId] || q.classId,
          deadline: q.deadline,
          status: q.status,
          questionCount: (q.questions || []).length,
          targetPath: `/classes/${q.classId}/quizzes`,
        }))
        .sort((a, b) => new Date(b.deadline) - new Date(a.deadline))
    }

    // Student: Published quizzes only
    const publishedQuizzes = rawQuizzes.filter((q) => q.status === 'PUBLISHED')
    return publishedQuizzes
      .map((q) => {
        const attempt = (db.quizAttempts || []).find(
          (a) => a.quizId === q.id && a.username === currentUser.username
        )

        let status = 'Not Started'
        let score = null
        if (attempt) {
          if (attempt.status === 'SUBMITTED') {
            status = 'Submitted'
            score = attempt.score
          } else if (attempt.status === 'IN_PROGRESS') {
            status = 'In Progress'
          }
        } else if (new Date(q.deadline) < now) {
          status = 'Expired'
        }

        return {
          id: q.id,
          title: q.title,
          classId: q.classId,
          className: classMap[q.classId] || q.classId,
          deadline: q.deadline,
          status,
          score: score !== null && score !== undefined ? score.toFixed(2) : null,
          numericScore: score,
          targetPath: `/classes/${q.classId}/quizzes`,
        }
      })
      .sort((a, b) => new Date(b.deadline) - new Date(a.deadline))
  },

  /**
   * Results across user classes:
   * Student: all submitted quizzes + submitted/graded assignments
   * Teacher: published quizzes + assignments with completed x/y and average
   */
  async getResults({ classId } = {}) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    let classes = getUserClassesFromDb(db, currentUser)
    if (classId) {
      classes = classes.filter((c) => c.id === classId)
    }
    const classIds = classes.map((c) => c.id)
    const classMap = {}
    classes.forEach((c) => {
      classMap[c.id] = c.name
    })

    const isTeacher = currentUser?.role === 'TEACHER'

    if (!isTeacher) {
      // Student: submitted quizzes + submitted/graded assignments
      const results = []

      // 1. Quizzes
      const studentAttempts = (db.quizAttempts || []).filter(
        (a) => a.username === currentUser.username && a.status === 'SUBMITTED'
      )
      studentAttempts.forEach((att) => {
        const quiz = (db.quizzes || []).find((q) => q.id === att.quizId)
        if (quiz && classIds.includes(quiz.classId)) {
          results.push({
            id: `q-${att.id}`,
            itemId: quiz.id,
            type: 'Quiz',
            title: quiz.title,
            classId: quiz.classId,
            className: classMap[quiz.classId] || quiz.classId,
            submittedAt: att.submittedAt,
            score: att.score !== null && att.score !== undefined ? att.score.toFixed(2) : '—',
            numericScore: att.score,
            isAwaitingGrade: false,
            targetPath: `/classes/${quiz.classId}/quizzes`,
          })
        }
      })

      // 2. Assignments
      const studentSubs = (db.assignmentSubmissions || []).filter(
        (s) => s.username === currentUser.username
      )
      studentSubs.forEach((sub) => {
        const asg = (db.assignments || []).find((a) => a.id === sub.assignmentId)
        if (asg && classIds.includes(asg.classId)) {
          const isGraded = sub.grade !== null && sub.grade !== undefined
          results.push({
            id: `a-${sub.id}`,
            itemId: asg.id,
            type: 'Assignment',
            title: asg.title,
            classId: asg.classId,
            className: classMap[asg.classId] || asg.classId,
            submittedAt: sub.submittedAt,
            score: isGraded ? sub.grade.toFixed(2) : null,
            numericScore: sub.grade,
            isAwaitingGrade: !isGraded,
            targetPath: `/classes/${asg.classId}/assignments`,
          })
        }
      })

      return results.sort((a, b) => new Date(b.submittedAt) - new Date(a.submittedAt))
    }

    // Teacher: published items with completion and class average
    const items = []

    classes.forEach((cls) => {
      // Published Quizzes
      const quizzes = (db.quizzes || []).filter(
        (q) => q.classId === cls.id && q.status === 'PUBLISHED'
      )
      quizzes.forEach((q) => {
        const deadline = new Date(q.deadline)
        const eligible = (cls.members || []).filter(
          (m) => new Date(m.joinedAt) <= deadline
        )
        const attempts = (db.quizAttempts || []).filter(
          (a) => a.quizId === q.id && a.status === 'SUBMITTED'
        )
        const scores = attempts
          .map((a) => a.score)
          .filter((s) => s !== null && s !== undefined)

        const avg =
          scores.length > 0
            ? (scores.reduce((acc, v) => acc + v, 0) / scores.length).toFixed(2)
            : '—'

        items.push({
          id: q.id,
          type: 'Quiz',
          title: q.title,
          classId: cls.id,
          className: cls.name,
          completed: attempts.length,
          toComplete: eligible.length,
          average: avg,
          numericAverage: scores.length > 0 ? scores.reduce((acc, v) => acc + v, 0) / scores.length : null,
          deadline: q.deadline,
          targetPath: `/classes/${cls.id}/progress`,
        })
      })

      // Published Assignments
      const assignments = (db.assignments || []).filter(
        (a) => a.classId === cls.id && a.status === 'PUBLISHED'
      )
      assignments.forEach((a) => {
        const deadline = new Date(a.deadline)
        const eligible = (cls.members || []).filter(
          (m) => new Date(m.joinedAt) <= deadline
        )
        const subs = (db.assignmentSubmissions || []).filter(
          (s) => s.assignmentId === a.id
        )
        const scores = subs
          .map((s) => s.grade)
          .filter((g) => g !== null && g !== undefined)

        const avg =
          scores.length > 0
            ? (scores.reduce((acc, v) => acc + v, 0) / scores.length).toFixed(2)
            : '—'

        items.push({
          id: a.id,
          type: 'Assignment',
          title: a.title,
          classId: cls.id,
          className: cls.name,
          completed: subs.length,
          toComplete: eligible.length,
          average: avg,
          numericAverage: scores.length > 0 ? scores.reduce((acc, v) => acc + v, 0) / scores.length : null,
          deadline: a.deadline,
          targetPath: `/classes/${cls.id}/progress`,
        })
      })
    })

    return items.sort((a, b) => new Date(b.deadline) - new Date(a.deadline))
  },
}
