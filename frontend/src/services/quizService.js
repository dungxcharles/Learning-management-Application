import api from '../api/axios.js'
import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

function adaptQuiz(quiz) {
  const deadlinePassed = quiz.deadline ? new Date(quiz.deadline) < new Date() : false
  return {
    ...quiz,
    description: quiz.description ?? '',
    deadline: quiz.deadline ?? null,
    timeLimit: quiz.timeLimit ?? null,
    shuffleQuestions: Boolean(quiz.shuffleQuestions),
    shuffleOptions: Boolean(quiz.shuffleOptions),
    questions: Array.isArray(quiz.questions) ? quiz.questions : [],
    attemptCount: quiz.attemptCount ?? 0,
    isLocked: Boolean(quiz.isLocked),
    studentStatus: quiz.studentStatus ?? (deadlinePassed ? 'EXPIRED' : 'NOT_STARTED'),
    score: quiz.score ?? null,
    attemptId: quiz.attemptId ?? null,
  }
}

function adaptQuestion(q) {
  const opts = Array.isArray(q.options) ? q.options : []
  const correctIndex = Math.max(0, opts.findIndex((o) => Boolean(o.isCorrect)))
  return {
    id: q.id,
    orderIndex: q.orderIndex,
    text: q.content ?? '',
    options: [0, 1, 2, 3].map((i) => opts[i]?.content ?? ''),
    optionIds: opts.map((o) => o.id),
    correctIndex,
  }
}

