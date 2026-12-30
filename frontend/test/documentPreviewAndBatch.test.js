import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import {
  DOCUMENT_PREVIEW_KINDS,
  createBlobUrlManager,
  deriveBatchDocumentTitle,
  getDocumentPreviewKind,
  mapDocumentPreviewError,
  mergeDocumentUploadSelection,
  runSequentialDocumentBatchUpload,
  validateBatchDocumentFiles,
} from '../src/components/documentPreviewAndBatch.js'

const __dirname = path.dirname(fileURLToPath(import.meta.url))

test('PB-06.03 (G11): getDocumentPreviewKind classifies TXT, PDF, DOCX from fileType or filename', () => {
  assert.equal(getDocumentPreviewKind({ fileType: 'TXT', originalFilename: 'notes.txt' }), DOCUMENT_PREVIEW_KINDS.TXT)
  assert.equal(getDocumentPreviewKind({ fileType: 'pdf', originalFilename: 'slides.v2.pdf' }), DOCUMENT_PREVIEW_KINDS.PDF)
  assert.equal(getDocumentPreviewKind({ fileType: 'DOCX', originalFilename: 'report.docx' }), DOCUMENT_PREVIEW_KINDS.DOCX)
  assert.equal(getDocumentPreviewKind({ originalFileName: 'README.TXT' }), DOCUMENT_PREVIEW_KINDS.TXT)
  assert.equal(getDocumentPreviewKind({ originalFileName: 'handout.pdf' }), DOCUMENT_PREVIEW_KINDS.PDF)
  assert.equal(getDocumentPreviewKind({ originalFileName: 'spec.docx' }), DOCUMENT_PREVIEW_KINDS.DOCX)
  assert.equal(getDocumentPreviewKind({ originalFileName: 'image.png' }), DOCUMENT_PREVIEW_KINDS.OTHER)
})

test('PB-06.03 (G11): mapDocumentPreviewError returns pure English messages for 403/404/network without Vietnamese leakage', () => {
  const err403 = mapDocumentPreviewError({ status: 403, message: 'Không có quyền truy cập' })
  assert.equal(err403.code, 'PREVIEW_FORBIDDEN')
  assert.equal(err403.retryable, false)
  assert.equal(/[^\x00-\x7F]/.test(err403.message), false)

  const err404 = mapDocumentPreviewError({ response: { status: 404 }, message: 'Không tìm thấy tài liệu' })
  assert.equal(err404.code, 'PREVIEW_NOT_FOUND')
  assert.equal(err404.retryable, false)
  assert.equal(/[^\x00-\x7F]/.test(err404.message), false)

  const err500 = mapDocumentPreviewError({ status: 500, message: 'Lỗi máy chủ' })
  assert.equal(err500.code, 'PREVIEW_LOAD_FAILED')
  assert.equal(err500.retryable, true)
  assert.equal(/[^\x00-\x7F]/.test(err500.message), false)
})

test('PB-06.03 (G11): createBlobUrlManager revokes previous URL on replace and on close/unmount (zero leak)', () => {
  const created = []
  const revoked = []
  let seq = 0
  const fakeUrlApi = {
    createObjectURL: () => {
      const url = `blob:test-${++seq}`
      created.push(url)
      return url
    },
    revokeObjectURL: (url) => {
      revoked.push(url)
    },
  }

  const manager = createBlobUrlManager(fakeUrlApi)
  const first = manager.replace({ size: 10 })
  assert.equal(first, 'blob:test-1')
  assert.equal(manager.current(), 'blob:test-1')
  assert.deepEqual(revoked, [])

  const second = manager.replace({ size: 20 })
  assert.equal(second, 'blob:test-2')
  assert.deepEqual(revoked, ['blob:test-1'])

  manager.revoke()
  manager.revoke() // idempotent double revoke
  assert.equal(manager.current(), null)
  assert.deepEqual(revoked, ['blob:test-1', 'blob:test-2'])
  assert.equal(revoked.length, created.length)
})

