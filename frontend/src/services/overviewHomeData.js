import { projectStreamSource, sortStreamEvents, streamTimestamp, STREAM_SOURCES } from './streamData.js'

export const HOME_MAX_CONCURRENCY = 4
export const HOME_ACTIVITY_LIMIT = 15
export const HOME_DEADLINES_LIMIT = 6

const DEADLINE_KIND_ORDER = { QUIZ: 0, ASSIGNMENT: 1 }
const EXCLUDED_STUDENT_DEADLINE_STATUSES = new Set(['SUBMITTED', 'GRADED', 'EXPIRED'])

function positiveId(value) {
  const id = String(value ?? '')
  if (!/^[1-9]\d*$/.test(id)) throw new Error('Invalid home resource identity')
  return id
}

export async function collectHomeSources(classes, readSource, { signal, previousBatches = [] } = {}) {
  if (!Array.isArray(classes) || classes.length === 0 || signal?.aborted) return []

  const retainedByKey = new Map()
  for (const batch of previousBatches) {
    if (batch && !batch.error && batch.key) {
      retainedByKey.set(batch.key, batch)
    }
  }

  const allTasks = []
  for (const cls of classes) {
    for (const source of STREAM_SOURCES) {
      allTasks.push({
        key: `${cls.id}:${source}`,
        classId: cls.id,
        className: cls.name,
        source,
      })
    }
  }

  const results = new Array(allTasks.length)
  const pendingIndices = []
  allTasks.forEach((task, index) => {
    const kept = retainedByKey.get(task.key)
    if (kept) {
      results[index] = { ...kept, className: task.className }
    } else {
      pendingIndices.push(index)
    }
  })

  if (pendingIndices.length > 0) {
    let cursor = 0
    async function worker() {
      while (cursor < pendingIndices.length && !signal?.aborted) {
        const taskIndex = pendingIndices[cursor++]
        const task = allTasks[taskIndex]
        try {
          const rows = await readSource(task.classId, task.source, signal)
          if (signal?.aborted) throw Object.assign(new Error('Home request cancelled'), { name: 'AbortError' })
          const events = projectStreamSource(task.source, rows, task.classId).map((ev) => ({
            ...ev,
            className: task.className,
          }))
          results[taskIndex] = {
            key: task.key,
            classId: task.classId,
            className: task.className,
            source: task.source,
            events,
            rows,
          }
        } catch (error) {
          if (signal?.aborted) throw error
          results[taskIndex] = {
            key: task.key,
            classId: task.classId,
            className: task.className,
            source: task.source,
            error,
          }
        }
      }
    }

    await Promise.all(
      Array.from({ length: Math.min(HOME_MAX_CONCURRENCY, pendingIndices.length) }, worker),
    )
  }

  if (signal?.aborted) throw Object.assign(new Error('Home request cancelled'), { name: 'AbortError' })
  return results.filter(Boolean)
}

export function buildHomeOverview(batches, role) {
  const safeBatches = Array.isArray(batches) ? batches : []
  const failures = safeBatches.filter((batch) => batch.error)

  const allEvents = safeBatches
    .filter((batch) => !batch.error && Array.isArray(batch.events))
    .flatMap((batch) => batch.events.map((ev) => ({ ...ev, className: ev.className ?? batch.className })))
  const activity = sortStreamEvents(allEvents).slice(0, HOME_ACTIVITY_LIMIT)

  const rawDeadlines = []
  for (const batch of safeBatches) {
    if (batch.error || batch.source === 'documents' || !Array.isArray(batch.rows)) continue
    const kind = batch.source === 'quizzes' ? 'QUIZ' : 'ASSIGNMENT'
    const queryKey = kind === 'QUIZ' ? 'quizId' : 'assignmentId'
    const expectedClassId = positiveId(batch.classId)

    for (const row of batch.rows) {
      if (!row || row.status !== 'PUBLISHED') continue
      if (!row.deadline || !row.serverTime) continue
      const deadlineTs = streamTimestamp(row.deadline)
      const serverTs = streamTimestamp(row.serverTime)
      if (deadlineTs <= serverTs) continue

      if (role === 'STUDENT') {
        if (row.studentStatus == null || EXCLUDED_STUDENT_DEADLINE_STATUSES.has(row.studentStatus)) {
          continue
        }
      }

      const id = positiveId(row.id)
      rawDeadlines.push({
        key: `${kind}:${id}`,
        kind,
        typeLabel: kind === 'QUIZ' ? 'Quiz' : 'Assignment',
        id: row.id,
        classId: batch.classId,
        className: batch.className,
        title: row.title,
        deadline: row.deadline,
        serverTime: row.serverTime,
        studentStatus: row.studentStatus ?? null,
        targetPath: `/classes/${expectedClassId}/${batch.source}?${queryKey}=${id}`,
      })
    }
  }

  rawDeadlines.sort((a, b) => {
    const diff = streamTimestamp(a.deadline) - streamTimestamp(b.deadline)
    if (diff !== 0n) return diff > 0n ? 1 : -1
    const classDiff = Number(a.classId) - Number(b.classId)
    if (classDiff !== 0) return classDiff
    if (a.kind !== b.kind) return DEADLINE_KIND_ORDER[a.kind] - DEADLINE_KIND_ORDER[b.kind]
    return Number(b.id) - Number(a.id)
  })

  const deadlines = rawDeadlines.slice(0, HOME_DEADLINES_LIMIT)

  return {
    activity,
    deadlines,
    failures,
    hasActivityFailure: failures.length > 0,
    hasDeadlineFailure: failures.some((batch) => batch.source !== 'documents'),
  }
}
