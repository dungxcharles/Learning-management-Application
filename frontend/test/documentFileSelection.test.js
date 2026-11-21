import test from 'node:test'
import assert from 'node:assert/strict'
import { resolveFileSelection } from '../src/components/documentFileSelection.js'

const options = { accept: '.pdf,.docx,.txt', maxSizeMB: 10 }
const previousPdf = { name: 'lesson.pdf', size: 100 }

test('invalid extension clears a previously selected file', () => {
  const result = resolveFileSelection(previousPdf, { name: 'script.exe', size: 100 }, options)
  assert.equal(result.file, null)
  assert.equal(result.error, 'fileTypeInvalid')
})

test('oversized selection clears a previously selected file', () => {
  const result = resolveFileSelection(previousPdf, { name: 'large.pdf', size: 10 * 1024 * 1024 + 1 }, options)
  assert.equal(result.file, null)
  assert.equal(result.error, 'fileSizeExceeded')
})

test('valid selection replaces the previous file and cancel keeps it', () => {
  const replacement = { name: 'notes.txt', size: 20 }
  assert.deepEqual(resolveFileSelection(previousPdf, replacement, options), { file: replacement, error: null })
  assert.deepEqual(resolveFileSelection(previousPdf, null, options), { file: previousPdf, error: null })
})
