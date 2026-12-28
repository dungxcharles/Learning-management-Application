import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildAssignmentProgress,
  buildProgressSearchParams,
  formatStatScore,
  resolveInitialProgressSelection,
} from '../src/services/assignmentProgress.js'
import { formatDateTimeGmt7 } from '../src/utils/dateTime.js'

const item = { id: 3, classId: 10, title: 'Essay', type: 'assignment', deadline: '2026-12-05T00:00:00Z' }
const serverTime = '2026-12-05T02:00:00Z'
const rows = [
  {
    studentId: 101, username: 'a', displayName: 'Student A', joinedAt: '2026-12-01T00:00:00Z',
    status: 'GRADED', submissionId: 501, submittedAt: '2026-12-04T00:00:00Z',
    onTimeProcessing: false, score: 8, feedback: 'Old feedback', gradedAt: '2026-12-05T01:00:00Z',
  },
  {
    studentId: 102, username: 'b', displayName: 'Student B', joinedAt: '2026-12-01T01:00:00Z',
    status: 'GRADED', submissionId: 502, submittedAt: '2026-12-04T01:00:00Z',
    onTimeProcessing: false, score: 0, feedback: null, gradedAt: '2026-12-05T01:10:00Z',
  },
  {
    studentId: 103, username: 'c', displayName: 'Student C', joinedAt: '2026-12-01T02:00:00Z',
    status: 'SUBMITTED', submissionId: 503, submittedAt: '2026-12-04T02:00:00Z',
    onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
  },
  {
    studentId: 104, username: 'd', displayName: 'Student D', joinedAt: '2026-12-01T03:00:00Z',
    status: 'MISSING', submissionId: null, submittedAt: null,
    onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
  },
]

test('LP-02/03/04 reads Assignment statuses, PROCESSING, and server stats directly without JS recomputation', () => {
  const stats = {
    eligible: 5, completed: 2, incomplete: 3, submitted: 2, graded: 1,
    average: 0, max: 0, min: 0,
  }
  const response = {
    item,
    serverTime,
    stats,
    students: [
      {
        studentId: 1, username: 'ns', displayName: 'Not Sub', joinedAt: '2026-12-01T00:00:00Z',
        status: 'NOT_SUBMITTED', submissionId: null, submittedAt: null,
        onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
      },
      {
        studentId: 2, username: 'proc', displayName: 'In Flight', joinedAt: '2026-12-01T00:01:00Z',
        status: 'PROCESSING', submissionId: null, submittedAt: null,
        onTimeProcessing: true, score: null, feedback: null, gradedAt: null,
      },
      {
        studentId: 3, username: 'sub', displayName: 'Submitted Only', joinedAt: '2026-12-01T00:02:00Z',
        status: 'SUBMITTED', submissionId: 21, submittedAt: '2026-12-04T10:00:00Z',
        onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
      },
      {
        studentId: 4, username: 'zero', displayName: 'Zero Graded', joinedAt: '2026-12-01T00:03:00Z',
        status: 'GRADED', submissionId: 22, submittedAt: '2026-12-04T11:00:00Z',
        onTimeProcessing: false, score: 0, feedback: 'Needs work', gradedAt: '2026-12-05T01:30:00Z',
      },
      {
        studentId: 5, username: 'miss', displayName: 'Missed', joinedAt: '2026-12-01T00:04:00Z',
        status: 'MISSING', submissionId: null, submittedAt: null,
        onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
      },
    ],
  }

  const progress = buildAssignmentProgress(response)
  assert.equal(progress.item, item)
  assert.equal(progress.serverTime, serverTime)
  assert.equal(progress.stats, stats)
  assert.deepEqual(
    progress.students.map((s) => s.status),
    ['Not Submitted', 'Processing', 'Submitted', 'Graded', 'Missing'],
  )
  assert.deepEqual(
    progress.students.map((s) => s.score),
    ['—', '—', '—', '0.00', '—'],
  )
  assert.deepEqual(
    progress.students.map((s) => s.numericScore),
    [null, null, null, 0, null],
  )
  assert.equal(progress.students[1].onTimeProcessing, true)
  assert.equal(progress.students[1].rawStatus, 'PROCESSING')
  assert.equal(progress.students[3].feedback, 'Needs work')
  assert.equal(progress.students[3].gradedAt, '2026-12-05T01:30:00Z')
  assert.deepEqual([progress.toComplete, progress.completed, progress.notCompleted, progress.submittedCount, progress.gradedCount], [5, 2, 3, 2, 1])
  assert.deepEqual([progress.average, progress.highest, progress.lowest], ['0.00', '0.00', '0.00'])
})

