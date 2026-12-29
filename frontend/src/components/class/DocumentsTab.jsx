import { useState, useEffect, useRef } from 'react'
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
import { resolveDocumentTitleOnFileSelect, resolveFileSelection } from '../documentFileSelection.js'
import {
  runSequentialDocumentBatchUpload,
  validateBatchDocumentFiles,
} from '../documentPreviewAndBatch.js'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'
import { createRequestGuard } from './quizResultAdapter.js'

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
  const [loadError, setLoadError] = useState('')

  // Upload/Edit modal
  const [showModal, setShowModal] = useState(false)
  const [editingDoc, setEditingDoc] = useState(null)
  const [title, setTitle] = useState('')
  const [titleManuallyEdited, setTitleManuallyEdited] = useState(false)
  const [description, setDescription] = useState('')
  const [selectedFile, setSelectedFile] = useState(null)
  const [batchFiles, setBatchFiles] = useState([])
  const [batchReport, setBatchReport] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [fileSelectionError, setFileSelectionError] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const listGuard = useRef(createRequestGuard())

  const loadDocs = async () => {
    const requestId = listGuard.current.next()
    try {
      setLoading(true)
      setLoadError('')
      const data = await documentService.getDocuments(classId)
      if (!listGuard.current.isCurrent(requestId)) return
      setDocuments(data || [])
    } catch (err) {
      if (!listGuard.current.isCurrent(requestId)) return
      const message = STRINGS.documents.errors.loadFailed
      setDocuments([])
      setLoadError(message)
      showToast({ type: 'error', message })
    } finally {
      if (listGuard.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    if (documentId === null) loadDocs()
    return () => listGuard.current.invalidate()
  }, [classId, documentId])

  const openUploadModal = () => {
    setEditingDoc(null)
    setTitle('')
    setTitleManuallyEdited(false)
    setDescription('')
    setSelectedFile(null)
    setBatchFiles([])
    setBatchReport(null)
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
    setBatchFiles([])
    setBatchReport(null)
    setError('')
    setFileSelectionError('')
    setShowModal(true)
  }

  const isBatchMode = !editingDoc && batchFiles.length >= 2
  const validatedBatchPreview = isBatchMode
    ? validateBatchDocumentFiles(batchFiles, {
        accept: '.pdf,.docx,.txt',
        maxSizeMB: 10,
        errorMessages: STRINGS.documents.errors,
      })
    : []

  const handleMultiFilePick = (pickedFiles) => {
    setBatchReport(null)
    if (!pickedFiles || pickedFiles.length === 0) return

    if (pickedFiles.length === 1) {
      const candidate = pickedFiles[0]
      setBatchFiles([])
      const result = resolveFileSelection(selectedFile, candidate, { accept: '.pdf,.docx,.txt', maxSizeMB: 10 })
      const message = result.error ? STRINGS.documents.errors[result.error] : ''
      setSelectedFile(result.file)
      setFileSelectionError(message)
      setError(message)
      if (result.file) {
        setTitle((current) => resolveDocumentTitleOnFileSelect({
          currentTitle: current,
          titleManuallyEdited,
          fileName: result.file.name,
        }))
      }
      return
    }

    // Multiple files selected: switch to batch sequential upload mode
    setSelectedFile(null)
    setFileSelectionError('')
    setError('')
    setBatchFiles(pickedFiles)
  }

  const handleRemoveBatchFile = (removeIndex) => {
    setBatchReport(null)
    const remaining = batchFiles.filter((_, idx) => idx !== removeIndex)
    if (remaining.length === 1) {
      handleMultiFilePick(remaining)
    } else {
      setBatchFiles(remaining)
    }
  }

  const handleFormSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (isBatchMode) {
      setSubmitting(true)
      setBatchReport(null)
      try {
        const report = await runSequentialDocumentBatchUpload({
          files: batchFiles,
          description: description?.trim() || '',
          accept: '.pdf,.docx,.txt',
          maxSizeMB: 10,
          errorMessages: STRINGS.documents.errors,
          uploadOne: (payload) => documentService.uploadDocument(classId, payload),
        })
        if (report.succeeded.length > 0) {
          const createdDocs = report.succeeded.map((item) => item.document).filter(Boolean)
          setDocuments((current) => {
            const createdIds = new Set(createdDocs.map((d) => d.id))
            return [...createdDocs.reverse(), ...current.filter((d) => !createdIds.has(d.id))]
          })
        }
        if (report.failed.length === 0) {
          showToast({
            type: 'success',
            message: `Uploaded ${report.succeeded.length} documents successfully.`,
          })
          setShowModal(false)
        } else {
          setBatchReport(report)
          showToast({
            type: report.succeeded.length > 0 ? 'info' : 'error',
            message: `${report.succeeded.length} of ${report.total} documents uploaded; ${report.failed.length} failed.`,
          })
        }
      } finally {
        setSubmitting(false)
      }
      return
    }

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
      ) : loadError ? (
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={loadDocs}>
            {STRINGS.classes.retryBtn}
          </button>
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
              {!isBatchMode && (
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
              )}

              <div className="form-group">
                <label htmlFor="doc-desc" className="form-label">
                  {isBatchMode ? 'Description (optional, applied to uploaded files)' : STRINGS.documents.descriptionLabel}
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
                  file={isBatchMode ? null : selectedFile}
                  existingFileName={editingDoc ? (editingDoc.originalFilename || editingDoc.title) : undefined}
                  multiple={!editingDoc}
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
                  onSelectMany={handleMultiFilePick}
                  onValidationChange={(message) => {
                    setFileSelectionError(message)
                    setError(message)
                  }}
                  onRemove={() => {
                    setSelectedFile(null)
                    setBatchFiles([])
                    setBatchReport(null)
                    setFileSelectionError('')
                    setError('')
                  }}
                  accept=".pdf,.docx,.txt"
                  maxSizeMB={10}
                  helper={editingDoc
                    ? STRINGS.documents.hint
                    : 'Select one or multiple files (PDF, DOCX, TXT, max 10 MB each).'}
                  disabled={submitting}
                />
              </div>

              {isBatchMode && !batchReport && (
                <div className="doc-batch-panel" aria-label="Selected files for batch upload">
                  <p className="doc-batch-heading">
                    {batchFiles.length} files selected (each file uses its filename as title):
                  </p>
                  <ul className="doc-batch-list">
                    {validatedBatchPreview.map((entry) => (
                      <li key={`${entry.fileName}:${entry.index}`} className={`doc-batch-item ${entry.valid ? '' : 'is-invalid'}`}>
                        <div className="doc-batch-item-info">
                          <span className="doc-batch-name">{entry.fileName}</span>
                          <span className="doc-batch-meta">
                            {formatFileSize(entry.fileSize)}
                            {entry.valid ? ` · Title: ${entry.derivedTitle}` : ` · ${entry.errorMessage}`}
                          </span>
                        </div>
                        <button
                          type="button"
                          className="btn btn-secondary doc-batch-remove-btn"
                          disabled={submitting}
                          onClick={() => handleRemoveBatchFile(entry.index)}
                        >
                          Remove
                        </button>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {batchReport && (
                <div className="doc-batch-report" role="status" aria-label="Batch upload results">
                  <p className="doc-batch-heading">
                    Upload results: {batchReport.succeeded.length} succeeded, {batchReport.failed.length} failed
                  </p>
                  <ul className="doc-batch-list">
                    {batchReport.results.map((item) => (
                      <li key={`${item.fileName}:${item.index}`} className={`doc-batch-item ${item.status === 'succeeded' ? 'is-success' : 'is-invalid'}`}>
                        <div className="doc-batch-item-info">
                          <span className="doc-batch-name">{item.fileName}</span>
                          <span className="doc-batch-meta">
                            {item.status === 'succeeded'
                              ? `Uploaded as "${item.title}"`
                              : item.errorMessage}
                          </span>
                        </div>
                        <span className={`doc-batch-badge ${item.status === 'succeeded' ? 'doc-batch-badge--ok' : 'doc-batch-badge--err'}`}>
                          {item.status === 'succeeded' ? 'Uploaded' : 'Failed'}
                        </span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {error && <FieldError message={error} />}

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowModal(false)}
                  disabled={submitting}
                >
                  {batchReport ? STRINGS.common.close : STRINGS.common.cancel}
                </button>
                {!batchReport && (
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? (
                      <Loading size={16} label={STRINGS.common.saving} />
                    ) : editingDoc ? (
                      STRINGS.common.save
                    ) : isBatchMode ? (
                      `Upload ${batchFiles.length} Files`
                    ) : (
                      STRINGS.documents.uploadBtn
                    )}
                  </button>
                )}
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.documents.deleteConfirmTitle}
        message={STRINGS.documents.deleteConfirmMsg}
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
