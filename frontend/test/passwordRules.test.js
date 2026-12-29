import test from 'node:test'
import assert from 'node:assert/strict'
import { STRINGS } from '../src/constants/strings.js'
import { getNewPasswordProblem } from '../src/services/passwordRules.js'

test('SUP-21: new passwords are limited to 72 characters and 72 UTF-8 bytes', () => {
  assert.equal(getNewPasswordProblem('secret123'), null)
  assert.equal(getNewPasswordProblem('a'.repeat(72)), null)
  assert.equal(getNewPasswordProblem('ậ'.repeat(24)), null)
  assert.equal(getNewPasswordProblem('ậ'.repeat(25)), 'passwordTooManyBytes')
  for (const bad of ['', undefined, '12345', 'a'.repeat(73), ' secret123', 'secret123 ']) {
    assert.equal(getNewPasswordProblem(bad), 'passwordInvalid')
  }
  assert.ok(STRINGS.auth.errors.passwordTooManyBytes)
  assert.ok(STRINGS.auth.errors.passwordInvalid)
})
