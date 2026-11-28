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

const GMT7_OFFSET_MS = 7 * 60 * 60 * 1000

/**
 * Spec §5.1: Compact score display (8.00 → "8", 7.50 → "7.5", 6.67 → "6.67", 0.00 → "0", null → "—").
 */
export function formatCompactScore(score) {
  if (score === null || score === undefined || score === '') return '—'
  const num = Number(score)
  if (!Number.isFinite(num)) return '—'
  const rounded = Number(num.toFixed(2))
  return Object.is(rounded, -0) ? '0' : String(rounded)
}

/**
 * Spec §5.2: Format UTC ISO-8601 timestamp in Vietnam timezone (GMT+7) as DD/MM/YYYY HH:mm.
 */
export function formatDateTimeGmt7(iso) {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return '—'
  const gmt7 = new Date(date.getTime() + GMT7_OFFSET_MS)
  const pad = (n) => String(n).padStart(2, '0')
  const day = pad(gmt7.getUTCDate())
  const month = pad(gmt7.getUTCMonth() + 1)
  const year = gmt7.getUTCFullYear()
  const hours = pad(gmt7.getUTCHours())
  const minutes = pad(gmt7.getUTCMinutes())
  return `${day}/${month}/${year} ${hours}:${minutes}`
}

/**
 * Minimal latest-request guard to ignore stale async responses when switching items or closing views.
 */
export function createRequestGuard() {
  let latestId = 0
  return {
    next() {
      latestId += 1
      return latestId
    },
    isCurrent(id) {
      return id === latestId
    },
    invalidate() {
      latestId += 1
    },
  }
}

/**
 * NFR-08 / §11 case 12-13 / §5.1: IN_PROGRESS attempts must display '—' (never 0),
 * while SUBMITTED attempts display compact score (e.g. 0.00 → '0', 7.50 → '7.5', 6.67 → '6.67').
 */
export function formatAttemptScoreCell(attempt) {
  if (!attempt || attempt.status !== 'SUBMITTED') {
    return '—'
  }
  return formatCompactScore(attempt.score)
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
