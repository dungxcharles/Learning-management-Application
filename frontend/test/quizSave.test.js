import test from 'node:test'
import assert from 'node:assert/strict'
import { createBlankQuestion, haveQuestionsChanged, saveQuizWithQuestions } from '../src/components/class/quizSave.js'

function fakeService(calls, questionsError, updatedOverrides = {}) {
  return {
    async createQuiz(classId) { calls.push(`create ${classId}`); return { id: 5 } },
    async updateQuiz(id) { calls.push(`update ${id}`); return { id, ...updatedOverrides } },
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
  assert.deepEqual(first, { quiz: { id: 5 }, questionsError: error, lockedDuringSave: false })
  const second = await saveQuizWithQuestions({
    editingQuiz: first.quiz, classId: 1, payload: {}, questions, service: fakeService(calls),
  })
  assert.equal(second.questionsError, null)
  assert.equal(second.lockedDuringSave, false)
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

test('QA-08: skips saveQuestions without error when quiz becomes locked mid-edit and only metadata changed', async () => {
  const calls = []
  const initial = [{ id: 1, text: '2 + 2?', options: ['3', '4', '5', '6'], correctIndex: 1 }]
  const current = [{ id: 1, text: ' 2 + 2? ', options: ['3', '4', '5', '6'], correctIndex: 1 }]
  assert.equal(haveQuestionsChanged(initial, current), false)

  const res = await saveQuizWithQuestions({
    editingQuiz: { id: 12, isLocked: false },
    classId: 1,
    payload: { title: 'Renamed Quiz' },
    questions: current,
    initialQuestions: initial,
    service: fakeService(calls, null, { isLocked: true }),
  })
  assert.deepEqual(calls, ['update 12'])
  assert.equal(res.quiz.isLocked, true)
  assert.equal(res.questionsError, null)
  assert.equal(res.lockedDuringSave, false)
})

test('QA-08: reports lockedDuringSave without superfluous saveQuestions when quiz locks mid-edit and questions changed', async () => {
  const calls = []
  const initial = [{ id: 1, text: '2 + 2?', options: ['3', '4', '5', '6'], correctIndex: 1 }]
  const edited = [{ id: 1, text: '3 + 3?', options: ['5', '6', '7', '8'], correctIndex: 1 }]
  assert.equal(haveQuestionsChanged(initial, edited), true)

  const res = await saveQuizWithQuestions({
    editingQuiz: { id: 12, isLocked: false },
    classId: 1,
    payload: { title: 'Renamed Quiz' },
    questions: edited,
    initialQuestions: initial,
    service: fakeService(calls, null, { isLocked: true }),
  })
  assert.deepEqual(calls, ['update 12'])
  assert.equal(res.quiz.isLocked, true)
  assert.equal(res.lockedDuringSave, true)
  assert.equal(res.questionsError?.status, 409)
  assert.equal(res.questionsError?.code, 'QUIZ_LOCKED')
})
