import test from 'node:test'
import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { STRINGS } from '../src/constants/strings.js'
import { validateClassName } from '../src/services/classVisibility.js'
import { isResponseLost } from '../src/utils/networkError.js'

test('PM-03: a class name of only spaces is refused with a message', () => {
  for (const name of ['', '   ', '\t\n', null, undefined]) assert.equal(validateClassName(name), STRINGS.classes.nameRequired)
})

test('PM-03: the trimmed class name must have 3 to 150 characters', () => {
  for (const name of ['A', '  AB  ', 'x'.repeat(151)]) assert.equal(validateClassName(name), STRINGS.classes.nameLength)
  for (const name of ['ABC', '  ABC  ', 'x'.repeat(150), ` ${'x'.repeat(150)} `]) assert.equal(validateClassName(name), '')
})

test('PM-04: only a request without any HTTP response counts as lost', () => {
  assert.equal(isResponseLost({ code: 'ERR_NETWORK', request: {} }), true)
  assert.equal(isResponseLost({ code: 'ECONNABORTED' }), true)
  assert.equal(isResponseLost({ request: {} }), true)
  for (const status of [400, 403, 500, 503]) {
    assert.equal(isResponseLost({ status, code: 'ERR_BAD_RESPONSE', request: {} }), false)
    assert.equal(isResponseLost({ response: { status }, request: {} }), false)
  }
  assert.equal(isResponseLost(new TypeError('bug')), false)
  assert.equal(isResponseLost(undefined), false)
})

test('PM-04: the message says the class may exist and asks to check the list', () => {
  assert.match(STRINGS.classes.createUnconfirmed, /may already have been created/)
  assert.match(STRINGS.classes.createUnconfirmed, /Check the class list/)
})

test('PM-07: Create Class and Edit Class check the name with the same rule before any request', async () => {
  const forms = [
    ['ClassListPage.jsx', 'handleCreateSubmit', 'validateClassName(className)', 'classService.createClass('],
    ['ClassDetailPage.jsx', 'handleEditSubmit', 'validateClassName(editName)', 'classService.updateClass('],
  ]
  for (const [file, handler, check, request] of forms) {
    const source = await readFile(new URL(`../src/pages/${file}`, import.meta.url), 'utf8')
    const body = source.slice(source.indexOf(`const ${handler} = `))
    const checked = body.indexOf(check)
    assert.ok(checked > 0 && checked < body.indexOf(request), `${file}: ${check} must run before ${request}`)
  }
})
