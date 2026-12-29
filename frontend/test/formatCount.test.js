import test from 'node:test'
import assert from 'node:assert/strict'
import { formatCount } from '../src/utils/formatCount.js'

test('formatCount handles 0, 1, and plural counts for questions and attempts', () => {
  assert.equal(formatCount(0, 'question'), '0 questions')
  assert.equal(formatCount(1, 'question'), '1 question')
  assert.equal(formatCount(2, 'question'), '2 questions')
  assert.equal(formatCount(15, 'question'), '15 questions')

  assert.equal(formatCount(0, 'attempt'), '0 attempts')
  assert.equal(formatCount(1, 'attempt'), '1 attempt')
  assert.equal(formatCount(3, 'attempt'), '3 attempts')
})

test('formatCount handles custom plural and invalid inputs safely', () => {
  assert.equal(formatCount(1, 'class', 'classes'), '1 class')
  assert.equal(formatCount(2, 'class', 'classes'), '2 classes')
  assert.equal(formatCount(null, 'question'), '0 questions')
  assert.equal(formatCount(undefined, 'attempt'), '0 attempts')
  assert.equal(formatCount(-4, 'question'), '0 questions')
})
