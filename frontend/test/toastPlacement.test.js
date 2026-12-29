import test from 'node:test'
import assert from 'node:assert/strict'
import { getToastLift } from '../src/components/toastPlacement.js'

const box = (left, top, right, bottom) => ({ left, top, right, bottom })
// Measured on the quiz editor at 768 px, scrolled to the end.
const ACTIONS = [box(33, 645, 159, 675), box(363, 699, 444, 735), box(456, 699, 578, 735), box(590, 699, 720, 735)]

test('PM-05: a toast that covers nothing stays at the bottom', () => {
  assert.equal(getToastLift(box(24, 699, 275, 744), ACTIONS), 0)
  assert.equal(getToastLift(box(24, 600, 275, 744), []), 0)
})

test('PM-05: a long toast is raised above every button in its column', () => {
  const lift = getToastLift(box(24, 616, 364, 744), ACTIONS)
  assert.equal(744 - lift, 645 - 8)
  const stacked = [box(24, 700, 100, 730), box(24, 560, 100, 600)]
  assert.equal(744 - getToastLift(box(24, 644, 364, 744), stacked), 560 - 8)
})

test('PM-05: with no free place the toast keeps its default position', () => {
  const rows = Array.from({ length: 12 }, (_, i) => box(24, 100 + i * 55, 200, 136 + i * 55))
  assert.equal(getToastLift(box(24, 644, 364, 744), rows, { minTop: 190 }), 0)
})
