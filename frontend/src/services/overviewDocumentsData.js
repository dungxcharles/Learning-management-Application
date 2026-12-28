import { streamTimestamp } from './streamData.js'

export const OVERVIEW_DOCUMENTS_MAX_CONCURRENCY = 4

function positiveId(value) {
  const id = String(value ?? '')
  if (!/^[1-9]\d*$/.test(id)) throw new Error('Invalid document target')
  return id
}

export function documentTarget(doc) {
  const classId = positiveId(doc?.classId)
  const id = positiveId(doc?.id)
  return `/classes/${classId}/documents?documentId=${id}`
}

export function adaptOverviewDocument(doc, className) {
  if (!doc || typeof doc !== 'object') throw new Error('Invalid class document response')
  const targetPath = documentTarget(doc)
  if (typeof doc.title !== 'string') throw new Error('Invalid class document response')
  const createdAt = doc.createdAt ?? doc.uploadedAt
  streamTimestamp(createdAt)
  const originalFileName = doc.originalFileName ?? doc.originalFilename ?? ''
  const fileSize = doc.fileSize ?? doc.fileSizeBytes ?? 0
  return {
    ...doc,
    className,
    originalFileName,
    originalFilename: originalFileName,
    fileSize,
    fileSizeBytes: fileSize,
    createdAt,
    uploadedAt: createdAt,
    targetPath,
  }
}

export function compareOverviewDocuments(a, b) {
  const diff = streamTimestamp(b.createdAt) - streamTimestamp(a.createdAt)
  if (diff !== 0n) return diff > 0n ? 1 : -1
  const classDiff = Number(a.classId) - Number(b.classId)
  if (classDiff !== 0) return classDiff
  return Number(b.id) - Number(a.id)
}

export function mergeDocumentBatches(previous, incoming, requestedClasses) {
  const ids = new Set(requestedClasses.map((cls) => String(cls.id)))
  return [...previous.filter((batch) => !ids.has(String(batch.classId))), ...incoming]
}

export function filterDocumentBatches(batches, selectedClassId = '') {
  const scoped = selectedClassId
    ? batches.filter((batch) => String(batch.classId) === String(selectedClassId))
    : batches
  const failures = scoped.filter((batch) => batch.error)
  const items = scoped.flatMap((batch) => batch.items || []).sort(compareOverviewDocuments)
  return { items, failures }
}

export function formatDocumentSize(bytes) {
  const numeric = Number(bytes)
  if (!Number.isFinite(numeric) || numeric <= 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  const idx = Math.min(units.length - 1, Math.floor(Math.log(numeric) / Math.log(1024)))
  if (idx === 0) return `${numeric} B`
  return `${(numeric / Math.pow(1024, idx)).toFixed(1)} ${units[idx]}`
}

export async function collectOverviewDocuments(classes, readDocuments, signal) {
  if (!Array.isArray(classes) || classes.length === 0 || signal?.aborted) return []
  const batches = new Array(classes.length)
  let cursor = 0

  async function worker() {
    while (cursor < classes.length && !signal?.aborted) {
      const index = cursor++
      const cls = classes[index]
      try {
        const data = await readDocuments(cls.id, signal)
        if (signal?.aborted) throw Object.assign(new Error('Document request cancelled'), { name: 'AbortError' })
        if (!Array.isArray(data) || data.some((item) => String(item?.classId) !== String(cls.id))) {
          throw new Error('Invalid class document response')
        }
        batches[index] = {
          classId: cls.id,
          className: cls.name,
          items: data.map((item) => adaptOverviewDocument(item, cls.name)),
        }
      } catch (error) {
        if (signal?.aborted) throw error
        batches[index] = { classId: cls.id, className: cls.name, error }
      }
    }
  }

  await Promise.all(Array.from({ length: Math.min(OVERVIEW_DOCUMENTS_MAX_CONCURRENCY, classes.length) }, worker))
  if (signal?.aborted) throw Object.assign(new Error('Document request cancelled'), { name: 'AbortError' })
  return batches.filter(Boolean)
}
