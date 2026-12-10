// Preserve server status, eligibility and nullable scores; never derive them from the client clock.
export function compareResources(a, b) {
  const deadline = (item) => item.deadline ? Date.parse(item.deadline) : Infinity
  return (deadline(a) - deadline(b) || 0) || Number(a.classId) - Number(b.classId) || Number(b.id) - Number(a.id)
}

export function resourceTarget(kind, item) {
  if (!['quizzes', 'assignments'].includes(kind) || !/^\d+$/.test(String(item.classId)) || !/^\d+$/.test(String(item.id))) throw new Error('Invalid resource target')
  return `/classes/${item.classId}/${kind}?${kind === 'quizzes' ? 'quizId' : 'assignmentId'}=${item.id}`
}

export function statusLabel(item, role) {
  const value = role === 'TEACHER' ? item.status : item.studentStatus
  return value == null ? 'Not required' : String(value).toLowerCase().replaceAll('_', ' ').replace(/\b\w/g, (c) => c.toUpperCase())
}

export function resourceScore(kind, item) {
  return kind === 'assignments' ? item.ownSubmission?.score ?? null : item.score ?? null
}

export function mergeResourceBatches(previous, incoming, requestedClasses) {
  const ids = new Set(requestedClasses.map((cls) => cls.id))
  return [...previous.filter((batch) => !ids.has(batch.classId)), ...incoming]
}

export async function collectResources(classes, read, signal) {
  const batches = new Array(classes.length)
  let cursor = 0
  async function worker() {
    while (cursor < classes.length && !signal?.aborted) {
      const index = cursor++
      const cls = classes[index]
      try {
        const data = await read(cls.id, signal)
        if (!Array.isArray(data) || data.some((item) => String(item.classId) !== String(cls.id))) throw new Error('Invalid class resource response')
        batches[index] = { classId: cls.id, items: data.map((item) => ({ ...item, className: cls.name })) }
      } catch (error) {
        if (signal?.aborted) throw error
        batches[index] = { classId: cls.id, className: cls.name, error }
      }
    }
  }
  await Promise.all(Array.from({ length: Math.min(4, classes.length) }, worker))
  return batches.filter(Boolean)
}
