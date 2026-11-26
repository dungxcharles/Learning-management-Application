import test from 'node:test'
import assert from 'node:assert/strict'
import {
  adaptAttemptResult,
  adaptTeacherAttemptRow,
  formatAttemptScoreCell,
  getOptionReviewNote,
} from '../src/components/class/quizResultAdapter.js'

test('QZ-10.05: adaptAttemptResult trusts server detailsUnlocked strictly and never unlocks from past client deadline', () => {
  const lockedEvenPastDeadline = adaptAttemptResult({
    attemptId: 12,
    quizId: 5,
    quizTitle: 'Midterm',
    studentId: 3,
    status: 'SUBMITTED',
    startTime: '2020-01-01T10:00:00Z',
    submitTime: '2020-01-01T10:05:00Z',
    deadline: '2020-01-01T10:10:00Z',
    unlockTime: '2020-01-01T10:10:05Z',
    serverTime: '2020-01-01T10:10:05Z',
    score: 6.67,
    correctCount: 2,
    totalQuestions: 3,
    detailsUnlocked: false,
  })

  assert.equal(lockedEvenPastDeadline.isDetailedAnswersUnlocked, false)
  assert.equal(lockedEvenPastDeadline.questions, null)
  assert.equal(lockedEvenPastDeadline.score, 6.67)
  assert.equal(lockedEvenPastDeadline.correctCount, 2)
  assert.equal(lockedEvenPastDeadline.totalQuestions, 3)

  // Defensive: detailsUnlocked: true without questions array stays safely locked
  const missingQuestions = adaptAttemptResult({
    attemptId: 12,
    detailsUnlocked: true,
  })
  assert.equal(missingQuestions.isDetailedAnswersUnlocked, false)
  assert.equal(missingQuestions.questions, null)
})

test('QZ-10.05: adaptAttemptResult maps unlocked question breakdown in server presentation order and preserves 0.00 score', () => {
  const unlocked = adaptAttemptResult({
    attemptId: 15,
    quizId: 5,
    quizTitle: 'Shuffled Quiz',
    studentId: 4,
    status: 'SUBMITTED',
    startTime: '2026-11-26T10:00:00Z',
    submitTime: '2026-11-26T10:03:00Z',
    score: 0,
    correctCount: 0,
    totalQuestions: 1,
    detailsUnlocked: true,
    questions: [
      {
        id: 202,
        content: 'Second Q first?',
        selectedOptionId: null,
        correctOptionId: 901,
        correct: false,
        options: [
          { id: 902, content: 'Wrong', isCorrect: false },
          { id: 901, content: 'Right', isCorrect: true },
        ],
      },
    ],
  })

  assert.equal(unlocked.isDetailedAnswersUnlocked, true)
  assert.equal(unlocked.score, 0)
  assert.equal(unlocked.questions.length, 1)
  assert.equal(unlocked.questions[0].id, 202)
  assert.equal(unlocked.questions[0].selectedOptionId, null)
  assert.equal(unlocked.questions[0].correctOptionId, 901)
  assert.equal(unlocked.questions[0].correct, false)
  assert.deepEqual(
    unlocked.questions[0].options.map((o) => o.id),
    [902, 901]
  )
})

test('QZ-10.05: formatAttemptScoreCell displays em-dash for IN_PROGRESS and 0.00 for real zero score (NFR-08)', () => {
  const inProgressRow = adaptTeacherAttemptRow({
    id: 1,
    quizId: 5,
    studentId: 2,
    username: 's1',
    displayName: 'Student 1',
    status: 'IN_PROGRESS',
    startTime: '2026-11-26T10:00:00Z',
    effectiveEndTime: '2026-11-26T10:30:00Z',
    submitTime: null,
    score: null,
  })
  assert.equal(formatAttemptScoreCell(inProgressRow), '—')
  assert.equal(formatAttemptScoreCell({ status: 'IN_PROGRESS', score: 0 }), '—')
  assert.equal(formatAttemptScoreCell({ status: 'SUBMITTED', score: 0 }), '0.00')
  assert.equal(formatAttemptScoreCell({ status: 'SUBMITTED', score: 6.67 }), '6.67')
})

test('QZ-10.05 regression: getOptionReviewNote uses Student answer for Teacher view and Your answer for Student view', () => {
  assert.equal(
    getOptionReviewNote({ isUserAnswer: true, isCorrectAnswer: true, isCorrect: true, isTeacher: false }),
    ' (Your answer - Correct)'
  )
  assert.equal(
    getOptionReviewNote({ isUserAnswer: true, isCorrectAnswer: false, isCorrect: false, isTeacher: false }),
    ' (Your answer - Incorrect)'
  )
  assert.equal(
    getOptionReviewNote({ isUserAnswer: true, isCorrectAnswer: true, isCorrect: true, isTeacher: true }),
    ' (Student answer - Correct)'
  )
  assert.equal(
    getOptionReviewNote({ isUserAnswer: true, isCorrectAnswer: false, isCorrect: false, isTeacher: true }),
    ' (Student answer - Incorrect)'
  )
  assert.equal(
    getOptionReviewNote({ isUserAnswer: false, isCorrectAnswer: true, isCorrect: false, isTeacher: true }),
    ' (Correct answer)'
  )
  assert.equal(
    getOptionReviewNote({ isUserAnswer: false, isCorrectAnswer: false, isCorrect: false, isTeacher: true }),
    ''
  )
})
