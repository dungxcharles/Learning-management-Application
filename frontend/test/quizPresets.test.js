import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'
import {
  QUIZ_TIME_LIMIT_PRESETS,
  applyQuizTimeLimitPreset,
  formatQuizDeadlineLabel,
  isQuizTimeLimitLocked,
  isValidQuizTimeLimit,
} from '../src/components/class/quizPresets.js'

const moduleUrl = new URL('../src/components/class/quizPresets.js', import.meta.url).href
const testDir = fileURLToPath(new URL('.', import.meta.url))

test('presets include 15, 30, 45, 60, 90 minutes and fill cleanly when unlocked', () => {
  assert.deepEqual([...QUIZ_TIME_LIMIT_PRESETS], [15, 30, 45, 60, 90])
  assert.equal(applyQuizTimeLimitPreset('', 30, { isLocked: false }), '30')
  assert.equal(applyQuizTimeLimitPreset('30', 90, { isLocked: false }), '90')
  // Unsupported preset leaves value untouched
  assert.equal(applyQuizTimeLimitPreset('75', 25, { isLocked: false }), '75')
})

test('manual integer input 1..180 stays valid while out-of-range or decimal values are rejected', () => {
  assert.equal(isValidQuizTimeLimit('75', { required: true }), true)
  assert.equal(isValidQuizTimeLimit('1', { required: true }), true)
  assert.equal(isValidQuizTimeLimit('180', { required: true }), true)
  assert.equal(isValidQuizTimeLimit('', { required: false }), true)
  assert.equal(isValidQuizTimeLimit('', { required: true }), false)
  assert.equal(isValidQuizTimeLimit('0', { required: true }), false)
  assert.equal(isValidQuizTimeLimit('181', { required: true }), false)
  assert.equal(isValidQuizTimeLimit('15.5', { required: true }), false)
  assert.equal(isValidQuizTimeLimit('-10', { required: true }), false)
})

test('QZ-11 lock prevents preset mutations when quiz already has attempts', () => {
  assert.equal(isQuizTimeLimitLocked({ isLocked: true }), true)
  assert.equal(isQuizTimeLimitLocked({ isLocked: false }), false)
  assert.equal(applyQuizTimeLimitPreset('45', 30, { isLocked: true }), '45')
  assert.equal(applyQuizTimeLimitPreset(60, 15, { isLocked: true }), 60)
})

test('Quiz card deadline label includes explicit GMT+7 across UTC, Asia/Ho_Chi_Minh, and America/Los_Angeles', () => {
  assert.equal(formatQuizDeadlineLabel(null, 'No deadline'), 'No deadline')
  const iso = '2026-12-27T18:15:00.000000Z'
  const expected = 'Deadline: 28/12/2026 01:15 GMT+7'
  for (const tz of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
    const out = execFileSync(
      process.execPath,
      [
        '--input-type=module',
        '-e',
        `import { formatQuizDeadlineLabel } from ${JSON.stringify(moduleUrl)}; console.log(formatQuizDeadlineLabel(${JSON.stringify(iso)}));`,
      ],
      { cwd: testDir, env: { ...process.env, TZ: tz }, encoding: 'utf8' },
    ).trim()
    assert.equal(out, expected, `Expected ${expected} in TZ=${tz}, got ${out}`)
  }
})