test('TC-LP-04-01 formats server stats [0, 8] -> 4.00 / 8.00 / 0.00, regrade, and unscored null -> dash', () => {
  const scored = buildAssignmentProgress({
    item,
    serverTime,
    stats: { eligible: 4, completed: 3, incomplete: 1, submitted: 3, graded: 2, average: 4, max: 8, min: 0 },
    students: rows,
  })
  assert.deepEqual([scored.toComplete, scored.completed, scored.notCompleted, scored.submittedCount, scored.gradedCount], [4, 3, 1, 3, 2])
  assert.deepEqual([scored.average, scored.highest, scored.lowest], ['4.00', '8.00', '0.00'])
  assert.equal(scored.students[1].score, '0.00')
  assert.equal(scored.students[2].score, '—')
  assert.equal(scored.students[3].score, '—')

  // Uses server-computed stats directly (e.g. HALF_UP 3.34), never recalculating with JS float math.
  const serverAuthoritative = buildAssignmentProgress({
    item,
    serverTime,
    stats: { eligible: 10, completed: 7, incomplete: 3, submitted: 7, graded: 2, average: 3.34, max: 6.67, min: 0 },
    students: [],
  })
  assert.deepEqual([serverAuthoritative.toComplete, serverAuthoritative.completed, serverAuthoritative.notCompleted, serverAuthoritative.submittedCount, serverAuthoritative.gradedCount], [10, 7, 3, 7, 2])
  assert.deepEqual([serverAuthoritative.average, serverAuthoritative.highest, serverAuthoritative.lowest], ['3.34', '6.67', '0.00'])

  const unscored = buildAssignmentProgress({
    item,
    serverTime,
    stats: { eligible: 2, completed: 1, incomplete: 1, submitted: 1, graded: 0, average: null, max: null, min: null },
    students: [rows[2], rows[3]],
  })
  assert.deepEqual([unscored.average, unscored.highest, unscored.lowest], ['—', '—', '—'])
  assert.equal(formatStatScore(0), '0.00')
  assert.equal(formatStatScore(null), '—')
  assert.equal(formatStatScore(undefined), '—')

  assert.throws(() => buildAssignmentProgress({ item, serverTime, students: rows }), /missing server stats/)
})

test('TC-LP-03-02 reflects server completion counts before and after in-flight PROCESSING commits', () => {
  const whileProcessing = buildAssignmentProgress({
    item,
    serverTime,
    stats: { eligible: 10, completed: 6, incomplete: 4, submitted: 6, graded: 2, average: 8.5, max: 9.5, min: 7.5 },
    students: [{
      studentId: 201, username: 'inflight', displayName: 'In Flight', joinedAt: '2026-12-01T00:00:00Z',
      status: 'PROCESSING', submissionId: null, submittedAt: null,
      onTimeProcessing: true, score: null, feedback: null, gradedAt: null,
    }],
  })
  assert.deepEqual([whileProcessing.toComplete, whileProcessing.completed, whileProcessing.notCompleted, whileProcessing.submittedCount, whileProcessing.gradedCount], [10, 6, 4, 6, 2])
  assert.deepEqual([whileProcessing.average, whileProcessing.highest, whileProcessing.lowest], ['8.50', '9.50', '7.50'])
  assert.equal(whileProcessing.students[0].status, 'Processing')
  assert.equal(whileProcessing.students[0].onTimeProcessing, true)

  const afterCommit = buildAssignmentProgress({
    item,
    serverTime,
    stats: { eligible: 10, completed: 7, incomplete: 3, submitted: 7, graded: 2, average: 8.5, max: 9.5, min: 7.5 },
    students: [{
      studentId: 201, username: 'inflight', displayName: 'In Flight', joinedAt: '2026-12-01T00:00:00Z',
      status: 'SUBMITTED', submissionId: 601, submittedAt: '2026-12-04T23:59:00Z',
      onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
    }],
  })
  assert.deepEqual([afterCommit.toComplete, afterCommit.completed, afterCommit.notCompleted, afterCommit.submittedCount, afterCommit.gradedCount], [10, 7, 3, 7, 2])
  assert.deepEqual([afterCommit.average, afterCommit.highest, afterCommit.lowest], ['8.50', '9.50', '7.50'])
  assert.equal(afterCommit.students[0].status, 'Submitted')
})

