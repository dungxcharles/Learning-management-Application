import test from 'node:test'
import assert from 'node:assert/strict'
import { SPOTLIGHT_TIMINGS, resolveSpotlightEvaluation } from '../src/hooks/itemSpotlightLogic.js'

test('FE-STR-01: waits while loading, on load error, or without targetId', () => {
  assert.equal(resolveSpotlightEvaluation({ targetId: null, items: [{ id: 5 }] }).action, 'wait')
  assert.equal(resolveSpotlightEvaluation({ targetId: '5', items: [{ id: 5 }], loading: true }).action, 'wait')
  assert.equal(resolveSpotlightEvaluation({ targetId: '5', items: [{ id: 5 }], loadError: 'Failed' }).action, 'wait')
})

test('FE-STR-01: spotlights an existing numeric item immediately and skips duplicate activation', () => {
  const res = resolveSpotlightEvaluation({
    targetId: ' 42 ',
    items: [{ id: 10 }, { id: 42 }],
    scopeKey: 'class-1',
    canRefetch: true,
  })
  assert.deepEqual(res, { action: 'spotlight', idStr: '42', targetKey: 'class-1:42' })

  const duplicate = resolveSpotlightEvaluation({
    targetId: '42',
    items: [{ id: 42 }],
    scopeKey: 'class-1',
    activeKey: 'class-1:42',
  })
  assert.equal(duplicate.action, 'wait')
})

test('FE-STR-01: invalid or non-positive IDs report missing immediately without refetching', () => {
  for (const badId of ['0', '-5', 'abc', '12.3', '1;drop']) {
    const res = resolveSpotlightEvaluation({
      targetId: badId,
      items: [{ id: 1 }],
      scopeKey: '1',
      canRefetch: true,
    })
    assert.equal(res.action, 'missing', badId)
  }
})

test('FE-STR-01: missing valid ID on already-loaded tab triggers exactly one refetch before reporting missing', () => {
  const first = resolveSpotlightEvaluation({
    targetId: '99',
    items: [{ id: 1 }, { id: 2 }],
    scopeKey: '1',
    refetchedKey: null,
    canRefetch: true,
  })
  assert.deepEqual(first, { action: 'refetch', idStr: '99', targetKey: '1:99' })

  // After single refetch, if still absent -> missing (prevents infinite reload loop)
  const second = resolveSpotlightEvaluation({
    targetId: '99',
    items: [{ id: 1 }, { id: 2 }],
    scopeKey: '1',
    refetchedKey: '1:99',
    canRefetch: true,
  })
  assert.deepEqual(second, { action: 'missing', idStr: '99', targetKey: '1:99' })

  // After refetch, if newly created item arrived -> spotlight
  const found = resolveSpotlightEvaluation({
    targetId: '99',
    items: [{ id: 1 }, { id: 99 }],
    scopeKey: '1',
    refetchedKey: '1:99',
    canRefetch: true,
  })
  assert.deepEqual(found, { action: 'spotlight', idStr: '99', targetKey: '1:99' })
})

test('FE-STR-01: spotlight timing constants match ui-spec §4.6 (~1.25s total, 800ms reduced-motion)', () => {
  const total = SPOTLIGHT_TIMINGS.delayMs + SPOTLIGHT_TIMINGS.popInMs + SPOTLIGHT_TIMINGS.holdMs + SPOTLIGHT_TIMINGS.popOutMs
  assert.equal(total, 1250)
  assert.equal(SPOTLIGHT_TIMINGS.reducedHoldMs, 800)
})
