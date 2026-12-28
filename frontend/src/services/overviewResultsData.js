import { formatStatScore } from './assignmentProgress.js'
import { streamTimestamp } from './streamData.js'

export const RESULTS_MAX_CONCURRENCY = 4

const RESOURCE_SOURCES = ['quizzes', 'assignments']
const TYPE_ORDER = { Quiz: 0, Assignment: 1 }

function positiveId(value) {
  const id = String(value ?? '')
  if (!/^[1-9]\d*$/.test(id)) throw new Error('Invalid result resource identity')
  return id
}

async function runBoundedPool(indices, execute, signal, maxConcurrency = RESULTS_MAX_CONCURRENCY) {
  if (!indices.length || signal?.aborted) return
  let cursor = 0
  async function worker() {
    while (cursor < indices.length && !signal?.aborted) {
      const idx = indices[cursor++]
      await execute(idx)
    }
  }
  await Promise.all(Array.from({ length: Math.min(maxConcurrency, indices.length) }, worker))
}

async function collectClassResources(classes, readResource, { signal, previousResourceBatches = [] } = {}) {
  if (!Array.isArray(classes) || classes.length === 0 || signal?.aborted) return []

  const retained = new Map()
  for (const batch of previousResourceBatches) {
    if (batch && !batch.error && batch.key) retained.set(batch.key, batch)
  }

  const tasks = []
  for (const cls of classes) {
    for (const source of RESOURCE_SOURCES) {
      tasks.push({ key: `${cls.id}:${source}`, classId: cls.id, className: cls.name, source })
    }
  }

  const results = new Array(tasks.length)
  const pending = []
  tasks.forEach((task, index) => {
    const kept = retained.get(task.key)
    if (kept) results[index] = { ...kept, className: task.className }
    else pending.push(index)
  })

  await runBoundedPool(pending, async (index) => {
    const task = tasks[index]
    try {
      const rows = await readResource(task.classId, task.source, signal)
      if (signal?.aborted) throw Object.assign(new Error('Results request cancelled'), { name: 'AbortError' })
      if (!Array.isArray(rows) || rows.some((item) => String(item?.classId) !== String(task.classId))) {
        throw new Error('Invalid class results response')
      }
      results[index] = { ...task, rows }
    } catch (error) {
      if (signal?.aborted) throw error
      results[index] = { ...task, error }
    }
  }, signal)

  if (signal?.aborted) throw Object.assign(new Error('Results request cancelled'), { name: 'AbortError' })
  return results.filter(Boolean)
}

export async function collectStudentResults(
  classes,
  { readResource, readAttemptResult },
  { signal, previous = null } = {},
) {
  if (!Array.isArray(classes) || classes.length === 0 || signal?.aborted) {
    return { resourceBatches: [], attemptBatches: [], items: [], failures: [], forbiddenClassIds: [] }
  }

  const resourceBatches = await collectClassResources(classes, readResource, {
    signal,
    previousResourceBatches: previous?.resourceBatches || [],
  })

  const forbiddenClassIds = new Set(
    resourceBatches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId),
  )

  const retainedAttempts = new Map()
  for (const batch of previous?.attemptBatches || []) {
    if (batch && !batch.error && batch.attemptId != null) retainedAttempts.set(String(batch.attemptId), batch)
  }

  const attemptTasks = []
  if (typeof readAttemptResult === 'function') {
    for (const batch of resourceBatches) {
      if (batch.error || batch.source !== 'quizzes') continue
      for (const quiz of batch.rows) {
        if (quiz.studentStatus === 'SUBMITTED' && quiz.attemptId != null) {
          attemptTasks.push({
            key: `attempt:${quiz.attemptId}`,
            attemptId: quiz.attemptId,
            classId: batch.classId,
            className: batch.className,
            title: quiz.title,
          })
        }
      }
    }
  }

  const attemptBatches = new Array(attemptTasks.length)
  const pendingAttempts = []
  attemptTasks.forEach((task, index) => {
    const kept = retainedAttempts.get(String(task.attemptId))
    if (kept) attemptBatches[index] = kept
    else pendingAttempts.push(index)
  })

  await runBoundedPool(pendingAttempts, async (index) => {
    const task = attemptTasks[index]
    try {
      const data = await readAttemptResult(task.attemptId, signal)
      if (signal?.aborted) throw Object.assign(new Error('Attempt result cancelled'), { name: 'AbortError' })
      attemptBatches[index] = { ...task, submitTime: data?.submitTime ?? null, score: data?.score ?? null }
    } catch (error) {
      if (signal?.aborted) throw error
      if (error?.status === 403) forbiddenClassIds.add(task.classId)
      attemptBatches[index] = { ...task, error }
    }
  }, signal)

  if (signal?.aborted) throw Object.assign(new Error('Results request cancelled'), { name: 'AbortError' })

  const attemptMap = {}
  for (const batch of attemptBatches) {
    if (batch && !batch.error) attemptMap[String(batch.attemptId)] = batch
  }

  const items = buildStudentResults(resourceBatches, attemptMap)
  const failures = [
    ...resourceBatches.filter((batch) => batch.error).map((batch) => ({
      key: batch.key,
      label: `${batch.className} — ${batch.source === 'quizzes' ? 'Quizzes' : 'Assignments'}`,
      error: batch.error,
    })),
    ...attemptBatches.filter((batch) => batch && batch.error).map((batch) => ({
      key: batch.key,
      label: `${batch.className} — ${batch.title}`,
      error: batch.error,
    })),
  ]

  return {
    resourceBatches,
    attemptBatches: attemptBatches.filter(Boolean),
    items,
    failures,
    forbiddenClassIds: [...forbiddenClassIds],
  }
}

