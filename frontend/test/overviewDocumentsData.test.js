import test from 'node:test'
import assert from 'node:assert/strict'
import {
  collectOverviewDocuments,
  compareOverviewDocuments,
  documentTarget,
  filterDocumentBatches,
  formatDocumentSize,
  mergeDocumentBatches,
} from '../src/services/overviewDocumentsData.js'

test('documentTarget builds safe deep-link and rejects malformed ids', () => {
  assert.equal(documentTarget({ classId: 12, id: 99 }), '/classes/12/documents?documentId=99')
  assert.throws(() => documentTarget({ classId: 12, id: '../99' }))
  assert.throws(() => documentTarget({ classId: 0, id: 5 }))
  assert.throws(() => documentTarget({ classId: 'abc', id: 5 }))
})

test('compareOverviewDocuments sorts by microsecond createdAt desc, classId asc, id desc', () => {
  const docs = [
    { id: 1, classId: 2, createdAt: '2026-12-27T10:00:00.123456Z' },
    { id: 2, classId: 1, createdAt: '2026-12-27T10:00:00.123456Z' },
    { id: 3, classId: 1, createdAt: '2026-12-27T10:00:00.123456Z' },
    { id: 4, classId: 3, createdAt: '2026-12-27T10:00:00.123457Z' },
  ]
  assert.deepEqual(docs.sort(compareOverviewDocuments).map((d) => d.id), [4, 3, 2, 1])
})

test('collectOverviewDocuments enforces concurrency <= 4 and keeps errors distinct from empty classes', async () => {
  let active = 0
  let peak = 0
  let calls = 0
  const classes = Array.from({ length: 9 }, (_, i) => ({ id: i + 1, name: `Class ${i + 1}` }))

  const batches = await collectOverviewDocuments(classes, async (classId) => {
    calls += 1
    active += 1
    peak = Math.max(peak, active)
    await new Promise((resolve) => setTimeout(resolve, 4))
    active -= 1
    if (classId === 4) throw Object.assign(new Error('500 failed'), { status: 500 })
    if (classId === 2) return []
    return [{
      id: 100 + classId,
      classId,
      title: `Doc ${classId}`,
      originalFileName: `file-${classId}.pdf`,
      fileType: 'PDF',
      fileSize: 2048,
      createdAt: `2026-12-27T08:00:0${classId}.000000Z`,
    }]
  })

  assert.equal(calls, 9)
  assert.equal(peak, 4)
  assert.equal(batches[3].error.status, 500)
  assert.equal(batches[3].className, 'Class 4')
  assert.deepEqual(batches[1].items, [])
  assert.equal(batches[0].items[0].className, 'Class 1')
  assert.equal(batches[0].items[0].targetPath, '/classes/1/documents?documentId=101')
  assert.equal(batches[0].items[0].originalFilename, 'file-1.pdf')
  assert.equal(batches[0].items[0].fileSizeBytes, 2048)
})

test('zero classes and aborted signal start zero requests; mid-flight abort rejects stale load', async () => {
  let calls = 0
  assert.deepEqual(await collectOverviewDocuments([], async () => { calls += 1; return [] }), [])

  const preAborted = new AbortController()
  preAborted.abort()
  assert.deepEqual(await collectOverviewDocuments([{ id: 1, name: 'A' }], async () => { calls += 1; return [] }, preAborted.signal), [])
  assert.equal(calls, 0)

  const live = new AbortController()
  let launched = 0
  await assert.rejects(
    collectOverviewDocuments(
      Array.from({ length: 6 }, (_, i) => ({ id: i + 1, name: `C${i + 1}` })),
      async (id) => {
        launched += 1
        await new Promise((resolve) => setTimeout(resolve, 10))
        if (id === 1) live.abort()
        return []
      },
      live.signal,
    ),
    (err) => err.name === 'AbortError',
  )
  assert.ok(launched <= 4, `expected abort to prevent later classes from starting, got ${launched}`)
})

test('filterDocumentBatches filters by selected class and mergeDocumentBatches retries failed classes only', () => {
  const okBatch = {
    classId: 2,
    className: 'Class B',
    items: [{ id: 20, classId: 2, className: 'Class B', createdAt: '2026-12-27T09:00:00Z' }],
  }
  const previous = [{ classId: 1, className: 'Class A', error: new Error('network') }, okBatch]
  const beforeRetry = filterDocumentBatches(previous, '')
  assert.equal(beforeRetry.items.length, 1)
  assert.equal(beforeRetry.failures.length, 1)

  const incoming = [{
    classId: 1,
    className: 'Class A',
    items: [{ id: 10, classId: 1, className: 'Class A', createdAt: '2026-12-27T10:00:00Z' }],
  }]
  const merged = mergeDocumentBatches(previous, incoming, [{ id: 1, name: 'Class A' }])
  assert.equal(merged.length, 2)
  assert.equal(merged[0], okBatch)

  const all = filterDocumentBatches(merged, '')
  assert.deepEqual(all.items.map((d) => d.id), [10, 20])
  assert.equal(all.failures.length, 0)

  const onlyClassB = filterDocumentBatches(merged, '2')
  assert.deepEqual(onlyClassB.items.map((d) => d.id), [20])
})

test('mismatched classId payload becomes an explicit class failure instead of empty or rewritten list', async () => {
  const batches = await collectOverviewDocuments(
    [{ id: 1, name: 'Authorized Class' }],
    async () => [{ id: 5, classId: 99, title: 'Leaked', createdAt: '2026-12-27T10:00:00Z' }],
  )
  assert.equal(batches[0].className, 'Authorized Class')
  assert.equal(batches[0].error.message, 'Invalid class document response')
  assert.equal(batches[0].items, undefined)
  assert.equal(formatDocumentSize(0), '0 B')
  assert.equal(formatDocumentSize(1536), '1.5 KB')
})
