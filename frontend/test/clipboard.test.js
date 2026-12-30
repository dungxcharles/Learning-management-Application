import test from 'node:test'
import assert from 'node:assert/strict'
import { copyText } from '../src/utils/clipboard.js'

test('KT-010: reports success only after writeText has finished', async () => {
  let finish
  let settled = false
  const written = []
  const pending = copyText('ABC123', {
    writeText: (text) => { written.push(text); return new Promise((resolve) => { finish = resolve }) },
  }).then((result) => { settled = true; return result })
  await new Promise((resolve) => setImmediate(resolve))
  assert.equal(settled, false)
  finish()
  assert.equal(await pending, true)
  assert.deepEqual(written, ['ABC123'])
})

test('KT-010: a denied, throwing or missing clipboard is a failure, never an exception', async () => {
  assert.equal(await copyText('ABC123', { writeText: () => Promise.reject(new Error('NotAllowedError')) }), false)
  assert.equal(await copyText('ABC123', { writeText: () => { throw new Error('not focused') } }), false)
  assert.equal(await copyText('ABC123', null), false)
  assert.equal(await copyText('ABC123', {}), false)
  assert.equal(await copyText('', { writeText: async () => {} }), false)
})
