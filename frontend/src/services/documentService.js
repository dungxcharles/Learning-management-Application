import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'

function delay(ms = 350) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

const ALLOWED_EXTS = ['pdf', 'docx', 'txt']
const MAX_BYTES = 10 * 1024 * 1024 // 10 MB

function getFileExtension(filename) {
  return filename?.slice(((filename.lastIndexOf('.') - 1) >>> 0) + 2).toLowerCase() || ''
}

export const documentService = {
  async getDocuments(classId) {
    await delay()
    const db = mockDb.get()
    return db.documents
      .filter((d) => d.classId === classId)
      .sort((a, b) => new Date(b.uploadedAt) - new Date(a.uploadedAt))
  },

  async uploadDocument(classId, { title, description, file }) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    if (!title || !title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    if (!file) {
      const err = new Error('Please select a file to upload.')
      err.status = 400
      throw err
    }

    const ext = getFileExtension(file.name)
    if (!ALLOWED_EXTS.includes(ext)) {
      const err = new Error('Only PDF, DOCX, and TXT files are supported.')
      err.status = 400
      throw err
    }

    if (file.size > MAX_BYTES) {
      const err = new Error('File size must not exceed 10 MB.')
      err.status = 400
      throw err
    }

    const db = mockDb.get()
    const newDoc = {
      id: `doc-${Date.now()}`,
      classId,
      title: title.trim(),
      description: description?.trim() || '',
      originalFilename: file.name,
      fileType: ext,
      fileSizeBytes: file.size,
      uploadedAt: new Date().toISOString(),
    }

    db.documents.unshift(newDoc)
    return newDoc
  },

  async updateDocument(docId, { title, description, file }) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    if (!title || !title.trim()) {
      const err = new Error('Title is required.')
      err.status = 400
      throw err
    }

    const db = mockDb.get()
    const doc = db.documents.find((d) => d.id === docId)
    if (!doc) {
      const err = new Error('Document not found')
      err.status = 404
      throw err
    }

    if (file) {
      const ext = getFileExtension(file.name)
      if (!ALLOWED_EXTS.includes(ext)) {
        const err = new Error('Only PDF, DOCX, and TXT files are supported.')
        err.status = 400
        throw err
      }
      if (file.size > MAX_BYTES) {
        const err = new Error('File size must not exceed 10 MB.')
        err.status = 400
        throw err
      }
      doc.originalFilename = file.name
      doc.fileType = ext
      doc.fileSizeBytes = file.size
    }

    doc.title = title.trim()
    doc.description = description?.trim() || ''

    return doc
  },

  async deleteDocument(docId) {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser || currentUser.role !== 'TEACHER') {
      const err = new Error('Forbidden')
      err.status = 403
      throw err
    }

    const db = mockDb.get()
    const idx = db.documents.findIndex((d) => d.id === docId)
    if (idx === -1) {
      const err = new Error('Document not found')
      err.status = 404
      throw err
    }

    db.documents.splice(idx, 1)
    return { success: true }
  },

  downloadDocument(doc) {
    // Generate a mock blob with filename
    const content = `Mock file content for ${doc.originalFilename || doc.title}`
    const blob = new Blob([content], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = doc.originalFilename || `${doc.title}.${doc.fileType || 'pdf'}`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  },
}

