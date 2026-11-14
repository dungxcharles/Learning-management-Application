import { useState, useEffect } from 'react'
import { documentService } from '../../services/documentService.js'
import AssetImage from '../AssetImage.jsx'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

function formatFileSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

function formatDate(isoStr) {
  if (!isoStr) return '—'
  return new Date(isoStr).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * DocumentsTab — ui-spec §6.2, FE-DOC-01
 */
export default function DocumentsTab({ classId, isTeacher }) {
  const { showToast } = useToast()
  const [documents, setDocuments] = useState([])
  const [loading, setLoading] = useState(true)

  // Upload/Edit modal
  const [showModal, setShowModal] = useState(false)
  const [editingDoc, setEditingDoc] = useState(null)
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [selectedFile, setSelectedFile] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const loadDocs = async () => {
    try {
      setLoading(true)
      const data = await documentService.getDocuments(classId)
      setDocuments(data)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load documents.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadDocs()
  }, [classId])

  const openUploadModal = () => {
    setEditingDoc(null)
    setTitle('')
    setDescription('')
    setSelectedFile(null)
    setError('')
    setShowModal(true)
  }

  const openEditModal = (doc) => {
    setEditingDoc(doc)
    setTitle(doc.title)
    setDescription(doc.description || '')
    setSelectedFile(null)
    setError('')
    setShowModal(true)
  }

  const handleFormSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!title.trim()) {
      setError(STRINGS.documents.errors.titleRequired)
      return
    }

    if (!editingDoc && !selectedFile) {
      setError(STRINGS.documents.errors.fileRequired)
      return
    }

    setSubmitting(true)
    try {
      if (editingDoc) {
        await documentService.updateDocument(editingDoc.id, {
          title,
          description,
          file: selectedFile,
        })
        showToast({ type: 'success', message: 'Document updated successfully.' })
      } else {
        await documentService.uploadDocument(classId, {
          title,
          description,
          file: selectedFile,
        })
        showToast({ type: 'success', message: 'Document uploaded successfully.' })
      }
      setShowModal(false)
      loadDocs()
    } catch (err) {
      setError(err.message || 'Failed to save document.')
    } finally {
      setSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return
    setDeleteLoading(true)
    try {
      await documentService.deleteDocument(deleteTarget.id)
      showToast({ type: 'success', message: 'Document deleted successfully.' })
      setDeleteTarget(null)
      loadDocs()
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to delete document.' })
    } finally {
      setDeleteLoading(false)
    }
  }

  const getFileIconSlot = (type) => {
    if (type === 'pdf') return 'ui-file-pdf'
    if (type === 'docx') return 'ui-file-docx'
    return 'ui-file-txt'
  }

  return (
    <div>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: 'var(--space-6)',
        }}
      >
        <h2 style={{ fontSize: '20px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
          {STRINGS.documents.title}
        </h2>
        {isTeacher && (
          <button type="button" className="btn btn-primary" onClick={openUploadModal}>
            <AssetImage slot="ui-upload" alt="" width={16} height={16} />
            {STRINGS.documents.uploadBtn}
          </button>
        )}
      </div>

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : documents.length === 0 ? (
        <EmptyState message={STRINGS.documents.empty} slot="empty-documents" />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
          {documents.map((doc) => (
            <div
              key={doc.id}
              className="content-card"
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                padding: 'var(--space-4) var(--space-6)',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'flex-start', gap: 'var(--space-4)' }}>
                <div
                  style={{
                    width: '42px',
                    height: '42px',
                    borderRadius: 'var(--radius-sm)',
                    backgroundColor: 'var(--color-surface)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0,
                  }}
                >
                  <AssetImage slot={getFileIconSlot(doc.fileType)} alt={doc.fileType} width={24} height={24} />
                </div>

                <div>
                  <h3
                    style={{
                      fontSize: '16px',
                      fontWeight: 600,
                      margin: '0 0 2px',
                      color: 'var(--color-text)',
                    }}
                  >
                    {doc.title}
                  </h3>
                  {doc.description && (
                    <p style={{ fontSize: '13px', color: 'var(--color-text-muted)', margin: '0 0 4px' }}>
                      {doc.description}
                    </p>
                  )}
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      gap: 'var(--space-4)',
                      fontSize: '12px',
                      color: 'var(--color-text-faint)',
                    }}
                  >
                    <span>{doc.originalFilename}</span>
                    <span>•</span>
                    <span>{formatFileSize(doc.fileSizeBytes)}</span>
                    <span>•</span>
                    <span>{formatDate(doc.uploadedAt)}</span>
                  </div>
                </div>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => documentService.downloadDocument(doc)}
                  style={{ fontSize: '13px', padding: '6px 12px' }}
                >
                  <AssetImage slot="ui-download" alt="" width={14} height={14} />
                  {STRINGS.documents.downloadBtn}
                </button>

                {isTeacher && (
                  <>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => openEditModal(doc)}
                      style={{ fontSize: '13px', padding: '6px 12px' }}
                    >
                      <AssetImage slot="ui-edit" alt="" width={14} height={14} />
                      {STRINGS.common.edit}
                    </button>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => setDeleteTarget(doc)}
                      style={{ fontSize: '13px', padding: '6px 10px', color: 'var(--color-danger)' }}
                      aria-label={STRINGS.common.delete}
                    >
                      <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                    </button>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Upload/Edit Modal */}
      {showModal && (
        <div className="modal-backdrop" onClick={() => setShowModal(false)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="doc-modal-title"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="doc-modal-title" className="modal-title">
              {editingDoc ? STRINGS.documents.editDocBtn : STRINGS.documents.uploadBtn}
            </h3>

            <form onSubmit={handleFormSubmit}>
              <div className="form-group">
                <label htmlFor="doc-title" className="form-label">
                  {STRINGS.documents.docTitleLabel} *
                </label>
                <input
                  id="doc-title"
                  type="text"
                  className="form-input"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder={STRINGS.documents.docTitlePlaceholder}
                  disabled={submitting}
                  autoFocus
                />
              </div>

              <div className="form-group">
                <label htmlFor="doc-desc" className="form-label">
                  {STRINGS.documents.descriptionLabel}
                </label>
                <textarea
                  id="doc-desc"
                  rows={2}
                  className="form-textarea"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder={STRINGS.documents.descriptionPlaceholder}
                  disabled={submitting}
                />
              </div>

              <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
                <label htmlFor="doc-file" className="form-label">
                  {editingDoc ? 'Replace file (optional)' : `${STRINGS.documents.fileLabel} *`}
                </label>
                <input
                  id="doc-file"
                  type="file"
                  accept=".pdf,.docx,.txt"
                  className="form-input"
                  onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
                  disabled={submitting}
                />
                <span className="form-hint">{STRINGS.documents.hint}</span>
                <FieldError message={error} />
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowModal(false)}
                  disabled={submitting}
                >
                  {STRINGS.common.cancel}
                </button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  {submitting ? <Loading label={STRINGS.common.processing} /> : STRINGS.common.save}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.documents.deleteConfirmTitle}
        message={STRINGS.documents.deleteConfirmMsg}
        confirmLabel={STRINGS.common.delete}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  )
}
