import { mockDb } from '../mock/db.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

/**
 * buildClassEvents — FE-PL-04, FE-PL-09, FE-PL-10
 * Builds a normalized, chronological stream of published events for a given class:
 * Documents, Published Quizzes, and Published Assignments.
 */
export function buildClassEvents(db, classId) {
  const cls = (db.classes || []).find((c) => c.id === classId)
  const teacher = (db.users || []).find((u) => u.username === cls?.teacherId)
  const authorName = teacher?.displayName || 'Teacher'
  const events = []

  // 1. Documents
  const docs = (db.documents || []).filter((d) => d.classId === classId)
  docs.forEach((d) => {
    events.push({
      id: d.id,
      type: 'document',
      title: d.title,
      authorName,
      postedAt: d.uploadedAt,
      fileName: d.originalFilename || d.filename,
      classId,
      targetPath: `/classes/${classId}/documents`,
    })
  })

  // 2. Published Quizzes
  const quizzes = (db.quizzes || []).filter(
    (q) => q.classId === classId && q.status === 'PUBLISHED'
  )
  quizzes.forEach((q) => {
    events.push({
      id: q.id,
      type: 'quiz',
      title: q.title,
      authorName,
      postedAt: q.publishedAt || q.deadline,
      dueAt: q.deadline,
      classId,
      targetPath: `/classes/${classId}/quizzes`,
    })
  })

  // 3. Published Assignments
  const assignments = (db.assignments || []).filter(
    (a) => a.classId === classId && a.status === 'PUBLISHED'
  )
  assignments.forEach((a) => {
    events.push({
      id: a.id,
      type: 'assignment',
      title: a.title,
      authorName,
      postedAt: a.publishedAt || a.deadline,
      dueAt: a.deadline,
      classId,
      targetPath: `/classes/${classId}/assignments`,
    })
  })

  // Sort descending: newest on top
  return events.sort((a, b) => new Date(b.postedAt) - new Date(a.postedAt))
}

export const streamService = {
  async getClassStream(classId) {
    await delay()
    const db = mockDb.get()
    return buildClassEvents(db, classId)
  },
}
