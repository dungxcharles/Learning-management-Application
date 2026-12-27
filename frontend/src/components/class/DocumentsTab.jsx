import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import DocumentLinkedView from './DocumentLinkedView.jsx'
import { documentService } from '../../services/documentService.js'
import AssetImage from '../AssetImage.jsx'
import DocumentList from '../DocumentList.jsx'
import AttachButton from '../AttachButton.jsx'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import FileChip from '../FileChip.jsx'
import { resolveDocumentTitleOnFileSelect } from '../documentFileSelection.js'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

function formatFileSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

/**
 * DocumentsTab — ui-spec §6.7, FE-VIS-02.03, FE-PL-05 (mockup 02-documents.png)
 * Clean, flat document list with upload trigger and modal actions.
 */
export default function DocumentsTab({ classId, isTeacher }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const documentId = searchParams.get('documentId')
  const { showToast } = useToast()
  const [documents, setDocuments] = useState([])
  const [loading, setLoading] = useState(true)

  // Upload/Edit modal
  const [showModal, setShowModal] = useState(false)
  const [editingDoc, setEditingDoc] = useState(null)
  const [title, setTitle] = useState('')
  const [titleManuallyEdited, setTitleManuallyEdited] = useState(false)
  const [description, setDescription] = useState('')
  const [selectedFile, setSelectedFile] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [fileSelectionError, setFileSelectionError] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const loadDocs = async () => {
    try {
      setLoading(true)
      const data = await documentService.getDocuments(classId)
      setDocuments(data || [])
    } catch (err) {
      showToast({ type: 'error', message: STRINGS.documents.errors.loadFailed })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (documentId === null) loadDocs()
  }, [classId, documentId])

  const openUploadModal = () => {
    setEditingDoc(null)
    setTitle('')
    setTitleManuallyEdited(false)
    setDescription('')
    setSelectedFile(null)
    setError('')
    setFileSelectionError('')
    setShowModal(true)
  }

  const openEditModal = (doc) => {
    setEditingDoc(doc)
    setTitle(doc.title)
    setTitleManuallyEdited(Boolean(doc.title?.trim()))
    setDescription(doc.description || '')
    setSelectedFile(null)
    setError('')
    setFileSelectionError('')
    setShowModal(true)
  }

  const handleFormSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!title.trim()) {
      setError(STRINGS.documents.errors.titleRequired)
      return
    }

    if (fileSelectionError) {
      setError(fileSelectionError)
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
          description: description?.trim() || '',
          file: selectedFile,
        })
        showToast({ type: 'success', message: 'Document updated successfully.' })
      } else {
        const created = await documentService.uploadDocument(classId, {
          title: title.trim(),
          description: description?.trim() || '',
          file: selectedFile,
        })
        setDocuments((current) => [created, ...current.filter((doc) => doc.id !== created.id)])
        showToast({ type: 'success', message: 'Document uploaded successfully.' })
      }
      setShowModal(false)
      if (editingDoc) loadDocs()
    } catch (err) {
      const field = Object.keys(err.fieldErrors || {})[0]
      const fieldMessage = field === 'title'
        ? STRINGS.documents.errors.titleInvalid
        : field === 'description'
          ? STRINGS.documents.errors.descriptionTooLong
          : field === 'file'
            ? (err.status === 413 ? STRINGS.documents.errors.fileSizeExceeded : STRINGS.documents.errors.fileTypeInvalid)
            : null
      setError(fieldMessage || STRINGS.documents.errors.uploadFailed)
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
      showToast({ type: 'error', message: STRINGS.documents.errors.deleteFailed })
    } finally {
      setDeleteLoading(false)
    }
  }

  if (documentId !== null) return <DocumentLinkedView key={`${classId}:${documentId}`} classId={classId} documentId={documentId} onBack={() => {
    const next = new URLSearchParams(searchParams)
    next.delete('documentId')
    setSearchParams(next, { replace: true })
  }} />

  return (
    <div>
      {/* Top action row: Upload button right-aligned for teacher, no h2 (mockup 02) */}
      {isTeacher && (
        <div
          style={{
            display: 'flex',
            justifyContent: 'flex-end',
            marginBottom: 'var(--space-4)',
          }}
        >
          <button type="button" className="btn btn-primary" onClick={openUploadModal}>
            <AssetImage slot="ui-upload" alt="" width={16} height={16} />
            {STRINGS.documents.uploadBtn}
          </button>
        </div>
      )}

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : documents.length === 0 ? (
        <EmptyState message={STRINGS.documents.empty} slot="empty-documents" />
      ) : (
        <DocumentList
          documents={documents}
          canManage={isTeacher}
          onEdit={openEditModal}
          onDelete={(doc) => setDeleteTarget(doc)}
        />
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
                  onChange={(e) => {
                    const next = e.target.value
                    setTitle(next)
                    setTitleManuallyEdited(next.trim().length > 0)
                  }}
                  disabled={submitting}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="doc-desc" className="form-label">
                  {STRINGS.documents.descriptionLabel}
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
                <AttachButton
                  id="doc-file"
                  file={selectedFile}
                  existingFileName={editingDoc ? (editingDoc.originalFilename || editingDoc.title) : undefined}
                  onSelect={(file) => {
                    setSelectedFile(file)
                    if (file) {
                      setTitle((current) => resolveDocumentTitleOnFileSelect({
                        currentTitle: current,
                        titleManuallyEdited,
                        fileName: file.name,
                      }))
                    }
                  }}
                  onValidationChange={(message) => {
                    setFileSelectionError(message)
                    setError(message)
                  }}
                  onRemove={() => {
                    setSelectedFile(null)
                    setFileSelectionError('')
                    setError('')
                  }}
                  accept=".pdf,.docx,.txt"
                  maxSizeMB={10}
                  helper={STRINGS.documents.supportedFormats || 'Supported formats: PDF, DOCX, TXT. Maximum size: 10 MB.'}
                  disabled={submitting}
                />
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
