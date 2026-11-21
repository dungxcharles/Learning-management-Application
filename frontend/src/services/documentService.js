import api from '../api/axios.js'

function adaptDocument(document) {
  return {
    ...document,
    originalFilename: document.originalFileName ?? document.originalFilename,
    fileSizeBytes: document.fileSize ?? document.fileSizeBytes,
    uploadedAt: document.createdAt ?? document.uploadedAt,
  }
}

export const documentService = {
  async getDocuments(classId) {
    const response = await api.get(`/classes/${classId}/documents`)
    return response.data.map(adaptDocument)
  },

  async uploadDocument(classId, { title, description, file }) {
    const form = new FormData()
    form.append('title', title)
    if (description?.trim()) form.append('description', description.trim())
    form.append('file', file)
    const response = await api.post(`/classes/${classId}/documents`, form)
    return adaptDocument(response.data)
  },

  async updateDocument(docId, { title, description, file }) {
    const form = new FormData()
    form.append('title', title)
    if (description?.trim()) form.append('description', description.trim())
    if (file) form.append('file', file)
    const response = await api.put(`/documents/${docId}`, form)
    return adaptDocument(response.data)
  },

  async deleteDocument(docId) {
    await api.delete(`/documents/${docId}`)
    return { success: true }
  },

  async downloadDocument(doc) {
    const response = await api.get(`/documents/${doc.id}/download`, { responseType: 'blob' })
    const blobUrl = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = blobUrl
    anchor.download = doc.originalFilename || doc.originalFileName || doc.title
    document.body.appendChild(anchor)
    anchor.click()
    anchor.remove()
    setTimeout(() => URL.revokeObjectURL(blobUrl), 10000)
  },

  openDocument(doc) {
    return this.downloadDocument(doc)
  },

  getPreview(doc) {
    const ext = (doc.fileType || '').toLowerCase()
    const sizeStr = doc.fileSizeBytes
      ? `${(doc.fileSizeBytes / 1024).toFixed(1)} KB`
      : 'Unknown size'

    return `--- Document Preview: ${doc.originalFilename || doc.title} ---
Type: ${ext.toUpperCase()} | Size: ${sizeStr}
Uploaded: ${doc.uploadedAt ? new Date(doc.uploadedAt).toLocaleDateString('en-US') : '—'}

${doc.description ? `Description:\n${doc.description}\n\n` : ''}Sample Content:
This is a sample preview of "${doc.title}". In this learning management application prototype, full document rendering is simulated.
Course materials, lecture notes, and assignments are securely managed and accessible to enrolled members.`
  },
}