export function buildStudentResults(resourceBatches, attemptMap = {}) {
  const rows = []
  for (const batch of resourceBatches || []) {
    if (!batch || batch.error || !Array.isArray(batch.rows)) continue
    const classId = positiveId(batch.classId)

    if (batch.source === 'quizzes') {
      for (const quiz of batch.rows) {
        if (quiz.studentStatus !== 'SUBMITTED') continue
        const id = positiveId(quiz.id)
        const attemptInfo = quiz.attemptId != null ? attemptMap[String(quiz.attemptId)] : null
        const rawScore = quiz.score !== null && quiz.score !== undefined ? quiz.score : attemptInfo?.score ?? null
        const numericScore = rawScore === null || rawScore === undefined ? null : Number(rawScore)
        rows.push({
          key: `quiz:${id}`,
          id: `quiz-${id}`,
          itemId: quiz.id,
          type: 'Quiz',
          title: quiz.title,
          classId: batch.classId,
          className: batch.className,
          submittedAt: attemptInfo?.submitTime ?? quiz.submitTime ?? null,
          score: formatStatScore(numericScore),
          numericScore: Number.isFinite(numericScore) ? numericScore : null,
          isAwaitingGrade: false,
          targetPath: `/classes/${classId}/quizzes?quizId=${id}`,
        })
      }
    } else if (batch.source === 'assignments') {
      for (const assignment of batch.rows) {
        const own = assignment.ownSubmission
        if (!own) continue
        const id = positiveId(assignment.id)
        const hasScore = own.score !== null && own.score !== undefined
        const numericScore = hasScore ? Number(own.score) : null
        const isAwaitingGrade = !hasScore
        rows.push({
          key: `assignment:${id}`,
          id: `assignment-${id}`,
          itemId: assignment.id,
          type: 'Assignment',
          title: assignment.title,
          classId: batch.classId,
          className: batch.className,
          submittedAt: own.submittedAt ?? null,
          score: isAwaitingGrade ? null : formatStatScore(numericScore),
          numericScore: Number.isFinite(numericScore) ? numericScore : null,
          isAwaitingGrade,
          targetPath: `/classes/${classId}/assignments?assignmentId=${id}`,
        })
      }
    }
  }

  return rows.sort((a, b) => {
    if (a.submittedAt && b.submittedAt) {
      const diff = streamTimestamp(b.submittedAt) - streamTimestamp(a.submittedAt)
      if (diff !== 0n) return diff > 0n ? 1 : -1
    } else if (a.submittedAt || b.submittedAt) {
      return a.submittedAt ? -1 : 1
    }
    const classDiff = Number(a.classId) - Number(b.classId)
    if (classDiff !== 0) return classDiff
    if (a.type !== b.type) return TYPE_ORDER[a.type] - TYPE_ORDER[b.type]
    return Number(b.itemId) - Number(a.itemId)
  })
}

function validateProgressStats(progress) {
  const stats = progress?.stats
  if (!stats || typeof stats !== 'object') {
    throw new Error('Progress response is missing server stats.')
  }
  if (!Number.isInteger(stats.eligible) || !Number.isInteger(stats.completed)) {
    throw new Error('Progress stats are malformed.')
  }
  return stats
}

