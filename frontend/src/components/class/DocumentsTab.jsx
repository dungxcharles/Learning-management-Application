import { useState, useEffect } from 'react'
import { documentService } from '../../services/documentService.js'
import AssetImage from '../AssetImage.jsx'
import FileChip from '../FileChip.jsx'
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
  })
}

/**
 * DocumentsTab — ui-spec §6.7, FE-VIS-02.03 (mockup 02-documents.png)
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

  // More menu popover dropdown state
  const [openMenuId, setOpenMenuId] = useState(null)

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
    setOpenMenuId(null)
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
          title: title.trim(),
          description: description.trim(),
          file: selectedFile,
        })
        showToast({ type: 'success', message: 'Document updated successfully.' })
      } else {
        await documentService.uploadDocument(classId, {
          title: title.trim(),
          description: description.trim(),
          file: selectedFile,
        })
        showToast({ type: 'success', message: STRINGS.documents.uploadSuccess })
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

  const handleFileChange = (e) => {
    const file = e.target.files[0]
    if (!file) return

    // 10 MB limit
    if (file.size > 10 * 1024 * 1024) {
      setError(STRINGS.documents.errors.fileTooLarge)
      return
    }

    const name = file.name.toLowerCase()
    if (!name.endsWith('.pdf') && !name.endsWith('.docx') && !name.endsWith('.txt')) {
      setError(STRINGS.documents.errors.fileTypeInvalid)
      return
    }

    setSelectedFile(file)
    setError('')
    if (!title && !editingDoc) {
      setTitle(file.name.replace(/\.[^/.]+$/, ''))
    }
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
        <div className="table-card">
          <table className="data-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Date posted</th>
                <th>Size</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {documents.map((doc) => (
                <tr key={doc.id}>
                  <td>
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                      <FileChip
                        filename={doc.fileName || `${doc.title}.${doc.fileType || 'pdf'}`}
                        onDownload={() => {
                          documentService.downloadDocument(doc.id)
                          showToast({ type: 'success', message: 'Downloading document...' })
                        }}
                      />
                      {doc.description && (
                        <span style={{ fontSize: '12px', color: 'var(--color-text-muted)' }}>
                          {doc.description}
                        </span>
                      )}
                    </div>
                  </td>
                  <td style={{ color: 'var(--color-text-muted)' }}>
                    {formatDate(doc.createdAt)}
                  </td>
                  <td style={{ color: 'var(--color-text-muted)' }}>
                    {formatFileSize(doc.fileSize)}
                  </td>
                  <td style={{ textAlign: 'right' }}>
                    <div style={{ display: 'inline-flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        style={{ padding: '6px 12px', fontSize: '13px' }}
                        onClick={() => {
                          documentService.downloadDocument(doc.id)
                          showToast({ type: 'success', message: 'Downloading document...' })
                        }}
                      >
                        <AssetImage slot="ui-download" alt="" width={14} height={14} />
                        Download
                      </button>

                      {isTeacher && (
                        <div style={{ position: 'relative' }}>
                          <button
                            type="button"
                            className="btn btn-secondary"
                            style={{ padding: '6px 10px', fontSize: '13px' }}
                            onClick={() => setOpenMenuId(openMenuId === doc.id ? null : doc.id)}
                            aria-label="More actions"
                            title="More actions"
                          >
                            <AssetImage slot="ui-more" alt="" width={16} height={16} />
                          </button>

                          {openMenuId === doc.id && (
                            <div
                              style={{
                                position: 'absolute',
                                right: 0,
                                top: '100%',
                                marginTop: '4px',
                                backgroundColor: 'var(--color-bg)',
                                border: '1px solid var(--color-border)',
                                borderRadius: 'var(--radius-md)',
                                boxShadow: 'var(--shadow-md)',
                                zIndex: 10,
                                minWidth: '130px',
                                display: 'flex',
                                flexDirection: 'column',
                                overflow: 'hidden',
                              }}
                            >
                              <button
                                type="button"
                                style={{
                                  padding: '8px 12px',
                                  textAlign: 'left',
                                  border: 'none',
                                  background: 'none',
                                  cursor: 'pointer',
                                  fontSize: '13px',
                                  color: 'var(--color-text)',
                                  display: 'flex',
                                  alignItems: 'center',
                                  gap: '8px',
                                }}
                                onClick={() => openEditModal(doc)}
                              >
                                <AssetImage slot="ui-edit" alt="" width={14} height={14} />
                                Edit
                              </button>
                              <button
                                type="button"
                                style={{
                                  padding: '8px 12px',
                                  textAlign: 'left',
                                  border: 'none',
                                  background: 'none',
                                  cursor: 'pointer',
                                  fontSize: '13px',
                                  color: 'var(--color-danger)',
                                  display: 'flex',
                                  alignItems: 'center',
                                  gap: '8px',
                                }}
                                onClick={() => {
                                  setDeleteTarget(doc)
                                  setOpenMenuId(null)
                                }}
                              >
                                <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                                Delete
                              </button>
                            </div>
                          )}
                        </div>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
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
              {editingDoc ? 'Edit Document' : STRINGS.documents.uploadModalTitle}
            </h3>
            <form onSubmit={handleFormSubmit}>
              <div className="form-group">
                <label htmlFor="doc-title" className="form-label">
                  {STRINGS.documents.titleLabel} *
                </label>
                <input
                  id="doc-title"
                  type="text"
                  className="form-input"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  disabled={submitting}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="doc-desc" className="form-label">
                  {STRINGS.documents.descLabel}
                </label>
                <textarea
                  id="doc-desc"
                  className="form-input"
                  style={{ minHeight: '80px', resize: 'vertical' }}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  disabled={submitting}
                />
              </div>

              <div className="form-group">
                <label htmlFor="doc-file" className="form-label">
                  {editingDoc ? 'Replace file (Optional)' : `${STRINGS.documents.fileLabel} *`}
                </label>
                <input
                  id="doc-file"
                  type="file"
                  accept=".pdf,.docx,.txt"
                  className="form-input"
                  onChange={handleFileChange}
                  disabled={submitting}
                />
                <span style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '4px', display: 'block' }}>
                  {STRINGS.documents.supportedFormats}
                </span>
                {selectedFile && (
                  <div style={{ marginTop: '8px' }}>
                    <FileChip
                      filename={selectedFile.name}
                      size={formatFileSize(selectedFile.size)}
                      onRemove={() => setSelectedFile(null)}
                    />
                  </div>
                )}
              </div>

              {error && <FieldError message={error} />}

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
                  {submitting ? (
                    <Loading size={16} label={STRINGS.common.saving} />
                  ) : editingDoc ? (
                    STRINGS.common.save
                  ) : (
                    STRINGS.documents.uploadBtn
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.documents.deleteModalTitle}
        message={STRINGS.documents.deleteModalMsg}
        confirmLabel={STRINGS.common.delete}
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  )
}
