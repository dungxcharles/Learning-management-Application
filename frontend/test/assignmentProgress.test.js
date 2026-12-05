import test from 'node:test'
import assert from 'node:assert/strict'
import { buildAssignmentProgress } from '../src/services/assignmentProgress.js'

const item = { id: 3, title: 'Essay', type: 'assignment', deadline: '2026-12-05T00:00:00Z' }
const rows = [
  { username: 'a', displayName: 'Student A', status: 'GRADED', score: 8, feedback: 'Old feedback', submittedAt: '2026-12-04T00:00:00Z' },
  { username: 'b', displayName: 'Student B', status: 'GRADED', score: 6, feedback: null, submittedAt: '2026-12-04T01:00:00Z' },
  { username: 'c', displayName: 'Student C', status: 'MISSING', score: null, feedback: null, submittedAt: null },
]

test('the current grade replaces the old result in the roster and statistics', () => {
  const before = buildAssignmentProgress(item, rows)
  assert.equal(before.average, '7.00')
  const updated = buildAssignmentProgress(item, [{ ...rows[0], score: 0, feedback: 'New feedback' }, ...rows.slice(1)])
  assert.deepEqual([updated.toComplete, updated.completed, updated.gradedCount], [3, 2, 2])
  assert.equal(updated.students[0].score, '0.00')
  assert.equal(updated.students[0].feedback, 'New feedback')
  assert.deepEqual([updated.average, updated.highest, updated.lowest], ['3.00', '6.00', '0.00'])
  assert.equal(updated.students[2].score, '—')
})

test('submitted without a grade counts as complete but not as a score', () => {
  const progress = buildAssignmentProgress(item, [{ ...rows[0], status: 'SUBMITTED', score: null }, rows[2]])
  assert.deepEqual([progress.completed, progress.gradedCount, progress.submittedCount], [1, 0, 1])
  assert.deepEqual([progress.average, progress.highest, progress.lowest], ['—', '—', '—'])
})