export const quizService = {
  async getQuizzes(classId) {
    const response = await api.get(`/classes/${classId}/quizzes`)
    return response.data.map(adaptQuiz)
  },

  async getQuizById(quizId) {
    const response = await api.get(`/quizzes/${quizId}`)
    return adaptQuiz(response.data)
  },

  async createQuiz(classId, data) {
    const payload = {
      title: data.title,
      description: data.description?.trim() ? data.description.trim() : null,
      deadline: data.deadline || null,
      timeLimit: data.timeLimit === '' || data.timeLimit == null ? null : Number(data.timeLimit),
      shuffleQuestions: Boolean(data.shuffleQuestions),
      shuffleOptions: Boolean(data.shuffleOptions),
    }
    const response = await api.post(`/classes/${classId}/quizzes`, payload)
    return adaptQuiz(response.data)
  },

  async getQuestions(quizId) {
    const response = await api.get(`/quizzes/${quizId}/questions`)
    return response.data.map(adaptQuestion)
  },

  async saveQuestions(quizId, questions) {
    const payload = {
      questions: questions.map((q) => ({
        content: q.text ?? '',
        options: (q.options || []).map((optText, idx) => ({
          content: optText ?? '',
          isCorrect: idx === q.correctIndex,
        })),
      })),
    }
    const response = await api.put(`/quizzes/${quizId}/questions`, payload)
    return response.data.map(adaptQuestion)
  },

  async updateQuiz(quizId, data) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    if (!quiz) {
      const err = new Error('Quiz not found')
      err.status = 404
      throw err
    }

    const attempts = db.quizAttempts.filter((a) => a.quizId === quizId)
    const isLocked = attempts.length > 0

    if (isLocked) {
      // Only title, description, and extending deadline are permitted
      if (data.title) quiz.title = data.title.trim()
      if (data.description !== undefined) quiz.description = data.description.trim()
      if (data.deadline) {
        if (new Date(data.deadline) < new Date(quiz.deadline)) {
          const err = new Error('Cannot shorten deadline for a quiz that has active attempts.')
          err.status = 400
          throw err
        }
        quiz.deadline = data.deadline
      }
      return quiz
    }

    // Unlocked: full edit
    if (!data.title || !data.title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    quiz.title = data.title.trim()
    quiz.description = data.description?.trim() || ''
    quiz.deadline = data.deadline
    quiz.timeLimit = Number(data.timeLimit)
    quiz.shuffleQuestions = Boolean(data.shuffleQuestions)
    quiz.shuffleOptions = Boolean(data.shuffleOptions)
    if (data.questions) {
      quiz.questions = data.questions
    }

    return quiz
  },

  async publishQuiz(quizId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    if (!quiz) {
      const err = new Error('Quiz not found')
      err.status = 404
      throw err
    }

    // Check QZ-03 rules
    if (!quiz.title || !quiz.title.trim()) {
      const err = new Error('Quiz title is required.')
      err.status = 400
      throw err
    }

    if (!quiz.deadline || new Date(quiz.deadline) <= new Date()) {
      const err = new Error('Deadline must be in the future to publish.')
      err.status = 400
      throw err
    }

    if (!quiz.timeLimit || quiz.timeLimit < 1 || quiz.timeLimit > 180) {
      const err = new Error('Time limit must be between 1 and 180 minutes.')
      err.status = 400
      throw err
    }

    if (!quiz.questions || quiz.questions.length === 0) {
      const err = new Error('Quiz must have at least one question to publish.')
      err.status = 400
      throw err
    }

    for (let i = 0; i < quiz.questions.length; i++) {
      const q = quiz.questions[i]
      if (!q.text || !q.text.trim()) {
        const err = new Error(`Question ${i + 1} is missing text.`)
        err.status = 400
        throw err
      }
      if (!q.options || q.options.length !== 4 || q.options.some((opt) => !opt || !opt.trim())) {
        const err = new Error(`Question ${i + 1} must have exactly four non-empty options.`)
        err.status = 400
        throw err
      }
      if (q.correctIndex === undefined || q.correctIndex < 0 || q.correctIndex > 3) {
        const err = new Error(`Question ${i + 1} must have a correct option selected.`)
        err.status = 400
        throw err
      }
    }

    quiz.status = 'PUBLISHED'
    quiz.publishedAt = new Date().toISOString()
    return quiz
  },

  async deleteQuiz(quizId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const attempts = db.quizAttempts.filter((a) => a.quizId === quizId)
    if (attempts.length > 0) {
      const err = new Error('Cannot delete quiz: Students have already submitted or started attempts.')
      err.status = 409
      err.code = 'QUIZ_HAS_ATTEMPTS'
      throw err
    }

    const idx = db.quizzes.findIndex((q) => q.id === quizId)
    if (idx === -1) {
      const err = new Error('Quiz not found')
      err.status = 404
      throw err
    }

    db.quizzes.splice(idx, 1)
    return { success: true }
  },

  async startAttempt(quizId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'STUDENT') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    if (!quiz || quiz.status !== 'PUBLISHED') {
      const err = new Error('Quiz not available')
      err.status = 404
      throw err
    }

    // Check existing attempt
    let attempt = db.quizAttempts.find(
      (a) => a.quizId === quizId && a.username === currentUser.username
    )

    if (attempt) {
      if (attempt.status === 'SUBMITTED') {
        const err = new Error('You have already submitted this quiz.')
        err.status = 400
        err.code = 'ALREADY_SUBMITTED'
        throw err
      }
      return { attempt, quiz }
    }

    // Check deadline
    if (new Date(quiz.deadline) <= new Date()) {
      const err = new Error('Quiz deadline has passed.')
      err.status = 400
      err.code = 'DEADLINE_EXCEEDED'
      throw err
    }

    // Create new attempt
    attempt = {
      id: `att-${Date.now()}`,
      quizId,
      username: currentUser.username,
      status: 'IN_PROGRESS',
      startedAt: new Date().toISOString(),
      submittedAt: null,
      score: null,
      correctCount: 0,
      totalQuestions: quiz.questions.length,
      answers: {},
    }

    db.quizAttempts.push(attempt)
    return { attempt, quiz }
  },

  async getAttempt(quizId) {
    await delay(150)
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const attempt = db.quizAttempts.find(
      (a) => a.quizId === quizId && a.username === currentUser?.username
    )
    return attempt || null
  },

  async saveAnswer(quizId, questionId, optionIndex) {
    await delay(100)
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const attempt = db.quizAttempts.find(
      (a) => a.quizId === quizId && a.username === currentUser?.username
    )
    if (!attempt || attempt.status !== 'IN_PROGRESS') {
      const err = new Error('No active quiz attempt.')
      err.status = 400
      throw err
    }

    attempt.answers[questionId] = optionIndex
    return { success: true, savedAt: new Date().toISOString() }
  },

  async submitAttempt(quizId, finalAnswers) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    const attempt = db.quizAttempts.find(
      (a) => a.quizId === quizId && a.username === currentUser?.username
    )

    if (!quiz || !attempt) {
      const err = new Error('Attempt not found')
      err.status = 404
      throw err
    }

    if (attempt.status === 'SUBMITTED') {
      return attempt
    }

    if (finalAnswers) {
      attempt.answers = { ...attempt.answers, ...finalAnswers }
    }

    // Calculate score
    let correct = 0
    quiz.questions.forEach((q) => {
      const studentChoice = attempt.answers[q.id]
      if (studentChoice !== undefined && studentChoice === q.correctIndex) {
        correct++
      }
    })

    const rawScore = (correct / (quiz.questions.length || 1)) * 10
    const score = Number(rawScore.toFixed(2))

    attempt.status = 'SUBMITTED'
    attempt.submittedAt = new Date().toISOString()
    attempt.score = score
    attempt.correctCount = correct
    attempt.totalQuestions = quiz.questions.length

    return attempt
  },

  async getQuizResults(quizId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    if (!quiz) {
      const err = new Error('Quiz not found')
      err.status = 404
      throw err
    }

    const attempt = db.quizAttempts.find(
      (a) => a.quizId === quizId && a.username === currentUser?.username
    )

    if (!attempt || attempt.status !== 'SUBMITTED') {
      const err = new Error('No submitted attempt found.')
      err.status = 404
      throw err
    }

    // QZ-10 rule: detailed questions and answers are revealed after Deadline + 5 seconds
    const unlockTime = new Date(new Date(quiz.deadline).getTime() + 5000)
    const isDetailedAnswersUnlocked = new Date() >= unlockTime

    return {
      quiz,
      attempt,
      score: attempt.score,
      correctCount: attempt.correctCount,
      totalQuestions: attempt.totalQuestions,
      isDetailedAnswersUnlocked,
      unlockTime: unlockTime.toISOString(),
    }
  },

  async getTeacherAttempts(quizId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const quiz = db.quizzes.find((q) => q.id === quizId)
    if (!quiz) {
      const err = new Error('Quiz not found')
      err.status = 404
      throw err
    }

    const attempts = db.quizAttempts.filter((a) => a.quizId === quizId)
    return attempts.map((att) => {
      const user = db.users.find((u) => u.username === att.username)
      return {
        ...att,
        displayName: user?.displayName || att.username,
      }
    })
  },
}

