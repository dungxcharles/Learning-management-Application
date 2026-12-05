import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'
import api from '../api/axios.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

const ALLOWED_EXTS = ['pdf', 'docx']
const MAX_BYTES = 10 * 1024 * 1024 // 10 MB

function getFileExtension(filename) {
  return filename?.slice(((filename.lastIndexOf('.') - 1) >>> 0) + 2).toLowerCase() || ''
}

export const assignmentService = {
  async listAssignments(classId) {
    const response = await api.get(`/classes/${classId}/assignments`)
    return response.data.map((item) => ({ ...item, attachmentFilename: item.attachmentOriginalName }))
  },

  async readAssignment(id) {
    const response = await api.get(`/assignments/${id}`)
    const item = response.data
    return { ...item, attachmentFilename: item.attachmentOriginalName, studentSubmission: item.ownSubmission && {
      id: item.ownSubmission.id, filename: item.ownSubmission.originalFileName, submittedAt: item.ownSubmission.submittedAt,
      grade: item.ownSubmission.score, feedback: item.ownSubmission.feedback,
    } }
  },

  async submitAssignmentFile(id, file) {
    const form = new FormData()
    const ext = getFileExtension(file.name)
    const mime = ext === 'pdf' ? 'application/pdf' : 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
    form.append('file', file.type === mime ? file : new File([file], file.name, { type: mime }))
    return (await api.post(`/assignments/${id}/submission`, form)).data
  },

  async downloadOwnSubmission(submission) {
    const response = await api.get(`/submissions/${submission.id}/download`, { responseType: 'blob' })
    const url = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = url
    anchor.download = submission.filename
    document.body.appendChild(anchor)
    anchor.click()
    anchor.remove()
    setTimeout(() => URL.revokeObjectURL(url), 10000)
    return response.headers['x-submission-file-version']
  },

  async listTeacherSubmissions(id) {
    return (await api.get(`/assignments/${id}/submissions`)).data
  },

  async downloadTeacherSubmission(submission) {
    const version = await this.downloadOwnSubmission({ id: submission.submissionId, filename: submission.filename })
    if (!version) throw new Error('Missing submission file version')
    return version
  },

  async gradeCurrentSubmission(id, fileVersion, score, feedback) {
    return (await api.put(`/submissions/${id}/grade`, { fileVersion, score, feedback })).data
  },

  async saveDraft(id, data, file, removeAttachment = false) {
    const form = new FormData()
    form.append('title', data.title)
    form.append('instructions', data.instructions ?? '')
    if (data.deadline) form.append('deadline', data.deadline)
    if (file) {
      const ext = getFileExtension(file.name)
      const mime = ext === 'pdf' ? 'application/pdf' : 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
      form.append('file', file.type === mime ? file : new File([file], file.name, { type: mime }))
    }
    if (removeAttachment) form.append('removeAttachment', 'true')
    return (await api.put(`/assignments/${id}`, form)).data
  },

  async publishDraft(id) {
    return (await api.post(`/assignments/${id}/publish`)).data
  },

  async downloadAssignmentAttachment(assignment) {
    const response = await api.get(`/assignments/${assignment.id}/attachment/download`, { responseType: 'blob' })
    const url = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = url
    anchor.download = assignment.attachmentFilename
    document.body.appendChild(anchor)
    anchor.click()
    anchor.remove()
    setTimeout(() => URL.revokeObjectURL(url), 10000)
  },

  async listDrafts(classId) {
    const response = await api.get(`/classes/${classId}/assignments`)
    return response.data.map((assignment) => ({ ...assignment, attachmentFilename: assignment.attachmentOriginalName }))
  },

  async getDraft(assignmentId) {
    const response = await api.get(`/assignments/${assignmentId}`)
    return { ...response.data, attachmentFilename: response.data.attachmentOriginalName }
  },

  async createDraft(classId, data, file) {
    const form = new FormData()
    form.append('title', data.title)
    if (data.instructions) form.append('instructions', data.instructions)
    if (data.deadline) form.append('deadline', data.deadline)
    if (file) {
      const ext = getFileExtension(file.name)
      const mime = ext === 'pdf' ? 'application/pdf' : 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
      form.append('file', file.type === mime ? file : new File([file], file.name, { type: mime }))
    }
    const response = await api.post(`/classes/${classId}/assignments`, form)
    return response.data
  },

  async getAssignments(classId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser) {
      const err = new Error('Unauthorized')
      err.status = 401
      throw err
    }

    const db = mockDb.get()
    const isTeacher = currentUser.role === 'TEACHER'

    if (isTeacher) {
      return db.assignments
        .filter((a) => a.classId === classId)
        .map((a) => {
          const subs = db.assignmentSubmissions.filter((s) => s.assignmentId === a.id)
          const graded = subs.filter((s) => s.grade !== null).length
          return {
            ...a,
            submissionCount: subs.length,
            gradedCount: graded,
            isLocked: subs.length > 0,
          }
        })
    } else {
      // Student: only PUBLISHED assignments
      const now = new Date()
      return db.assignments
        .filter((a) => a.classId === classId && a.status === 'PUBLISHED')
        .map((a) => {
          const sub = db.assignmentSubmissions.find(
            (s) => s.assignmentId === a.id && s.username === currentUser.username
          )
          let studentStatus = 'NOT_SUBMITTED'
          if (sub) {
            studentStatus = sub.grade !== null ? 'GRADED' : 'SUBMITTED'
          } else if (new Date(a.deadline) < now) {
            studentStatus = 'MISSING'
          }
          return {
            ...a,
            studentStatus,
            submission: sub || null,
          }
        })
    }
  },

  async getAssignmentById(assignmentId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === assignmentId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    const subs = db.assignmentSubmissions.filter((s) => s.assignmentId === assignmentId)
    const gradedCount = subs.filter((s) => s.grade !== null).length
    const mySub = db.assignmentSubmissions.find(
      (s) => s.assignmentId === assignmentId && s.username === currentUser?.username
    )

    return {
      ...assignment,
      submissionCount: subs.length,
      gradedCount,
      isLocked: subs.length > 0,
      hasGraded: gradedCount > 0,
      mySubmission: mySub || null,
    }
  },

  async createAssignment(classId, data, file) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    if (!data.title || !data.title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    let attachment = { filename: null, type: null, sizeBytes: null }
    if (file) {
      const ext = getFileExtension(file.name)
      if (!ALLOWED_EXTS.includes(ext)) {
        const err = new Error('Supported formats: PDF, DOCX.')
        err.status = 400
        throw err
      }
      if (file.size > MAX_BYTES) {
        const err = new Error('File size must not exceed 10 MB.')
        err.status = 400
        throw err
      }
      attachment = {
        filename: file.name,
        type: ext,
        sizeBytes: file.size,
      }
    }

    const db = mockDb.get()
    const newAs = {
      id: `as-${Date.now()}`,
      classId,
      title: data.title.trim(),
      instructions: data.instructions?.trim() || '',
      status: 'DRAFT',
      deadline: data.deadline || new Date(Date.now() + 7 * 24 * 3600 * 1000).toISOString(),
      attachmentFilename: attachment.filename,
      attachmentType: attachment.type,
      attachmentSizeBytes: attachment.sizeBytes,
    }

    db.assignments.push(newAs)
    return newAs
  },

  async updateAssignment(asId, data, file) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    const subs = db.assignmentSubmissions.filter((s) => s.assignmentId === asId)
    const isLocked = subs.length > 0
    const hasGraded = subs.some((s) => s.grade !== null)

    if (isLocked) {
      // AS-09 rule: cannot modify instructions or attachment file; cannot shorten deadline;
      // extend deadline is only allowed if no submissions have been graded yet
      if (data.title) assignment.title = data.title.trim()
      if (data.deadline) {
        if (new Date(data.deadline) < new Date(assignment.deadline)) {
          const err = new Error('Cannot shorten deadline after students have submitted.')
          err.status = 400
          throw err
        }
        if (hasGraded) {
          const err = new Error('Cannot extend deadline after submissions have been graded.')
          err.status = 400
          throw err
        }
        assignment.deadline = data.deadline
      }
      return assignment
    }

    // Unlocked: full edit
    if (!data.title || !data.title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    assignment.title = data.title.trim()
    assignment.instructions = data.instructions?.trim() || ''
    assignment.deadline = data.deadline

    if (file) {
      const ext = getFileExtension(file.name)
      if (!ALLOWED_EXTS.includes(ext)) {
        const err = new Error('Supported formats: PDF, DOCX.')
        err.status = 400
        throw err
      }
      if (file.size > MAX_BYTES) {
        const err = new Error('File size must not exceed 10 MB.')
        err.status = 400
        throw err
      }
      assignment.attachmentFilename = file.name
      assignment.attachmentType = ext
      assignment.attachmentSizeBytes = file.size
    }

    return assignment
  },

  async publishAssignment(asId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    if (!assignment.title || !assignment.title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    if (!assignment.instructions || !assignment.instructions.trim()) {
      const err = new Error('Instructions are required to publish.')
      err.status = 400
      throw err
    }

    if (!assignment.deadline || new Date(assignment.deadline) <= new Date()) {
      const err = new Error('Deadline must be in the future to publish.')
      err.status = 400
      throw err
    }

    assignment.status = 'PUBLISHED'
    assignment.publishedAt = new Date().toISOString()
    return assignment
  },

  async deleteAssignment(asId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const subs = db.assignmentSubmissions.filter((s) => s.assignmentId === asId)
    if (subs.length > 0) {
      const err = new Error('Cannot delete assignment: Submissions have already been received.')
      err.status = 409
      err.code = 'ASSIGNMENT_HAS_SUBMISSIONS'
      throw err
    }

    const idx = db.assignments.findIndex((a) => a.id === asId)
    if (idx === -1) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    db.assignments.splice(idx, 1)
    return { success: true }
  },

  async getSubmissions(asId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    const cls = db.classes.find((c) => c.id === assignment.classId)
    const members = cls ? cls.members : []
    const now = new Date()
    const isPastDeadline = new Date(assignment.deadline) < now

    return members.map((member) => {
      const sub = db.assignmentSubmissions.find(
        (s) => s.assignmentId === asId && s.username === member.username
      )

      let status = 'NOT_SUBMITTED'
      if (sub) {
        status = sub.grade !== null ? 'GRADED' : 'SUBMITTED'
      } else if (isPastDeadline) {
        status = 'MISSING'
      }

      return {
        username: member.username,
        displayName: member.displayName,
        joinedAt: member.joinedAt,
        status,
        submissionId: sub?.id || null,
        filename: sub?.filename || null,
        fileType: sub?.fileType || null,
        fileSizeBytes: sub?.fileSizeBytes || null,
        submittedAt: sub?.submittedAt || null,
        grade: sub?.grade ?? null,
        feedback: sub?.feedback ?? null,
      }
    })
  },

  async submitAssignment(asId, file) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'STUDENT') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment || assignment.status !== 'PUBLISHED') {
      const err = new Error('Assignment not available')
      err.status = 404
      throw err
    }

    // Check deadline
    if (new Date(assignment.deadline) < new Date()) {
      const err = new Error('The deadline for this assignment has passed.')
      err.status = 409
      err.code = 'DEADLINE_EXCEEDED'
      throw err
    }

    if (!file) {
      const err = new Error('Please select a file to submit.')
      err.status = 400
      throw err
    }

    const ext = getFileExtension(file.name)
    if (!ALLOWED_EXTS.includes(ext)) {
      const err = new Error('Supported formats: PDF, DOCX.')
      err.status = 400
      throw err
    }

    if (file.size > MAX_BYTES) {
      const err = new Error('File size must not exceed 10 MB.')
      err.status = 400
      throw err
    }

    let sub = db.assignmentSubmissions.find(
      (s) => s.assignmentId === asId && s.username === currentUser.username
    )

    if (sub) {
      // Overwrite previous submission
      sub.filename = file.name
      sub.fileType = ext
      sub.fileSizeBytes = file.size
      sub.submittedAt = new Date().toISOString()
    } else {
      sub = {
        id: `sub-${Date.now()}`,
        assignmentId: asId,
        username: currentUser.username,
        filename: file.name,
        fileType: ext,
        fileSizeBytes: file.size,
        submittedAt: new Date().toISOString(),
        grade: null,
        feedback: null,
        gradedAt: null,
      }
      db.assignmentSubmissions.push(sub)
    }

    return sub
  },

  async gradeSubmission(asId, username, { grade, feedback }) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    // Spec AS-06 rule: Grading is locked before deadline!
    if (new Date(assignment.deadline) > new Date()) {
      const err = new Error('Grading opens after the assignment deadline has passed.')
      err.status = 400
      err.code = 'GRADING_LOCKED_BEFORE_DEADLINE'
      throw err
    }

    const numGrade = Number(grade)
    if (isNaN(numGrade) || numGrade < 0 || numGrade > 10) {
      const err = new Error('Grade must be a number between 0.00 and 10.00.')
      err.status = 400
      throw err
    }

    // Check up to 2 decimal places
    const decimalPlaces = (grade.toString().split('.')[1] || '').length
    if (decimalPlaces > 2) {
      const err = new Error('Grade can have at most 2 decimal places.')
      err.status = 400
      throw err
    }

    let sub = db.assignmentSubmissions.find(
      (s) => s.assignmentId === asId && s.username === username
    )

    if (!sub) {
      // If student never submitted, teacher can grade missing submission as 0.00
      sub = {
        id: `sub-${Date.now()}`,
        assignmentId: asId,
        username,
        filename: 'Missing',
        fileType: '',
        fileSizeBytes: 0,
        submittedAt: null,
        grade: Number(numGrade.toFixed(2)),
        feedback: feedback?.trim() || '',
        gradedAt: new Date().toISOString(),
      }
      db.assignmentSubmissions.push(sub)
    } else {
      sub.grade = Number(numGrade.toFixed(2))
      sub.feedback = feedback?.trim() || ''
      sub.gradedAt = new Date().toISOString()
    }

    return sub
  },

  async gradeSubmissions(asId, entries = []) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const assignment = db.assignments.find((a) => a.id === asId)
    if (!assignment) {
      const err = new Error('Assignment not found')
      err.status = 404
      throw err
    }

    // Spec AS-06 rule: Grading is locked before deadline!
    if (new Date(assignment.deadline) > new Date()) {
      const err = new Error('Grading opens after the assignment deadline has passed.')
      err.status = 400
      err.code = 'GRADING_LOCKED_BEFORE_DEADLINE'
      throw err
    }

    // Validate ALL entries atomically before applying any mutations
    const validated = []
    for (const entry of entries) {
      const { username, grade, feedback } = entry
      const numGrade = Number(grade)
      if (isNaN(numGrade) || numGrade < 0 || numGrade > 10) {
        const err = new Error(`Grade for ${username} must be a number between 0.00 and 10.00.`)
        err.status = 400
        err.username = username
        throw err
      }

      const decimalPlaces = (grade.toString().split('.')[1] || '').length
      if (decimalPlaces > 2) {
        const err = new Error(`Grade for ${username} can have at most 2 decimal places.`)
        err.status = 400
        err.username = username
        throw err
      }

      validated.push({
        username,
        grade: Number(numGrade.toFixed(2)),
        feedback: feedback?.trim() || '',
      })
    }

    // Apply all updates
    const now = new Date().toISOString()
    const results = []

    for (const v of validated) {
      let sub = db.assignmentSubmissions.find(
        (s) => s.assignmentId === asId && s.username === v.username
      )

      if (!sub) {
        sub = {
          id: `sub-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
          assignmentId: asId,
          username: v.username,
          filename: 'Missing',
          fileType: '',
          fileSizeBytes: 0,
          submittedAt: null,
          grade: v.grade,
          feedback: v.feedback,
          gradedAt: now,
        }
        db.assignmentSubmissions.push(sub)
      } else {
        sub.grade = v.grade
        sub.feedback = v.feedback
        sub.gradedAt = now
      }
      results.push(sub)
    }

    return results
  },

  downloadSubmission(sub) {
    const content = `Mock submission file for ${sub.filename}`
    const blob = new Blob([content], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = sub.filename || 'submission.pdf'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  },
}

