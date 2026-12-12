export const STREAM_SOURCES = ['documents', 'quizzes', 'assignments']
const KINDS = { documents: 'DOCUMENT', quizzes: 'QUIZ', assignments: 'ASSIGNMENT' }
const ORDER = { DOCUMENT: 0, QUIZ: 1, ASSIGNMENT: 2 }
const QUERY = { DOCUMENT: 'documentId', QUIZ: 'quizId', ASSIGNMENT: 'assignmentId' }

function positiveId(value) {
  const id = String(value ?? '')
  if (!/^[1-9]\d*$/.test(id)) throw new Error('Invalid stream resource identity')
  return id
}

// Preserve PostgreSQL sub-millisecond ordering rather than rounding with Date alone.
export function streamTimestamp(value) {
  const milliseconds = Date.parse(value)
  if (!Number.isFinite(milliseconds)) throw new Error('Invalid stream event time')
  const fraction = String(value).match(/\.(\d+)(?:Z|[+-]\d\d:\d\d)$/)?.[1] || ''
  return BigInt(milliseconds) * 1000000n + BigInt(fraction.slice(3, 9).padEnd(6, '0'))
}

export function projectStreamSource(source, rows, classId) {
  if (!STREAM_SOURCES.includes(source) || !Array.isArray(rows)) throw new Error('Invalid stream source')
  const expectedClass = positiveId(classId)
  return rows.flatMap((row) => {
    if (positiveId(row.classId) !== expectedClass) throw new Error('Stream resource belongs to another class')
    if (source !== 'documents') {
      if (!['DRAFT', 'PUBLISHED'].includes(row.status)) throw new Error('Invalid stream publication state')
      if (row.status === 'DRAFT') return []
    }
    const id = positiveId(row.id)
    if (typeof row.title !== 'string') throw new Error('Invalid stream resource title')
    const kind = KINDS[source]
    const occurredAt = source === 'documents' ? row.createdAt : (row.publishedAt ?? row.createdAt)
    streamTimestamp(occurredAt)
    return [{
      key: `${kind}:${id}`, kind, id: row.id, classId: row.classId, title: row.title,
      occurredAt, timeLabel: source === 'documents' ? 'Posted' : (row.publishedAt == null ? 'Created' : 'Published'),
      deadline: row.deadline ?? null,
      fileName: source === 'documents' ? row.originalFileName : null,
      target: { kind, classId: row.classId, resourceId: row.id },
      targetPath: `/classes/${expectedClass}/${source}?${QUERY[kind]}=${id}`,
    }]
  })
}

export function sortStreamEvents(events) {
  return [...events].sort((a, b) => {
    const difference = streamTimestamp(b.occurredAt) - streamTimestamp(a.occurredAt)
    if (difference !== 0n) return difference > 0n ? 1 : -1
    if (a.kind !== b.kind) return ORDER[a.kind] - ORDER[b.kind]
    const left = BigInt(positiveId(a.id)), right = BigInt(positiveId(b.id))
    return right === left ? 0 : (right > left ? 1 : -1)
  })
}

// The caller retains successful sources only inside its current class/session for partial-error Retry.
export async function collectClassStream(classId, fetchSource, { signal, previous } = {}) {
  const id = positiveId(classId)
  const retained = previous?.classId === id ? previous.sources : {}
  const sources = {}, failures = []
  const results = await Promise.all(STREAM_SOURCES.map(async (source) => {
    try {
      const events = retained?.[source] ?? projectStreamSource(source, await fetchSource(source, signal), id)
      return { source, events }
    } catch (error) { return { source, error } }
  }))
  if (signal?.aborted) throw Object.assign(new Error('Stream request cancelled'), { name: 'AbortError' })
  const denied = results.find(({ error }) => [401, 403, 404].includes(error?.status ?? error?.response?.status))
  if (denied) throw denied.error
  for (const result of results) {
    if (result.error) failures.push(result.source)
    else sources[result.source] = result.events
  }
  return { classId: id, sources, failures, events: sortStreamEvents(Object.values(sources).flat()) }
}
