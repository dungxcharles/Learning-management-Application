import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildGlobalFilterParams,
  collectReadyToGradeProgress,
  countResourcesByStatus,
  filterResourcesByStatus,
  getStatusFilterOptions,
  isAssignmentReadyToGrade,
  isPastDueByServerTime,
  normalizeStatusFilter,
  resourceProgressKey,
} from '../src/services/globalStatusFilter.js'

const SERVER_NOW = '2026-12-28T10:00:00.000000Z'

test('PB-06.01 (G07): Student status filter classifies Quizzes and Assignments strictly using serverTime (independent of client Date.now)', () => {
  const originalDateNow = Date.now
  // Skew client clock to far future (year 2099) — must NOT affect classification!
  Date.now = () => Date.parse('2099-01-01T00:00:00Z')
  try {
    // AUD-05 / Spec §5.2: serverTime === deadline is still on-time (Upcoming); deadline + 1µs is Past due
    assert.equal(isPastDueByServerTime('2026-12-28T10:00:00.000001Z', SERVER_NOW), false)
    assert.equal(isPastDueByServerTime('2026-12-28T10:00:00.000000Z', SERVER_NOW), false)
    assert.equal(isPastDueByServerTime('2026-12-28T09:59:59.999999Z', SERVER_NOW), true)

    const studentAssignments = [
      { id: 1, classId: 10, status: 'PUBLISHED', deadline: '2026-12-28T10:00:00.000000Z', serverTime: SERVER_NOW, studentStatus: 'NOT_SUBMITTED', ownSubmission: null },
      { id: 2, classId: 10, status: 'PUBLISHED', deadline: '2026-12-28T09:59:59.999999Z', serverTime: SERVER_NOW, studentStatus: 'MISSING', ownSubmission: null },
      { id: 3, classId: 10, status: 'PUBLISHED', deadline: '2026-12-29T10:00:00.000000Z', serverTime: SERVER_NOW, studentStatus: 'SUBMITTED', ownSubmission: { id: 91, score: null } },
      { id: 4, classId: 10, status: 'PUBLISHED', deadline: '2026-12-27T10:00:00.000000Z', serverTime: SERVER_NOW, studentStatus: 'GRADED', ownSubmission: { id: 92, score: 0 } },
      { id: 5, classId: 10, status: 'PUBLISHED', deadline: '2026-12-20T10:00:00.000000Z', serverTime: SERVER_NOW, studentStatus: null, ownSubmission: null },
    ]

    const opts = { kind: 'assignments', role: 'STUDENT' }
    assert.deepEqual(filterResourcesByStatus(studentAssignments, 'all', opts).map((x) => x.id), [1, 2, 3, 4, 5])
    assert.deepEqual(filterResourcesByStatus(studentAssignments, 'upcoming', opts).map((x) => x.id), [1])
    assert.deepEqual(filterResourcesByStatus(studentAssignments, 'past_due', opts).map((x) => x.id), [2])
    assert.deepEqual(filterResourcesByStatus(studentAssignments, 'submitted_returned', opts).map((x) => x.id), [3, 4])
    assert.deepEqual(countResourcesByStatus(studentAssignments, opts), {
      all: 5,
      upcoming: 1,
      past_due: 1,
      submitted_returned: 2,
    })

    // Skew client clock to far past (year 2000) — must STILL classify past-due quiz properly!
    Date.now = () => Date.parse('2000-01-01T00:00:00Z')
    const studentQuizzes = [
      { id: 11, classId: 10, status: 'PUBLISHED', deadline: '2026-12-29T10:00:00Z', serverTime: SERVER_NOW, studentStatus: 'NOT_STARTED' },
      { id: 12, classId: 10, status: 'PUBLISHED', deadline: '2026-12-29T12:00:00Z', serverTime: SERVER_NOW, studentStatus: 'IN_PROGRESS' },
      { id: 13, classId: 10, status: 'PUBLISHED', deadline: '2026-12-27T10:00:00Z', serverTime: SERVER_NOW, studentStatus: 'EXPIRED' },
      { id: 14, classId: 10, status: 'PUBLISHED', deadline: '2026-12-27T10:00:00Z', serverTime: SERVER_NOW, studentStatus: 'SUBMITTED', score: 0 },
    ]
    const quizOpts = { kind: 'quizzes', role: 'STUDENT' }
    assert.deepEqual(filterResourcesByStatus(studentQuizzes, 'upcoming', quizOpts).map((x) => x.id), [11, 12])
    assert.deepEqual(filterResourcesByStatus(studentQuizzes, 'past_due', quizOpts).map((x) => x.id), [13])
    assert.deepEqual(filterResourcesByStatus(studentQuizzes, 'submitted_returned', quizOpts).map((x) => x.id), [14])
  } finally {
    Date.now = originalDateNow
  }
})

