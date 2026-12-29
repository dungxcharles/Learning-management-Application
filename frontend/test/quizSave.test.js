import test from 'node:test'
import assert from 'node:assert/strict'
import { createBlankQuestion, saveQuizWithQuestions } from '../src/components/class/quizSave.js'

function fakeService(calls, questionsError) {
  return {
    async createQuiz(classId) { calls.push(`create ${classId}`); return { id: 5 } },
    async updateQuiz(id) { calls.push(`update ${id}`); return { id } },
    async saveQuestions(id) { calls.push(`questions ${id}`); if (questionsError) throw questionsError },
  }
}

test('SUP-16: a new question has no correct answer selected', () => {
  assert.deepEqual(createBlankQuestion('q-1'), { id: 'q-1', text: '', options: ['', '', '', ''], correctIndex: null })
})

test('SUP-16: a questions failure still returns the saved quiz, so a retry updates it', async () => {
  const calls = []
  const error = new Error('down')
  const questions = [createBlankQuestion('q-1')]
  const first = await saveQuizWithQuestions({
    editingQuiz: null, classId: 1, payload: {}, questions, service: fakeService(calls, error),
  })
  assert.deepEqual(first, { quiz: { id: 5 }, questionsError: error })
  const second = await saveQuizWithQuestions({
    editingQuiz: first.quiz, classId: 1, payload: {}, questions, service: fakeService(calls),
  })
  assert.equal(second.questionsError, null)
  assert.deepEqual(calls, ['create 1', 'questions 5', 'update 5', 'questions 5'])
})

test('SUP-16: a details failure is thrown, and locked or empty questions are not sent', async () => {
  const failing = { ...fakeService([]), createQuiz: async () => { throw new Error('details') } }
  await assert.rejects(saveQuizWithQuestions({ editingQuiz: null, classId: 1, payload: {}, questions: [], service: failing }), /details/)
  const calls = []
  await saveQuizWithQuestions({ editingQuiz: null, classId: 1, payload: {}, questions: [], service: fakeService(calls) })
  await saveQuizWithQuestions({ editingQuiz: { id: 9, isLocked: true }, classId: 1, payload: {}, questions: [{}], service: fakeService(calls) })
  assert.deepEqual(calls, ['create 1', 'update 9'])
})
