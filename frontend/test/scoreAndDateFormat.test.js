import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { formatAttemptScoreCell, formatCompactScore } from '../src/components/class/quizResultAdapter.js'
import { STRINGS } from '../src/constants/strings.js'
import { hasUnsavedGrading, scoreInputValue, updateGradingFormField } from '../src/services/assignmentGrading.js'
import { formatStatScore } from '../src/services/assignmentProgress.js'
import { formatScoreValue } from '../src/services/notificationData.js'
import { formatDateTimeGmt7Label } from '../src/utils/dateTime.js'
import { formatScore } from '../src/utils/formatScore.js'

const CASES = [[8, '8'], ['8.00', '8'], [7.5, '7.5'], ['7.50', '7.5'], [6.67, '6.67'], ['10.00', '10'], [0, '0'], ['0.00', '0'], [-0, '0']]

test('KT-002: every score formatter gives the compact form of Spec §5.1', () => {
  for (const [value, expected] of CASES) {
    assert.equal(formatScore(value), expected)
    assert.equal(formatCompactScore(value), expected)
    assert.equal(formatStatScore(value), expected)
    assert.equal(formatScoreValue(value), `${expected}/10`)
    assert.equal(formatAttemptScoreCell({ status: 'SUBMITTED', score: value }), expected)
    assert.equal(scoreInputValue(value), expected)
  }
})

test('KT-002: a missing score is a dash, never null, NaN or an empty cell', () => {
  for (const value of [null, undefined, '', NaN, Infinity, 'abc']) assert.equal(formatScore(value), '—')
  assert.equal(scoreInputValue(null), '')
})

test('KT-002: the grading box shows the compact score without creating an unsaved change', () => {
  for (const score of [8, 7.5, 6.67, 10, 0]) {
    const row = { id: 1, score, feedback: null, fileVersion: 'v1' }
    const forms = updateGradingFormField({}, {}, row, 'feedback', '')
    assert.equal(forms[1].score, String(score))
    assert.equal(hasUnsavedGrading(forms, [row]), false)
  }
})

test('KT-002: polling keeps the exact text the teacher is typing', () => {
  const forms = updateGradingFormField({}, {}, { id: 1, score: 7.5, feedback: null, fileVersion: 'v1' }, 'score', '8.50')
  const next = updateGradingFormField(forms, {}, { id: 1, score: 7.5, feedback: null, fileVersion: 'v1' }, 'feedback', 'Good')
  assert.equal(next[1].score, '8.50')
  assert.equal(hasUnsavedGrading(next, [{ id: 1, score: 7.5, feedback: null }]), true)
})

test('KT-002: sample scores of the Welcome figures use the compact form', () => {
  const texts = JSON.stringify(STRINGS.welcome.showcase.figures).match(/\b\d{1,2}\.\d{1,2}\b/g) ?? []
  assert.deepEqual(texts.filter((text) => text.endsWith('0')), [])
})

test('KT-005: a timestamp with its timezone label does not depend on the device timezone', () => {
  const originalTimezone = process.env.TZ
  try {
    for (const timezone of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
      process.env.TZ = timezone
      assert.equal(formatDateTimeGmt7Label('2026-12-31T17:30:00Z'), '01/01/2027 00:30 GMT+7', timezone)
      assert.equal(formatDateTimeGmt7Label(null), '—', timezone)
      assert.equal(formatDateTimeGmt7Label('not a date'), '—', timezone)
    }
  } finally {
    if (originalTimezone === undefined) delete process.env.TZ
    else process.env.TZ = originalTimezone
  }
})

test('CR-AS-SCORE-LABEL: student graded assignment displays Score without redundant (0-10) while teacher grading input keeps range', () => {
  assert.equal(STRINGS.assignments.scoreLabel, 'Score')
  assert.equal(STRINGS.assignments.gradingScore, 'Score (0–10)')
  const tabSource = readFileSync(new URL('../src/components/class/AssignmentsTab.jsx', import.meta.url), 'utf8')
  assert.equal(tabSource.includes('{STRINGS.assignments.scoreLabel}: {formatScore(sub.grade)} / 10'), true)
  assert.equal(tabSource.includes('{STRINGS.assignments.gradingScore}: {formatScore(sub.grade)} / 10'), false)
})