test('PB-06.03 (G11): batch upload validates files independently and uploads valid files strictly sequentially without aborting on invalid file', async () => {
  assert.equal(deriveBatchDocumentTitle('Lecture.01.pdf'), 'Lecture.01')
  assert.equal(deriveBatchDocumentTitle('a.txt'), 'a.txt')

  const files = [
    { name: 'Notes_Week1.txt', size: 120 },
    { name: 'diagram.png', size: 512 },
    { name: 'Huge_Deck.pdf', size: 10 * 1024 * 1024 + 1 },
    { name: 'Chapter.02.pdf', size: 2048 },
  ]

  const preview = validateBatchDocumentFiles(files)
  assert.deepEqual(preview.map((x) => x.valid), [true, false, false, true])
  assert.equal(preview[1].errorCode, 'fileTypeInvalid')
  assert.equal(preview[2].errorCode, 'fileSizeExceeded')

  let active = 0
  let peak = 0
  const uploadedOrder = []
  const report = await runSequentialDocumentBatchUpload({
    files,
    description: 'Week 1 bundle',
    uploadOne: async ({ title, description, file }) => {
      active++
      peak = Math.max(peak, active)
      uploadedOrder.push({ title, description, name: file.name })
      await new Promise((r) => setTimeout(r, 3))
      active--
      return { id: uploadedOrder.length, title, originalFilename: file.name }
    },
  })

  assert.equal(peak, 1) // strictly sequential
  assert.equal(report.total, 4)
  assert.equal(report.succeeded.length, 2)
  assert.equal(report.failed.length, 2)
  assert.deepEqual(uploadedOrder, [
    { title: 'Notes_Week1', description: 'Week 1 bundle', name: 'Notes_Week1.txt' },
    { title: 'Chapter.02', description: 'Week 1 bundle', name: 'Chapter.02.pdf' },
  ])
  assert.equal(report.results[0].status, 'succeeded')
  assert.equal(report.results[1].status, 'failed')
  assert.equal(report.results[1].errorCode, 'fileTypeInvalid')
  assert.equal(report.results[2].status, 'failed')
  assert.equal(report.results[2].errorCode, 'fileSizeExceeded')
  assert.equal(report.results[3].status, 'succeeded')
})

test('PB-06.03 (G11): server error on one valid file does not prevent uploading remaining valid files', async () => {
  const files = [
    { name: 'First_File.txt', size: 50 },
    { name: 'Second_File.pdf', size: 100 },
  ]
  const report = await runSequentialDocumentBatchUpload({
    files,
    uploadOne: async ({ file }) => {
      if (file.name === 'First_File.txt') {
        const err = new Error('Too large')
        err.status = 413
        throw err
      }
      return { id: 99, title: 'Second_File', originalFilename: file.name }
    },
  })

  assert.equal(report.succeeded.length, 1)
  assert.equal(report.failed.length, 1)
  assert.equal(report.failed[0].fileName, 'First_File.txt')
  assert.equal(report.failed[0].errorMessage, 'File size must not exceed 10 MB.')
  assert.equal(report.succeeded[0].fileName, 'Second_File.pdf')
})

test('PB-06.03 (G11): DocumentPreviewModal has zero dangerouslySetInnerHTML, zero Sample Content, and revokes ObjectURLs', () => {
  const modalSource = fs.readFileSync(
    path.resolve(__dirname, '../src/components/DocumentPreviewModal.jsx'),
    'utf8',
  )
  assert.equal(modalSource.includes('dangerouslySetInnerHTML'), false)
  assert.equal(/sample content|simulated preview/i.test(modalSource), false)
  assert.equal(modalSource.includes('createBlobUrlManager'), true)
  assert.equal(modalSource.includes('manager.revoke()'), true)
})

test('CR-DOC-ATTACH: sequential Attach picks append valid files instead of overwriting', () => {
  const f1 = { name: 'ScoreTable.pdf', size: 800, lastModified: 1001 }
  const f2 = { name: 'Bai_9_Hoc_may.pdf', size: 3400, lastModified: 1002 }
  const f3 = { name: 'Notes.docx', size: 1200, lastModified: 1003 }
  const f4 = { name: 'Readme.txt', size: 300, lastModified: 1004 }

  const step1 = mergeDocumentUploadSelection([], [f1])
  assert.deepEqual(step1.files, [f1])
  assert.deepEqual(step1.added, [f1])
  assert.deepEqual(step1.rejected, [])
  assert.deepEqual(step1.skippedDuplicates, [])
  assert.equal(step1.errorMessage, '')
  assert.equal(step1.duplicateNotice, '')

  // Second single-file pick appends instead of replacing f1
  const step2 = mergeDocumentUploadSelection(step1.files, [f2])
  assert.deepEqual(step2.files, [f1, f2])
  assert.deepEqual(step2.added, [f2])
  assert.equal(step2.errorMessage, '')

  // Third single-file pick appends onto batch list
  const step3 = mergeDocumentUploadSelection(step2.files, [f3])
  assert.deepEqual(step3.files, [f1, f2, f3])
  assert.deepEqual(step3.added, [f3])

  // Multi-file pick appends onto existing list instead of overwriting
  const step4 = mergeDocumentUploadSelection([f1, f2], [f3, f4])
  assert.deepEqual(step4.files, [f1, f2, f3, f4])
  assert.deepEqual(step4.added, [f3, f4])
})

