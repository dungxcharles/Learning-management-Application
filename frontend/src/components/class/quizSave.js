/** A new question starts without a correct answer, so the teacher has to choose one (SUP-16). */
export function createBlankQuestion(id) {
  return { id, text: '', options: ['', '', '', ''], correctIndex: null }
}

function normalizeQuestionForDiff(question) {
  const options = Array.isArray(question?.options) ? question.options.slice(0, 4) : []
  return {
    text: String(question?.text || '').trim(),
    options: [0, 1, 2, 3].map((idx) => String(options[idx] || '').trim()),
    correctIndex: Number.isInteger(question?.correctIndex) ? question.correctIndex : null,
  }
}

/** Returns true when the question list differs from the snapshot loaded into the editor (QA-08). */
export function haveQuestionsChanged(initialQuestions, currentQuestions) {
  const initial = Array.isArray(initialQuestions) ? initialQuestions : []
  const current = Array.isArray(currentQuestions) ? currentQuestions : []
  if (initial.length !== current.length) return true
  for (let i = 0; i < initial.length; i++) {
    const a = normalizeQuestionForDiff(initial[i])
    const b = normalizeQuestionForDiff(current[i])
    if (a.text !== b.text || a.correctIndex !== b.correctIndex) return true
    for (let j = 0; j < 4; j++) {
      if (a.options[j] !== b.options[j]) return true
    }
  }
  return false
}

/**
 * Quiz details and questions are saved by two API calls. Returns the saved quiz together with the error of the
 * second call, so the editor can say what was saved and keep the typed questions (SUP-16).
 * Also checks the server's updated `quiz.isLocked` flag (QA-08) so metadata-only edits do not trigger a
 * spurious 409 QUIZ_LOCKED when a student starts an attempt while the teacher is editing.
 */
export async function saveQuizWithQuestions({
  editingQuiz,
  classId,
  payload,
  questions,
  initialQuestions,
  service,
}) {
  const quiz = editingQuiz
    ? await service.updateQuiz(editingQuiz.id, payload)
    : await service.createQuiz(classId, payload)
  const wasLocked = Boolean(editingQuiz?.isLocked)
  const isNowLocked = Boolean(wasLocked || quiz?.isLocked)
  if (!editingQuiz) {
    if (questions.length === 0) return { quiz, questionsError: null, lockedDuringSave: false }
  } else if (wasLocked) {
    return { quiz, questionsError: null, lockedDuringSave: false }
  } else if (isNowLocked) {
    const questionsModified = Array.isArray(initialQuestions)
      ? haveQuestionsChanged(initialQuestions, questions)
      : false
    if (!questionsModified) return { quiz, questionsError: null, lockedDuringSave: false }
    const lockedError = Object.assign(new Error('QUIZ_LOCKED'), { status: 409, code: 'QUIZ_LOCKED' })
    return { quiz, questionsError: lockedError, lockedDuringSave: true }
  }
  try {
    await service.saveQuestions(quiz.id, questions)
    return { quiz, questionsError: null, lockedDuringSave: false }
  } catch (questionsError) {
    return { quiz, questionsError, lockedDuringSave: false }
  }
}
