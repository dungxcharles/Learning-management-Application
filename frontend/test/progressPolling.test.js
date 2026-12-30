import test from 'node:test'
import assert from 'node:assert/strict'
import { resolveProgressFailure } from '../src/services/progressPolling.js'

test('KT-011: temporary failures keep figures that are already on screen', () => {
  for (const status of [undefined, null, 0, 500, 502, 503, 504]) {
    assert.equal(resolveProgressFailure({ status, hasData: true }), 'keep', String(status))
  }
})

test('KT-011: the first load has nothing to keep, so it shows the error', () => {
  for (const status of [undefined, 500, 503, 403, 404]) {
    assert.equal(resolveProgressFailure({ status, hasData: false }), 'clear', String(status))
  }
})

test('KT-011: 403 and 404 always clear the figures; 401 is left to the API interceptor', () => {
  assert.equal(resolveProgressFailure({ status: 403, hasData: true }), 'clear')
  assert.equal(resolveProgressFailure({ status: 404, hasData: true }), 'clear')
  assert.equal(resolveProgressFailure({ status: 401, hasData: true }), 'ignore')
  assert.equal(resolveProgressFailure({ status: 401, hasData: false }), 'ignore')
})