test('progress timestamps stay in GMT+7 across device timezones and year boundaries', () => {
  const originalTimezone = process.env.TZ
  try {
    for (const timezone of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
      process.env.TZ = timezone
      assert.equal(formatDateTimeGmt7('2026-12-05T10:00:00Z'), '05/12/2026 17:00', timezone)
      assert.equal(formatDateTimeGmt7('2026-12-31T18:00:00Z'), '01/01/2027 01:00', timezone)
      assert.equal(formatDateTimeGmt7(null), '—')
    }
  } finally {
    if (originalTimezone === undefined) delete process.env.TZ
    else process.env.TZ = originalTimezone
  }
})

test('AUD-04: resolveInitialProgressSelection & buildProgressSearchParams deep-link Quiz/Assignment and fall back cleanly', () => {
  const items = {
    quizzes: [
      { id: 101, title: 'Quiz 1' },
      { id: 102, title: 'Quiz 2' },
    ],
    assignments: [
      { id: 201, title: 'Essay 1' },
      { id: 202, title: 'Essay 2' },
    ],
  }

  assert.deepEqual(
    resolveInitialProgressSelection(items, 'assignment', '202'),
    { activeType: 'assignments', selectedId: '202' },
  )
  assert.deepEqual(
    resolveInitialProgressSelection(items, 'assignments', 201),
    { activeType: 'assignments', selectedId: '201' },
  )
  assert.deepEqual(
    resolveInitialProgressSelection(items, 'quiz', '102'),
    { activeType: 'quizzes', selectedId: '102' },
  )
  assert.deepEqual(
    resolveInitialProgressSelection(items, 'quizzes', '101'),
    { activeType: 'quizzes', selectedId: '101' },
  )
  // Missing params -> default first quiz
  assert.deepEqual(
    resolveInitialProgressSelection(items, null, null),
    { activeType: 'quizzes', selectedId: '101' },
  )
  // Invalid id -> fallback to default first item
  assert.deepEqual(
    resolveInitialProgressSelection(items, 'assignment', '9999'),
    { activeType: 'quizzes', selectedId: '101' },
  )
  // Switching to empty tab (?type=assignment with no id) stays on that tab cleanly
  assert.deepEqual(
    resolveInitialProgressSelection({ quizzes: [{ id: 101, title: 'Q1' }], assignments: [] }, 'assignment', null),
    { activeType: 'assignments', selectedId: '' },
  )
  // Class with only assignments defaults to first assignment
  assert.deepEqual(
    resolveInitialProgressSelection({ quizzes: [], assignments: [{ id: 201, title: 'A1' }] }, null, null),
    { activeType: 'assignments', selectedId: '201' },
  )

  assert.deepEqual(buildProgressSearchParams('assignments', 202), { type: 'assignment', id: '202' })
  assert.deepEqual(buildProgressSearchParams('quizzes', '101'), { type: 'quiz', id: '101' })
  assert.deepEqual(buildProgressSearchParams('assignments', ''), { type: 'assignment' })
})
