/** A new question starts without a correct answer, so the teacher has to choose one (SUP-16). */
export function createBlankQuestion(id) {
  return { id, text: '', options: ['', '', '', ''], correctIndex: null }
}

/**
 * Quiz details and questions are saved by two API calls. Returns the saved quiz together with the error of the
 * second call, so the editor can say what was saved and keep the typed questions (SUP-16).
 */
export async function saveQuizWithQuestions({ editingQuiz, classId, payload, questions, service }) {
  const quiz = editingQuiz
    ? await service.updateQuiz(editingQuiz.id, payload)
    : await service.createQuiz(classId, payload)
  const skipQuestions = editingQuiz ? editingQuiz.isLocked : questions.length === 0
  if (skipQuestions) return { quiz, questionsError: null }
  try {
    await service.saveQuestions(quiz.id, questions)
    return { quiz, questionsError: null }
  } catch (questionsError) {
    return { quiz, questionsError }
  }
}