test('CR-DOC-ATTACH: invalid picked files are rejected while existing valid files remain intact', () => {
  const existing = { name: 'ScoreTable.pdf', size: 800, lastModified: 1001 }
  const validNew = { name: 'Summary.txt', size: 256, lastModified: 1002 }
  const badExt = { name: 'photo.png', size: 500, lastModified: 1003 }
  const emptyFile = { name: 'blank.pdf', size: 0, lastModified: 1004 }
  const hugeFile = { name: 'huge.pdf', size: 10 * 1024 * 1024 + 1, lastModified: 1005 }

  // Invalid single pick from empty list -> stays empty with standard error
  const fromEmpty = mergeDocumentUploadSelection([], [badExt])
  assert.deepEqual(fromEmpty.files, [])
  assert.equal(fromEmpty.rejected.length, 1)
  assert.equal(fromEmpty.rejected[0].errorCode, 'fileTypeInvalid')
  assert.equal(fromEmpty.errorMessage, 'Only PDF, DOCX, and TXT files are supported.')

  // Invalid single pick when valid file exists -> preserves existing, does NOT add bad file
  const keepExisting = mergeDocumentUploadSelection([existing], [badExt])
  assert.deepEqual(keepExisting.files, [existing])
  assert.deepEqual(keepExisting.added, [])
  assert.equal(keepExisting.rejected.length, 1)
  assert.equal(keepExisting.rejected[0].errorCode, 'fileTypeInvalid')
  assert.match(keepExisting.errorMessage, /photo\.png/)
  assert.match(keepExisting.errorMessage, /PDF, DOCX, and TXT/)

  // Mixed valid + invalid pick -> appends only valid files, reports rejected ones
  const mixed = mergeDocumentUploadSelection([existing], [validNew, emptyFile, hugeFile])
  assert.deepEqual(mixed.files, [existing, validNew])
  assert.deepEqual(mixed.added, [validNew])
  assert.deepEqual(mixed.rejected.map((r) => r.errorCode), ['fileEmpty', 'fileSizeExceeded'])
  assert.match(mixed.errorMessage, /blank\.pdf/)
  assert.match(mixed.errorMessage, /huge\.pdf/)
})

test('CR-DOC-ATTACH: duplicate files matching name + size + lastModified are skipped without blocking', () => {
  const f1 = { name: 'ScoreTable.pdf', size: 800, lastModified: 1001 }
  const f1Duplicate = { name: 'ScoreTable.pdf', size: 800, lastModified: 1001 }
  const f1UpdatedTimestamp = { name: 'ScoreTable.pdf', size: 800, lastModified: 2002 }
  const f1DifferentSize = { name: 'ScoreTable.pdf', size: 900, lastModified: 1001 }

  const dup = mergeDocumentUploadSelection([f1], [f1Duplicate])
  assert.deepEqual(dup.files, [f1])
  assert.deepEqual(dup.added, [])
  assert.equal(dup.skippedDuplicates.length, 1)
  assert.equal(dup.errorMessage, '')
  assert.match(dup.duplicateNotice, /ScoreTable\.pdf/)

  // Duplicate inside the same pick is deduplicated
  const samePickDup = mergeDocumentUploadSelection([], [f1, f1Duplicate])
  assert.deepEqual(samePickDup.files, [f1])
  assert.equal(samePickDup.skippedDuplicates.length, 1)

  // Distinct lastModified or size with same filename is allowed
  const distinctTime = mergeDocumentUploadSelection([f1], [f1UpdatedTimestamp])
  assert.deepEqual(distinctTime.files, [f1, f1UpdatedTimestamp])
  assert.deepEqual(distinctTime.skippedDuplicates, [])

  const distinctSize = mergeDocumentUploadSelection([f1], [f1DifferentSize])
  assert.deepEqual(distinctSize.files, [f1, f1DifferentSize])
  assert.deepEqual(distinctSize.skippedDuplicates, [])
})

test('CR-DOC-ATTACH: DocumentsTab wires append helper, disables Attach on batchReport, and keeps Edit single-file', () => {
  const tabSource = fs.readFileSync(
    path.resolve(__dirname, '../src/components/class/DocumentsTab.jsx'),
    'utf8',
  )
  assert.equal(tabSource.includes('mergeDocumentUploadSelection'), true)
  assert.equal(tabSource.includes('multiple={!editingDoc}'), true)
  assert.equal(tabSource.includes('disabled={submitting || Boolean(batchReport)}'), true)
})
