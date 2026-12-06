import test from 'node:test'
import assert from 'node:assert/strict'
import { buildQuizProgress, createProgressReader } from '../src/services/quizProgress.js'

const item = { id: 7, classId: 3, title: 'Real quiz', type: 'quiz', deadline: '2026-12-06T08:00:00Z' }
const response = { item, serverTime: '2026-12-06T07:00:00Z', students: [
  { username: 'a', status: 'NOT_STARTED', score: null },
  { username: 'b', status: 'IN_PROGRESS', score: null },
  { username: 'c', status: 'SUBMITTED', score: 0 },
  { username: 'd', status: 'EXPIRED', score: null },
] }

test('LP-01 displays server states and keeps submitted zero distinct from an absent score', () => {
  const result = buildQuizProgress(response)
  assert.deepEqual(result.students.map((row) => row.status), ['Not Started', 'In Progress', 'Submitted', 'Expired'])
  assert.deepEqual(result.students.map((row) => row.score), ['—', '—', '0.00', '—'])
  assert.deepEqual([result.toComplete, result.completed, result.notCompleted], [4, 1, 3])
  assert.equal(result.serverTime, response.serverTime)
  assert.equal(result.average, '0.00')
  const unscored = buildQuizProgress({ ...response, students: response.students.slice(0, 2) })
  assert.deepEqual([unscored.average, unscored.highest, unscored.lowest], ['—', '—', '—'])
  assert.deepEqual(buildQuizProgress({ ...response, students: [] }).students, [])
})

test('LP-01 switches real Quiz selections, scopes class/id and excludes drafts from the selector', async () => {
  const calls = []
  const reader = createProgressReader({
    listQuizzes: async (classId) => { calls.push(classId); return [{ ...item, status: 'PUBLISHED' }, { id: 9, status: 'DRAFT' }] },
    listAssignments: async () => [{ id: 8, title: 'Essay', status: 'PUBLISHED' }],
    readQuizProgress: async (classId, id) => ({ ...response, item: { ...item, classId, id }, students: id === '7' ? response.students : [] }),
  })
  const items = await reader.getProgressItems(3)
  assert.deepEqual(calls, [3])
  assert.deepEqual(items.all.map((row) => row.id), [7, 8])
  assert.equal((await reader.getItemProgress('3', '7')).students.length, 4)
  assert.equal((await reader.getItemProgress(3, 8)).students.length, 0)
  const wrongClass = createProgressReader({ readQuizProgress: async () => response })
  await assert.rejects(wrongClass.getItemProgress(99, 7), { status: 404 })
  await assert.rejects(wrongClass.getItemProgress(3, 99), { status: 404 })
})

test('LP-01 propagates authorization failures and preserves the current Assignment API path', async () => {
  const denied = Object.assign(new Error('Forbidden'), { status: 403 })
  const reader = createProgressReader({
    listQuizzes: async () => { throw denied }, listAssignments: async () => [],
    readQuizProgress: async () => { throw denied },
    readAssignment: async () => ({ id: 8, classId: 3, status: 'PUBLISHED', title: 'Essay' }),
    listTeacherSubmissions: async () => [{ username: 'a', status: 'GRADED', score: 0, feedback: 'Current feedback' }],
  })
  await assert.rejects(reader.getProgressItems(3), { status: 403 })
  await assert.rejects(reader.getItemProgress(3, 7), { status: 403 })
  const assignment = await reader.getItemProgress('3', '8', 'assignment')
  assert.equal(assignment.students[0].score, '0.00')
  assert.equal(assignment.students[0].feedback, 'Current feedback')
  await assert.rejects(reader.getItemProgress(99, 8, 'assignment'), { status: 404 })
})
