import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import {
  resolveDocumentTitleOnFileSelect,
  stripFileExtension,
} from '../src/components/documentFileSelection.js'

test('stripFileExtension strips only the final extension and preserves multi-dot names', () => {
  assert.equal(stripFileExtension('Chapter_01.pdf'), 'Chapter_01')
  assert.equal(stripFileExtension('a.b.pdf'), 'a.b')
  assert.equal(stripFileExtension('lecture.v2.final.docx'), 'lecture.v2.final')
  assert.equal(stripFileExtension('notes'), 'notes')
  assert.equal(stripFileExtension('.env'), '.env')
  assert.equal(stripFileExtension(''), '')
})

test('autofill populates empty title and updates on file swap before manual edit', () => {
  const first = resolveDocumentTitleOnFileSelect({
    currentTitle: '',
    titleManuallyEdited: false,
    fileName: 'Chapter_01.pdf',
  })
  assert.equal(first, 'Chapter_01')

  const swapped = resolveDocumentTitleOnFileSelect({
    currentTitle: first,
    titleManuallyEdited: false,
    fileName: 'a.b.pdf',
  })
  assert.equal(swapped, 'a.b')
})

test('autofill never overwrites a manually edited or existing non-empty title', () => {
  const preserved = resolveDocumentTitleOnFileSelect({
    currentTitle: 'Custom Title',
    titleManuallyEdited: true,
    fileName: 'Chapter_02.pdf',
  })
  assert.equal(preserved, 'Custom Title')

  // Clearing title back to empty allows autofill again
  const refilled = resolveDocumentTitleOnFileSelect({
    currentTitle: '   ',
    titleManuallyEdited: false,
    fileName: 'Chapter_03.docx',
  })
  assert.equal(refilled, 'Chapter_03')

  // Empty filename leaves current title intact
  assert.equal(
    resolveDocumentTitleOnFileSelect({ currentTitle: 'Existing', titleManuallyEdited: false, fileName: '' }),
    'Existing',
  )
})

test('DocumentPreviewModal, documentService, and strings contain zero fabricated Sample Content', () => {
  const forbidden = /(Sample Content|full document rendering is simulated|Preview is a sample)/i
  for (const rel of [
    '../src/components/DocumentPreviewModal.jsx',
    '../src/services/documentService.js',
    '../src/constants/strings.js',
  ]) {
    const src = readFileSync(new URL(rel, import.meta.url), 'utf8')
    assert.equal(forbidden.test(src), false, `${rel} must not contain fabricated preview sample content`)
  }
})
