import test from 'node:test'
import assert from 'node:assert/strict'
import { buildAssignmentProgress } from '../src/services/assignmentProgress.js'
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
    onTimeProcessing: false, score: 6, feedback: null, gradedAt: '2026-12-05T01:10:00Z',
  },
  {
    studentId: 103, username: 'c', displayName: 'Student C', joinedAt: '2026-12-01T02:00:00Z',
    status: 'MISSING', submissionId: null, submittedAt: null,
    onTimeProcessing: false, score: null, feedback: null, gradedAt: null,
  },
]

test('LP-02 maps all four Assignment statuses plus on-time PROCESSING and keeps 0 distinct from null', () => {
  const response = {
    item,
    serverTime,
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
  // PROCESSING (uncommitted first upload) must not count toward completed/submitted.
  assert.deepEqual([progress.toComplete, progress.completed, progress.notCompleted, progress.submittedCount, progress.gradedCount], [5, 2, 3, 2, 1])
  assert.deepEqual([progress.average, progress.highest, progress.lowest], ['0.00', '0.00', '0.00'])
})

test('the current grade replaces the old result in the roster and statistics', () => {
  const before = buildAssignmentProgress({ item, serverTime, students: rows })
  assert.equal(before.average, '7.00')
  const updated = buildAssignmentProgress({
    item,
    serverTime,
    students: [{ ...rows[0], score: 0, feedback: 'New feedback' }, ...rows.slice(1)],
  })
  assert.deepEqual([updated.toComplete, updated.completed, updated.gradedCount], [3, 2, 2])
  assert.equal(updated.students[0].score, '0.00')
  assert.equal(updated.students[0].numericScore, 0)
  assert.equal(updated.students[0].feedback, 'New feedback')
  assert.deepEqual([updated.average, updated.highest, updated.lowest], ['3.00', '6.00', '0.00'])
  assert.equal(updated.students[2].score, '—')
  assert.equal(updated.students[2].numericScore, null)
})

test('submitted without a grade counts as complete but not as a score, and empty roster yields dashes', () => {
  const progress = buildAssignmentProgress({
    item,
    serverTime,
    students: [{ ...rows[0], status: 'SUBMITTED', score: null, gradedAt: null }, rows[2]],
  })
  assert.deepEqual([progress.completed, progress.gradedCount, progress.submittedCount], [1, 0, 1])
  assert.deepEqual([progress.average, progress.highest, progress.lowest], ['—', '—', '—'])

  const empty = buildAssignmentProgress({ item, serverTime, students: [] })
  assert.deepEqual(empty.students, [])
  assert.deepEqual([empty.toComplete, empty.completed, empty.notCompleted], [0, 0, 0])
  assert.deepEqual([empty.average, empty.highest, empty.lowest], ['—', '—', '—'])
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
