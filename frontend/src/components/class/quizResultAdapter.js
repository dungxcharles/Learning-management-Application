/**
 * QZ-10.05: Pure adapters for real backend Quiz Result payloads (`GET /api/v1/attempts/{id}`
 * and `GET /api/v1/quizzes/{id}/attempts`, Spec QZ-10, AC-QZ-10, §9.3, NFR-08).
 *
 * Never infers detail unlock from the client clock: `isDetailedAnswersUnlocked` is strictly
 * derived from server `detailsUnlocked === true` AND presence of the `questions` array.
 */
export function adaptAttemptResult(data) {
  const detailsUnlocked = Boolean(data?.detailsUnlocked) && Array.isArray(data?.questions)
  const questions = detailsUnlocked
    ? data.questions.map((q) => ({
        id: q.id,
        text: q.content ?? '',
        selectedOptionId: q.selectedOptionId ?? null,
        correctOptionId: q.correctOptionId ?? null,
        correct: Boolean(q.correct),
        options: (q.options || []).map((o) => ({
          id: o.id,
          text: o.content ?? '',
          isCorrect: Boolean(o.isCorrect),
        })),
      }))
    : null

  return {
    attemptId: data?.attemptId ?? null,
    quizId: data?.quizId ?? null,
    quizTitle: data?.quizTitle ?? '',
    studentId: data?.studentId ?? null,
    status: data?.status ?? null,
    startedAt: data?.startTime ?? null,
    submittedAt: data?.submitTime ?? null,
    deadline: data?.deadline ?? null,
    unlockTime: data?.unlockTime ?? null,
    serverTime: data?.serverTime ?? null,
    score: data?.score != null ? Number(data.score) : null,
    correctCount: data?.correctCount ?? 0,
    totalQuestions: data?.totalQuestions ?? 0,
    isDetailedAnswersUnlocked: detailsUnlocked,
    questions,
  }
}

export function adaptTeacherAttemptRow(att) {
  return {
    id: att.id,
    quizId: att.quizId,
    studentId: att.studentId,
    username: att.username ?? '',
    displayName: att.displayName || att.username || '',
    status: att.status,
    startedAt: att.startTime ?? null,
    effectiveEndTime: att.effectiveEndTime ?? null,
    submittedAt: att.submitTime ?? null,
    score: att.score != null ? Number(att.score) : null,
  }
}

/**
 * NFR-08 / §11 case 12-13: IN_PROGRESS attempts must display '—' (never 0),
 * while SUBMITTED attempts with real score 0 display '0.00'.
 */
export function formatAttemptScoreCell(attempt) {
  if (!attempt || attempt.status !== 'SUBMITTED' || attempt.score === null || attempt.score === undefined) {
    return '—'
  }
  const num = Number(attempt.score)
  if (!Number.isFinite(num)) return '—'
  return num.toFixed(2)
}

/**
 * QZ-10.05: Role-aware option annotation for QuestionBreakdownList (Student vs Teacher).
 */
export function getOptionReviewNote({ isUserAnswer, isCorrectAnswer, isCorrect, isTeacher = false }) {
  const actor = isTeacher ? 'Student answer' : 'Your answer'
  if (isCorrectAnswer) {
    return isUserAnswer ? ` (${actor} - Correct)` : ' (Correct answer)'
  }
  if (isUserAnswer && !isCorrect) {
    return ` (${actor} - Incorrect)`
  }
  return ''
}