test('PB-06.01 (G07): Teacher status filter separates Upcoming, Ready to grade (assignments only), Draft, and Past due', () => {
  assert.deepEqual(getStatusFilterOptions('assignments', 'TEACHER').map((x) => x.id), ['all', 'upcoming', 'ready_to_grade', 'draft', 'past_due'])
  assert.deepEqual(getStatusFilterOptions('quizzes', 'TEACHER').map((x) => x.id), ['all', 'upcoming', 'draft', 'past_due'])
  assert.equal(normalizeStatusFilter('ready_to_grade', 'quizzes', 'TEACHER'), 'all')
  assert.equal(normalizeStatusFilter('ready_to_grade', 'assignments', 'TEACHER'), 'ready_to_grade')
  assert.equal(normalizeStatusFilter('invalid', 'assignments', 'STUDENT'), 'all')

  const assignments = [
    { id: 1, classId: 1, status: 'DRAFT', deadline: null, serverTime: SERVER_NOW },
    { id: 2, classId: 1, status: 'PUBLISHED', deadline: '2026-12-29T10:00:00Z', serverTime: SERVER_NOW },
    { id: 3, classId: 1, status: 'PUBLISHED', deadline: '2026-12-27T10:00:00Z', serverTime: SERVER_NOW }, // past due, 2 submitted, 1 graded -> READY
    { id: 4, classId: 2, status: 'PUBLISHED', deadline: '2026-12-27T08:00:00Z', serverTime: SERVER_NOW }, // past due, 2 submitted, 2 graded -> NOT ready
    { id: 5, classId: 2, status: 'PUBLISHED', deadline: '2026-12-27T07:00:00Z', serverTime: SERVER_NOW }, // past due, 0 submitted -> NOT ready
  ]
  const progressByKey = new Map([
    [resourceProgressKey(assignments[2]), { stats: { eligible: 4, submitted: 2, graded: 1 } }],
    [resourceProgressKey(assignments[3]), { stats: { eligible: 4, submitted: 2, graded: 2 } }],
    [resourceProgressKey(assignments[4]), { stats: { eligible: 4, submitted: 0, graded: 0 } }],
  ])

  const opts = { kind: 'assignments', role: 'TEACHER', progressByKey }
  assert.deepEqual(filterResourcesByStatus(assignments, 'draft', opts).map((x) => x.id), [1])
  assert.deepEqual(filterResourcesByStatus(assignments, 'upcoming', opts).map((x) => x.id), [2])
  assert.deepEqual(filterResourcesByStatus(assignments, 'past_due', opts).map((x) => x.id), [3, 4, 5])
  assert.deepEqual(filterResourcesByStatus(assignments, 'ready_to_grade', opts).map((x) => x.id), [3])
  assert.equal(isAssignmentReadyToGrade(assignments[1], { submitted: 1, graded: 0 }, SERVER_NOW), false)

  // Combined class filter + status filter
  const class1Only = assignments.filter((x) => x.classId === 1)
  assert.deepEqual(filterResourcesByStatus(class1Only, 'past_due', opts).map((x) => x.id), [3])
  assert.deepEqual(filterResourcesByStatus(class1Only, 'ready_to_grade', opts).map((x) => x.id), [3])

  // AUD-05 Teacher boundary: deadline === serverTime is Upcoming, deadline === serverTime - 1µs is Past due
  const teacherBoundary = [
    { id: 10, classId: 1, status: 'PUBLISHED', deadline: SERVER_NOW, serverTime: SERVER_NOW },
    { id: 11, classId: 1, status: 'PUBLISHED', deadline: '2026-12-28T09:59:59.999999Z', serverTime: SERVER_NOW },
  ]
  assert.deepEqual(filterResourcesByStatus(teacherBoundary, 'upcoming', opts).map((x) => x.id), [10])
  assert.deepEqual(filterResourcesByStatus(teacherBoundary, 'past_due', opts).map((x) => x.id), [11])
})

