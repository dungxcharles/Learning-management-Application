import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

function generateJoinCode() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let code = ''
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return code
}

export const classService = {
  async getClasses() {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser) {
      const err = new Error('Unauthorized')
      err.status = 401
      throw err
    }

    const db = mockDb.get()
    if (currentUser.role === 'TEACHER') {
      return db.classes
        .filter((c) => c.teacherId === currentUser.username)
        .map((c) => ({
          ...c,
          memberCount: c.members.length,
        }))
    } else {
      return db.classes
        .filter((c) => c.members.some((m) => m.username === currentUser.username))
        .map((c) => ({
          ...c,
          memberCount: c.members.length,
        }))
    }
  },

  async getClassById(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser) {
      const err = new Error('Unauthorized')
      err.status = 401
      throw err
    }

    const db = mockDb.get()
    const found = db.classes.find((c) => c.id === classId)
    if (!found) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }

    const isTeacher = found.teacherId === currentUser.username
    const isMember = found.members.some((m) => m.username === currentUser.username)

    if (!isTeacher && !isMember) {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    return {
      ...found,
      isTeacher,
      memberCount: found.members.length,
    }
  },

  async createClass({ name, description }) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    if (!name || !name.trim()) {
      const err = new Error('Class name is required.')
      err.status = 400
      throw err
    }

    const db = mockDb.get()
    let code = generateJoinCode()
    while (db.classes.some((c) => c.code === code)) {
      code = generateJoinCode()
    }

    const newClass = {
      id: `cls-${Date.now()}`,
      name: name.trim(),
      description: description?.trim() || '',
      code,
      teacherId: currentUser.username,
      createdAt: new Date().toISOString(),
      members: [],
    }

    db.classes.push(newClass)
    return { ...newClass, memberCount: 0, isTeacher: true }
  },

  async updateClass(classId, { name, description }) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const found = db.classes.find((c) => c.id === classId)
    if (!found) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }
    if (found.teacherId !== currentUser?.username) {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    if (!name || !name.trim()) {
      const err = new Error('Class name is required.')
      err.status = 400
      throw err
    }

    found.name = name.trim()
    found.description = description?.trim() || ''

    return { ...found, memberCount: found.members.length, isTeacher: true }
  },

  async joinClass(rawCode) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'STUDENT') {
      const err = new Error('Forbidden: Only students can join classes.')
      err.status = 403
      throw err
    }

    const normalizedCode = (rawCode || '').trim().toUpperCase()
    const db = mockDb.get()
    const found = db.classes.find((c) => c.code === normalizedCode)

    if (!found) {
      const err = new Error('Invalid join code. Please check and try again.')
      err.status = 400
      err.code = 'INVALID_JOIN_CODE'
      throw err
    }

    if (found.members.some((m) => m.username === currentUser.username)) {
      const err = new Error('You are already a member of this class.')
      err.status = 409
      err.code = 'ALREADY_JOINED'
      throw err
    }

    found.members.push({
      username: currentUser.username,
      displayName: currentUser.displayName,
      joinedAt: new Date().toISOString(),
    })

    return { ...found, memberCount: found.members.length, isTeacher: false }
  },

  async deleteClass(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const idx = db.classes.findIndex((c) => c.id === classId)
    if (idx === -1) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }
    const cls = db.classes[idx]
    if (cls.teacherId !== currentUser?.username) {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    // Business rule: Class can only be deleted if completely empty
    const hasMembers = cls.members.length > 0
    const hasDocs = db.documents.some((d) => d.classId === classId)
    const hasQuizzes = db.quizzes.some((q) => q.classId === classId)
    const hasAssignments = db.assignments.some((a) => a.classId === classId)

    if (hasMembers || hasDocs || hasQuizzes || hasAssignments) {
      const err = new Error(
        'Cannot delete class: Class still contains members, documents, quizzes or assignments. Delete content first.'
      )
      err.status = 409
      err.code = 'CLASS_NOT_EMPTY'
      throw err
    }

    db.classes.splice(idx, 1)
    return { success: true }
  },

  async getMembers(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const cls = db.classes.find((c) => c.id === classId)
    if (!cls) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }
    if (cls.teacherId !== currentUser?.username) {
      const err = new Error('Forbidden: Only the teacher can view member roster.')
      err.status = 403
      throw err
    }
    return cls.members
  },

  async removeMember(classId, memberUsername) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const cls = db.classes.find((c) => c.id === classId)
    if (!cls || cls.teacherId !== currentUser?.username) {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    // Check if student has quiz attempts or assignment submissions in this class
    const classQuizIds = db.quizzes.filter((q) => q.classId === classId).map((q) => q.id)
    const hasQuizAttempt = db.quizAttempts.some(
      (att) => att.username === memberUsername && classQuizIds.includes(att.quizId)
    )

    const classAssignmentIds = db.assignments.filter((a) => a.classId === classId).map((a) => a.id)
    const hasAssignmentSub = db.assignmentSubmissions.some(
      (sub) => sub.username === memberUsername && classAssignmentIds.includes(sub.assignmentId)
    )

    if (hasQuizAttempt || hasAssignmentSub) {
      const err = new Error(
        'Cannot remove student: Student has already started quizzes or submitted assignments in this class.'
      )
      err.status = 409
      err.code = 'STUDENT_HAS_ACTIVITY'
      throw err
    }

    cls.members = cls.members.filter((m) => m.username !== memberUsername)
    return { success: true }
  },

  async leaveClass(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'STUDENT') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const cls = db.classes.find((c) => c.id === classId)
    if (!cls) {
      const err = new Error('Class not found')
      err.status = 404
      throw err
    }

    const classQuizIds = db.quizzes.filter((q) => q.classId === classId).map((q) => q.id)
    const hasQuizAttempt = db.quizAttempts.some(
      (att) => att.username === currentUser.username && classQuizIds.includes(att.quizId)
    )

    const classAssignmentIds = db.assignments.filter((a) => a.classId === classId).map((a) => a.id)
    const hasAssignmentSub = db.assignmentSubmissions.some(
      (sub) => sub.username === currentUser.username && classAssignmentIds.includes(sub.assignmentId)
    )

    if (hasQuizAttempt || hasAssignmentSub) {
      const err = new Error(
        'Cannot leave class: You have active quiz attempts or assignment submissions in this class.'
      )
      err.status = 409
      err.code = 'STUDENT_HAS_ACTIVITY'
      throw err
    }

    cls.members = cls.members.filter((m) => m.username !== currentUser.username)
    return { success: true }
  },
}

