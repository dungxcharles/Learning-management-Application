import test from 'node:test'
import assert from 'node:assert/strict'
import { STRINGS } from '../src/constants/strings.js'
import {
  clearRowState,
  getGradingLockReason,
  hasUnsavedGrading,
  resolveSubmissionFileVersion,
  updateGradingFormField,
} from '../src/services/assignmentGrading.js'

const PAST_DEADLINE_ASSIGNMENT = {
  deadline: '2026-12-20T10:00:00Z',
  serverTime: '2026-12-20T10:05:00Z',
}

const FUTURE_DEADLINE_ASSIGNMENT = {
  deadline: '2026-12-20T12:00:00Z',
  serverTime: '2026-12-20T10:05:00Z',
}

const SUBMITTED_ROW = {
  id: 10,
  submissionId: 55,
  fileVersion: 'a'.repeat(64),
  onTimeProcessing: false,
  score: 8,
  feedback: 'Initial feedback',
}

test('getGradingLockReason unlocks immediately after deadline with submissionId and fileVersion (no download required)', () => {
  assert.equal(getGradingLockReason(SUBMITTED_ROW, PAST_DEADLINE_ASSIGNMENT, STRINGS.assignments), '')
})

test('getGradingLockReason still locks for onTimeProcessing, missing submission/fileVersion, and before deadline', () => {
  assert.equal(
    getGradingLockReason({ ...SUBMITTED_ROW, onTimeProcessing: true }, PAST_DEADLINE_ASSIGNMENT, STRINGS.assignments),
    STRINGS.assignments.gradingProcessing,
  )
  assert.equal(
    getGradingLockReason({ ...SUBMITTED_ROW, submissionId: null, fileVersion: null }, PAST_DEADLINE_ASSIGNMENT, STRINGS.assignments),
    STRINGS.assignments.gradingNoSubmission,
  )
  assert.equal(
    getGradingLockReason({ ...SUBMITTED_ROW, fileVersion: null }, PAST_DEADLINE_ASSIGNMENT, STRINGS.assignments),
    STRINGS.assignments.gradingNoSubmission,
  )
  assert.equal(
    getGradingLockReason(SUBMITTED_ROW, FUTURE_DEADLINE_ASSIGNMENT, STRINGS.assignments),
    STRINGS.assignments.gradingLockedBeforeDeadline,
  )
})

test('updateGradingFormField pins fileVersion on first edit so 5-second polling cannot silently overwrite it', () => {
  const formsAfterEdit = updateGradingFormField({}, {}, SUBMITTED_ROW, 'score', '9')
  assert.equal(formsAfterEdit[10].score, '9')
  assert.equal(formsAfterEdit[10].feedback, 'Initial feedback')
  assert.equal(formsAfterEdit[10].fileVersion, 'a'.repeat(64))

  // Simulate 5-second poll delivering a newer fileVersion from server while teacher is still editing
  const polledRow = { ...SUBMITTED_ROW, fileVersion: 'b'.repeat(64) }
  const formsAfterFeedback = updateGradingFormField(formsAfterEdit, {}, polledRow, 'feedback', 'Updated')
  assert.equal(formsAfterFeedback[10].fileVersion, 'a'.repeat(64))
  assert.equal(resolveSubmissionFileVersion(formsAfterFeedback[10], undefined, polledRow), 'a'.repeat(64))

  // After 409 conflict cleanup, resolveSubmissionFileVersion picks up the refreshed row.fileVersion
  const clearedForms = clearRowState(formsAfterFeedback, 10)
  const clearedDownloaded = clearRowState({ 10: 'a'.repeat(64) }, 10)
  assert.equal(resolveSubmissionFileVersion(clearedForms[10], clearedDownloaded[10], polledRow), 'b'.repeat(64))
})

test('resolveSubmissionFileVersion prefers downloaded version when teacher downloaded before editing', () => {
  const polledRow = { ...SUBMITTED_ROW, fileVersion: 'b'.repeat(64) }
  assert.equal(resolveSubmissionFileVersion(undefined, 'a'.repeat(64), polledRow), 'a'.repeat(64))
})

test('SUP-19: hasUnsavedGrading reports only real differences from the saved grade', () => {
  const graded = { id: 1, score: 8.5, feedback: 'Good' }
  const ungraded = { id: 2, score: null, feedback: null }
  const rows = [graded, ungraded]
  assert.equal(hasUnsavedGrading({}, rows), false)
  assert.equal(hasUnsavedGrading({ 1: { score: '8.50', feedback: 'Good' }, 2: { score: '', feedback: '' } }, rows), false)
  assert.equal(hasUnsavedGrading({ 1: { score: '9', feedback: 'Good' } }, rows), true)
  assert.equal(hasUnsavedGrading({ 1: { score: '', feedback: 'Good' } }, rows), true)
  assert.equal(hasUnsavedGrading({ 1: { score: '8.5', feedback: '' } }, rows), true)
  assert.equal(hasUnsavedGrading({ 2: { score: '0', feedback: '' } }, rows), true)
  assert.equal(hasUnsavedGrading({ 2: { score: 'abc', feedback: '' } }, rows), true)
})