test('PB-06.01 (G07): buildGlobalFilterParams preserves both classId and status for F5 reload', () => {
  assert.deepEqual(buildGlobalFilterParams({ classId: '', status: 'all' }), {})
  assert.deepEqual(buildGlobalFilterParams({ classId: '7', status: 'all' }), { classId: '7' })
  assert.deepEqual(buildGlobalFilterParams({ classId: '', status: 'ready_to_grade' }), { status: 'ready_to_grade' })
  assert.deepEqual(buildGlobalFilterParams({ classId: '7', status: 'past_due' }), { classId: '7', status: 'past_due' })
})

test('PB-06.01 (G07): collectReadyToGradeProgress queries only past-due published assignments with concurrency <= 4, partial retry, and abort support', async () => {
  const assignments = [
    { id: 100, classId: 1, title: 'Draft', status: 'DRAFT', deadline: null, serverTime: SERVER_NOW },
    { id: 101, classId: 1, title: 'Upcoming', status: 'PUBLISHED', deadline: '2027-01-01T00:00:00Z', serverTime: SERVER_NOW },
    ...Array.from({ length: 6 }, (_, i) => ({
      id: i + 1,
      classId: 1,
      className: 'Class A',
      title: `Past Due ${i + 1}`,
      status: 'PUBLISHED',
      deadline: '2026-12-20T00:00:00Z',
      serverTime: SERVER_NOW,
    })),
  ]

  let active = 0
  let peak = 0
  const calledIds = []
  const firstRun = await collectReadyToGradeProgress(assignments, async (classId, id) => {
    calledIds.push(id)
    active++
    peak = Math.max(peak, active)
    await new Promise((r) => setTimeout(r, 2))
    active--
    if (id === 3) throw new Error('temporary 500')
    return { stats: { eligible: 5, submitted: id === 2 ? 2 : 1, graded: 1 }, serverTime: SERVER_NOW }
  })

  assert.equal(calledIds.length, 6) // skipped Draft (100) and Upcoming (101)
  assert.ok(peak <= 4, `peak concurrency ${peak} exceeded 4`)
  assert.equal(firstRun.failures.length, 1)
  assert.equal(firstRun.failures[0].assignmentId, 3)

  // Retry only refetches failed assignment id=3
  const retryCalled = []
  const secondRun = await collectReadyToGradeProgress(
    assignments,
    async (classId, id) => {
      retryCalled.push(id)
      return { stats: { eligible: 5, submitted: 3, graded: 0 }, serverTime: SERVER_NOW }
    },
    { previousMap: firstRun.map },
  )
  assert.deepEqual(retryCalled, [3])
  assert.equal(secondRun.failures.length, 0)
  assert.equal(secondRun.map.get('1:3').stats.submitted, 3)

  // Aborted controller makes 0 calls
  const controller = new AbortController()
  controller.abort()
  let abortedCalls = 0
  await collectReadyToGradeProgress(assignments, async () => { abortedCalls++ }, { signal: controller.signal })
  assert.equal(abortedCalls, 0)
})
