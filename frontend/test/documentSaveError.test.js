import test from 'node:test'
import assert from 'node:assert/strict'
import {
  classifyDocumentSaveError,
  runSequentialDocumentBatchUpload,
} from '../src/components/documentPreviewAndBatch.js'
import { STRINGS } from '../src/constants/strings.js'

const file = (name) => ({ name, size: 10, type: 'text/plain' })
const lost = () => Object.assign(new Error('Network Error'), { code: 'ERR_NETWORK', request: {} })

test('KT-003: only a request without any HTTP response is unconfirmed', () => {
  assert.equal(classifyDocumentSaveError(lost()), 'uploadUnconfirmed')
  assert.equal(classifyDocumentSaveError({ code: 'ECONNABORTED', request: {} }), 'uploadUnconfirmed')
  assert.equal(classifyDocumentSaveError({ status: 500, request: {}, response: { status: 500 } }), 'uploadFailed')
  assert.equal(classifyDocumentSaveError({ status: 503, request: {}, response: { status: 503 } }), 'uploadFailed')
  // Failed before anything was sent.
  assert.equal(classifyDocumentSaveError(new TypeError('bug')), 'uploadFailed')
})

test('KT-003: HTTP failures map to the field or status that caused them', () => {
  assert.equal(classifyDocumentSaveError({ status: 413 }), 'fileSizeExceeded')
  assert.equal(classifyDocumentSaveError({ status: 413, fieldErrors: { file: 'x' } }), 'fileSizeExceeded')
  assert.equal(classifyDocumentSaveError({ status: 400, fieldErrors: { title: 'x' } }), 'titleInvalid')
  assert.equal(classifyDocumentSaveError({ status: 400, fieldErrors: { description: 'x' } }), 'descriptionTooLong')
  assert.equal(classifyDocumentSaveError({ status: 400, fieldErrors: { file: 'x' } }), 'fileTypeInvalid')
  assert.equal(classifyDocumentSaveError({ status: 403 }), 'forbidden')
  assert.equal(classifyDocumentSaveError({ status: 404 }), 'notFound')
})

test('KT-003: a batch marks the file whose response was lost, sends it once, and keeps going', async () => {
  const sent = []
  const report = await runSequentialDocumentBatchUpload({
    files: [file('one.txt'), file('two.txt'), file('three.txt')],
    errorMessages: STRINGS.documents.errors,
    uploadOne: async ({ title }) => {
      sent.push(title)
      if (title === 'two') throw lost()
      return { id: title, title }
    },
  })
  assert.deepEqual(sent, ['one', 'two', 'three'])
  assert.equal(report.succeeded.length, 2)
  assert.equal(report.failed.length, 1)
  assert.equal(report.failed[0].errorCode, 'uploadUnconfirmed')
  assert.equal(report.failed[0].errorMessage, STRINGS.documents.errors.uploadUnconfirmed)
})
