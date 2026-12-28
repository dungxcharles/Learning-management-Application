import api from '../api/axios.js'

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

  async deleteAssignment(asId) {
    await api.delete(`/assignments/${asId}`)
  },
}