export async function collectTeacherResults(
  classes,
  { readResource, readProgress },
  { signal, previous = null } = {},
) {
  if (!Array.isArray(classes) || classes.length === 0 || signal?.aborted) {
    return { resourceBatches: [], progressBatches: [], items: [], failures: [], forbiddenClassIds: [] }
  }

  const resourceBatches = await collectClassResources(classes, readResource, {
    signal,
    previousResourceBatches: previous?.resourceBatches || [],
  })

  const forbiddenClassIds = new Set(
    resourceBatches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId),
  )

  const retainedProgress = new Map()
  for (const batch of previous?.progressBatches || []) {
    if (batch && !batch.error && batch.key) retainedProgress.set(batch.key, batch)
  }

  const progressTasks = []
  for (const batch of resourceBatches) {
    if (batch.error || !Array.isArray(batch.rows)) continue
    const progressType = batch.source === 'quizzes' ? 'quiz' : 'assignment'
    const typeLabel = batch.source === 'quizzes' ? 'Quiz' : 'Assignment'
    for (const item of batch.rows) {
      if (item.status !== 'PUBLISHED') continue
      const itemId = positiveId(item.id)
      const classId = positiveId(batch.classId)
      progressTasks.push({
        key: `${classId}:${progressType}:${itemId}`,
        classId: batch.classId,
        className: batch.className,
        progressType,
        type: typeLabel,
        id: item.id,
        title: item.title,
        deadline: item.deadline ?? null,
        targetPath: `/classes/${classId}/progress?type=${progressType}&id=${itemId}`,
      })
    }
  }

  const progressBatches = new Array(progressTasks.length)
  const pendingProgress = []
  progressTasks.forEach((task, index) => {
    const kept = retainedProgress.get(task.key)
    if (kept) progressBatches[index] = { ...kept, className: task.className, title: task.title, deadline: task.deadline }
    else pendingProgress.push(index)
  })

  await runBoundedPool(pendingProgress, async (index) => {
    const task = progressTasks[index]
    try {
      const response = await readProgress(task.classId, task.progressType, task.id, signal)
      if (signal?.aborted) throw Object.assign(new Error('Progress request cancelled'), { name: 'AbortError' })
      const stats = validateProgressStats(response)
      progressBatches[index] = { ...task, stats }
    } catch (error) {
      if (signal?.aborted) throw error
      if (error?.status === 403) forbiddenClassIds.add(task.classId)
      progressBatches[index] = { ...task, error }
    }
  }, signal)

  if (signal?.aborted) throw Object.assign(new Error('Results request cancelled'), { name: 'AbortError' })

  const cleanProgressBatches = progressBatches.filter(Boolean)
  const items = buildTeacherResults(cleanProgressBatches)
  const failures = [
    ...resourceBatches.filter((batch) => batch.error).map((batch) => ({
      key: batch.key,
      label: `${batch.className} — ${batch.source === 'quizzes' ? 'Quizzes' : 'Assignments'}`,
      error: batch.error,
    })),
    ...cleanProgressBatches.filter((batch) => batch.error).map((batch) => ({
      key: batch.key,
      label: `${batch.className} — ${batch.title}`,
      error: batch.error,
    })),
  ]

  return {
    resourceBatches,
    progressBatches: cleanProgressBatches,
    items,
    failures,
    forbiddenClassIds: [...forbiddenClassIds],
  }
}

export function buildTeacherResults(progressBatches) {
  const rows = []
  for (const batch of progressBatches || []) {
    if (!batch || batch.error || !batch.stats) continue
    const stats = validateProgressStats({ stats: batch.stats })
    const rawAvg = stats.average
    const numericAverage = rawAvg === null || rawAvg === undefined ? null : Number(rawAvg)
    rows.push({
      key: batch.key,
      id: batch.id,
      type: batch.type,
      title: batch.title,
      classId: batch.classId,
      className: batch.className,
      completed: stats.completed,
      eligible: stats.eligible,
      submitted: stats.submitted ?? null,
      graded: stats.graded ?? null,
      average: formatStatScore(rawAvg),
      numericAverage: Number.isFinite(numericAverage) ? numericAverage : null,
      deadline: batch.deadline ?? null,
      targetPath: batch.targetPath,
    })
  }

  return rows.sort((a, b) => {
    if (a.deadline && b.deadline) {
      const diff = streamTimestamp(b.deadline) - streamTimestamp(a.deadline)
      if (diff !== 0n) return diff > 0n ? 1 : -1
    } else if (a.deadline || b.deadline) {
      return a.deadline ? -1 : 1
    }
    const classDiff = Number(a.classId) - Number(b.classId)
    if (classDiff !== 0) return classDiff
    if (a.type !== b.type) return TYPE_ORDER[a.type] - TYPE_ORDER[b.type]
    return Number(b.id) - Number(a.id)
  })
}
