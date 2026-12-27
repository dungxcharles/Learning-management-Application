import test from 'node:test'
import assert from 'node:assert/strict'
import { buildQuizProgress, createProgressReader } from '../src/services/quizProgress.js'

const item = { id: 7, classId: 3, title: 'Real quiz', type: 'quiz', deadline: '2026-12-06T08:00:00Z' }
const response = {
  item,
  serverTime: '2026-12-06T07:00:00Z',
  stats: { eligible: 4, completed: 1, incomplete: 3, submitted: null, graded: null, average: 0, max: 0, min: 0 },
  students: [
    { username: 'a', status: 'NOT_STARTED', score: null },
    { username: 'b', status: 'IN_PROGRESS', score: null },
    { username: 'c', status: 'SUBMITTED', score: 0 },
    { username: 'd', status: 'EXPIRED', score: null },
  ],
}

const assignmentItem = { id: 8, classId: 3, title: 'Essay', type: 'assignment', deadline: '2026-12-06T08:00:00Z' }
const assignmentResponse = {
  item: assignmentItem,
  serverTime: '2026-12-06T09:00:00Z',
  stats: { eligible: 2, completed: 1, incomplete: 1, submitted: 1, graded: 1, average: 0, max: 0, min: 0 },
  students: [
    {
      studentId: 11, username: 'a', displayName: 'Student A', joinedAt: '2026-12-01T00:00:00Z',
      status: 'GRADED', submissionId: 77, submittedAt: '2026-12-06T07:00:00Z',
      onTimeProcessing: false, score: 0, feedback: 'Current feedback', gradedAt: '2026-12-06T08:30:00Z',
    },
    {
      studentId: 12, username: 'b', displayName: 'Student B', joinedAt: '2026-12-01T01:00:00Z',
      status: 'PROCESSING', submissionId: null, submittedAt: null,
      onTimeProcessing: true, score: null, feedback: null, gradedAt: null,
    },
  ],
}

test('LP-01/03/04 displays server states, reads server stats directly, and keeps 0.00 distinct from null', () => {
  const result = buildQuizProgress(response)
  assert.deepEqual(result.students.map((row) => row.status), ['Not Started', 'In Progress', 'Submitted', 'Expired'])
  assert.deepEqual(result.students.map((row) => row.score), ['—', '—', '0.00', '—'])
  assert.deepEqual([result.toComplete, result.completed, result.notCompleted], [4, 1, 3])
  assert.equal(result.serverTime, response.serverTime)
  assert.deepEqual([result.average, result.highest, result.lowest], ['0.00', '0.00', '0.00'])

  // TC-LP-04-02: [0, 6.67] -> server HALF_UP 3.34 / 6.67 / 0.00
  const halfUp = buildQuizProgress({
    ...response,
    stats: { eligible: 4, completed: 2, incomplete: 2, submitted: null, graded: null, average: 3.34, max: 6.67, min: 0 },
  })
  assert.deepEqual([halfUp.toComplete, halfUp.completed, halfUp.notCompleted], [4, 2, 2])
  assert.deepEqual([halfUp.average, halfUp.highest, halfUp.lowest], ['3.34', '6.67', '0.00'])

  // Unscored quiz -> null stats render as "—"
  const unscored = buildQuizProgress({
    ...response,
    stats: { eligible: 2, completed: 0, incomplete: 2, submitted: null, graded: null, average: null, max: null, min: null },
    students: response.students.slice(0, 2),
  })
  assert.deepEqual([unscored.average, unscored.highest, unscored.lowest], ['—', '—', '—'])

  const empty = buildQuizProgress({
    ...response,
    stats: { eligible: 0, completed: 0, incomplete: 0, submitted: null, graded: null, average: null, max: null, min: null },
    students: [],
  })
  assert.deepEqual(empty.students, [])
  assert.deepEqual([empty.toComplete, empty.completed, empty.notCompleted], [0, 0, 0])
  assert.deepEqual([empty.average, empty.highest, empty.lowest], ['—', '—', '—'])

  assert.throws(() => buildQuizProgress({ item, serverTime: response.serverTime, students: [] }), /missing server stats/)
})

test('LP-01 switches real Quiz selections, scopes class/id and excludes drafts from the selector', async () => {
  const calls = []
  const reader = createProgressReader({
    listQuizzes: async (classId) => { calls.push(classId); return [{ ...item, status: 'PUBLISHED' }, { id: 9, status: 'DRAFT' }] },
    listAssignments: async () => [{ id: 8, title: 'Essay', status: 'PUBLISHED' }, { id: 10, title: 'Draft', status: 'DRAFT' }],
    readQuizProgress: async (classId, id) => ({
      ...response,
      item: { ...item, classId, id },
      stats: id === '7' ? response.stats : { eligible: 0, completed: 0, incomplete: 0, submitted: null, graded: null, average: null, max: null, min: null },
      students: id === '7' ? response.students : [],
    }),
    readAssignmentProgress: async (classId, id) => ({ ...assignmentResponse, item: { ...assignmentItem, classId, id } }),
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

test('LP-02/03/04 routes Assignment progress through the unified endpoint, reads server stats, and propagates auth errors', async () => {
  const denied = Object.assign(new Error('Forbidden'), { status: 403 })
  const assignmentCalls = []
  const reader = createProgressReader({
    listQuizzes: async () => { throw denied },
    listAssignments: async () => [],
    readQuizProgress: async () => { throw denied },
    readAssignmentProgress: async (classId, id) => {
      assignmentCalls.push([classId, id])
      return assignmentResponse
    },
  })
  await assert.rejects(reader.getProgressItems(3), { status: 403 })
  await assert.rejects(reader.getItemProgress(3, 7), { status: 403 })

  const assignment = await reader.getItemProgress('3', '8', 'assignment')
  assert.deepEqual(assignmentCalls, [['3', '8']])
  assert.equal(assignment.serverTime, assignmentResponse.serverTime)
  assert.deepEqual([assignment.toComplete, assignment.completed, assignment.notCompleted, assignment.submittedCount, assignment.gradedCount], [2, 1, 1, 1, 1])
  assert.deepEqual([assignment.average, assignment.highest, assignment.lowest], ['0.00', '0.00', '0.00'])
  assert.equal(assignment.students[0].status, 'Graded')
  assert.equal(assignment.students[0].score, '0.00')
  assert.equal(assignment.students[0].numericScore, 0)
  assert.equal(assignment.students[0].feedback, 'Current feedback')
  assert.equal(assignment.students[1].status, 'Processing')
  assert.equal(assignment.students[1].onTimeProcessing, true)
  assert.equal(assignment.students[1].score, '—')

  // Reject mismatched classId, itemId, or item type with 404.
  await assert.rejects(reader.getItemProgress(99, 8, 'assignment'), { status: 404 })
  await assert.rejects(reader.getItemProgress(3, 99, 'assignment'), { status: 404 })
  const wrongType = createProgressReader({
    readAssignmentProgress: async () => ({ ...assignmentResponse, item: { ...assignmentItem, type: 'quiz' } }),
  })
  await assert.rejects(wrongType.getItemProgress(3, 8, 'assignment'), { status: 404 })

  const deniedAssignment = createProgressReader({
    readAssignmentProgress: async () => { throw denied },
  })
  await assert.rejects(deniedAssignment.getItemProgress(3, 8, 'assignment'), { status: 403 })
})
