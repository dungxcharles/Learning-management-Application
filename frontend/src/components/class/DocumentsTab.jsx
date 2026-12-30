import { useState, useEffect, useRef, useCallback } from 'react'
import { useSearchParams } from 'react-router-dom'
import { documentService } from '../../services/documentService.js'
import { useItemSpotlight } from '../../hooks/useItemSpotlight.js'
import '../../styles/classStream.css'
import AssetImage from '../AssetImage.jsx'
import DocumentList from '../DocumentList.jsx'
import AttachButton from '../AttachButton.jsx'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import Modal from '../Modal.jsx'
import FileChip from '../FileChip.jsx'
import { resolveDocumentTitleOnFileSelect } from '../documentFileSelection.js'
import {
  classifyDocumentSaveError,
  mergeDocumentUploadSelection,
  runSequentialDocumentBatchUpload,
  validateBatchDocumentFiles,
} from '../documentPreviewAndBatch.js'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'
import { useScreenGuard } from '../../hooks/useScreenGuard.js'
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
  const [uploadFiles, setUploadFiles] = useState([])
  const [batchReport, setBatchReport] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [fileSelectionError, setFileSelectionError] = useState('')
  const [duplicateNotice, setDuplicateNotice] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const listGuard = useRef(createRequestGuard())
  const watchScreen = useScreenGuard(`${classId}:${documentId}`)

  const loadDocs = async ({ quiet = false } = {}) => {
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
      if (!quiet) showToast({ type: 'error', message })
    } finally {
      if (listGuard.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    setShowModal(false)
    setSubmitting(false)
    setDeleteTarget(null)
    setDeleteLoading(false)
    loadDocs()
    return () => listGuard.current.invalidate()
  }, [classId])

  const openUploadModal = () => {
    setEditingDoc(null)
    setTitle('')
    setTitleManuallyEdited(false)
    setDescription('')
    setSelectedFile(null)
    setUploadFiles([])
    setBatchReport(null)
    setError('')
    setFileSelectionError('')
    setDuplicateNotice('')
    setShowModal(true)
  }

  const openEditModal = (doc) => {
    setEditingDoc(doc)
    setTitle(doc.title)
    setTitleManuallyEdited(Boolean(doc.title?.trim()))
    setDescription(doc.description || '')
    setSelectedFile(null)
    setUploadFiles([])
    setBatchReport(null)
    setError('')
    setFileSelectionError('')
    setDuplicateNotice('')
    setShowModal(true)
  }

  const singleUploadFile = !editingDoc && uploadFiles.length === 1 ? uploadFiles[0] : null
  const isBatchMode = !editingDoc && uploadFiles.length >= 2
  const validatedBatchPreview = isBatchMode
    ? validateBatchDocumentFiles(uploadFiles, {
        accept: '.pdf,.docx,.txt',
        maxSizeMB: 10,
        errorMessages: STRINGS.documents.errors,
      })
    : []

  const handleMultiFilePick = (pickedFiles) => {
    if (batchReport) return
    if (!pickedFiles || pickedFiles.length === 0) return

    const merged = mergeDocumentUploadSelection(uploadFiles, pickedFiles, {
      accept: '.pdf,.docx,.txt',
      maxSizeMB: 10,
      errorMessages: STRINGS.documents.errors,
    })
    setUploadFiles(merged.files)
    setFileSelectionError(merged.errorMessage)
    setDuplicateNotice(merged.duplicateNotice)
    setError('')

    if (merged.files.length === 1 && merged.added.length === 1) {
      setTitle((current) => resolveDocumentTitleOnFileSelect({
        currentTitle: current,
        titleManuallyEdited,
        fileName: merged.files[0].name,
      }))
    }
  }

  const handleRemoveBatchFile = (removeIndex) => {
    setBatchReport(null)
    setFileSelectionError('')
    setDuplicateNotice('')
    setError('')
    const remaining = uploadFiles.filter((_, idx) => idx !== removeIndex)
    setUploadFiles(remaining)
    if (remaining.length === 1) {
      setTitle((current) => resolveDocumentTitleOnFileSelect({
        currentTitle: current,
        titleManuallyEdited,
        fileName: remaining[0].name,
      }))
    }
  }

  const handleFormSubmit = async (e) => {
    e.preventDefault()
    setError('')
    const isHere = watchScreen()

    if (isBatchMode) {
      setSubmitting(true)
      setBatchReport(null)
      setFileSelectionError('')
      setDuplicateNotice('')
      try {
        const report = await runSequentialDocumentBatchUpload({
          files: uploadFiles,
          description: description?.trim() || '',
          accept: '.pdf,.docx,.txt',
          maxSizeMB: 10,
          errorMessages: STRINGS.documents.errors,
          uploadOne: (payload) => documentService.uploadDocument(classId, payload),
        })
        const unconfirmed = report.failed.some((item) => item.errorCode === 'uploadUnconfirmed')
        if (isHere() && unconfirmed) {
          loadDocs({ quiet: true })
        } else if (isHere() && report.succeeded.length > 0) {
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
          if (isHere()) setShowModal(false)
        } else {
          if (isHere()) setBatchReport(report)
          showToast({
            type: report.succeeded.length > 0 ? 'info' : 'error',
            message: `${report.succeeded.length} of ${report.total} documents uploaded; ${report.failed.length} failed.`,
          })
        }
      } finally {
        if (isHere()) setSubmitting(false)
      }
      return
    }

    if (!title.trim()) {
      setError(STRINGS.documents.errors.titleRequired)
      return
    }

    if (editingDoc && fileSelectionError) {
      setError(fileSelectionError)
      return
    }

    if (!editingDoc && !singleUploadFile) {
      setError(fileSelectionError || STRINGS.documents.errors.fileRequired)
      return
    }

    setSubmitting(true)
    if (!editingDoc) {
      setFileSelectionError('')
      setDuplicateNotice('')
    }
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
          file: singleUploadFile,
        })
        if (isHere()) setDocuments((current) => [created, ...current.filter((doc) => doc.id !== created.id)])
        showToast({ type: 'success', message: 'Document uploaded successfully.' })
      }
      if (!isHere()) return
      setShowModal(false)
      if (editingDoc) loadDocs()
    } catch (err) {
      const reason = classifyDocumentSaveError(err)
      // Saving the same edit twice is harmless, so only a new upload needs the "may already be saved" warning.
      const unconfirmed = reason === 'uploadUnconfirmed' && !editingDoc
      const message = (reason === 'uploadUnconfirmed' && !unconfirmed ? null : STRINGS.documents.errors[reason])
        ?? STRINGS.documents.errors.uploadFailed
      if (!isHere()) {
        showToast({ type: 'error', message })
        return
      }
      setError(message)
      if (unconfirmed) loadDocs({ quiet: true })
    } finally {
      if (isHere()) setSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return
    const isHere = watchScreen()
    setDeleteLoading(true)
    try {
      await documentService.deleteDocument(deleteTarget.id)
      showToast({ type: 'success', message: 'Document deleted successfully.' })
      if (!isHere()) return
      setDeleteTarget(null)
      loadDocs()
    } catch (err) {
      showToast({ type: 'error', message: STRINGS.documents.errors.deleteFailed })
    } finally {
      if (isHere()) setDeleteLoading(false)
    }
  }

  const clearDocumentParam = useCallback(() => {
    setSearchParams((prev) => {
      if (!prev.has('documentId')) return prev
      const next = new URLSearchParams(prev)
      next.delete('documentId')
      return next
    }, { replace: true })
  }, [setSearchParams])

  const {
    spotlightId,
    phase: spotlightPhase,
    missingNotice,
    dismissMissing,
    dismissSpotlight,
  } = useItemSpotlight({
    targetId: documentId,
    items: documents,
    loading,
    loadError,
    scopeKey: String(classId),
    onRefetch: () => loadDocs({ quiet: true }),
    onClearParam: clearDocumentParam,
  })

  return (
    <div>
      {missingNotice && (
        <div className="spotlight-missing-banner" role="alert">
          <p className="spotlight-missing-text">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {STRINGS.stream.spotlight.documentUnavailable}
          </p>
          <button
            type="button"
            className="spotlight-missing-close"
            onClick={dismissMissing}
            aria-label={STRINGS.stream.spotlight.dismiss}
          >
            <AssetImage slot="ui-close" alt="" width={14} height={14} />
          </button>
        </div>
      )}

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
          spotlightId={spotlightId}
          spotlightPhase={spotlightPhase}
          onDismissSpotlight={dismissSpotlight}
        />
      )}

      {/* Upload/Edit Modal */}
      {showModal && (
        <Modal labelledBy="doc-modal-title" busy={submitting} onClose={() => setShowModal(false)}>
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
                file={editingDoc ? selectedFile : singleUploadFile}
                existingFileName={editingDoc ? (editingDoc.originalFilename || editingDoc.title) : undefined}
                multiple={!editingDoc}
                error={!editingDoc ? fileSelectionError : ''}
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
                  if (editingDoc) {
                    setFileSelectionError(message)
                    setError(message)
                  }
                }}
                onRemove={() => {
                  setSelectedFile(null)
                  setUploadFiles([])
                  setBatchReport(null)
                  setFileSelectionError('')
                  setDuplicateNotice('')
                  setError('')
                }}
                accept=".pdf,.docx,.txt"
                maxSizeMB={10}
                helper={editingDoc
                  ? STRINGS.documents.hint
                  : 'Select one or multiple files (PDF, DOCX, TXT, max 10 MB each). Click Attach again to add more.'}
                disabled={submitting || Boolean(batchReport)}
              />
              {!editingDoc && duplicateNotice && (
                <div
                  role="status"
                  style={{
                    fontSize: '12px',
                    color: 'var(--color-text-muted)',
                    marginTop: 'var(--space-1)',
                  }}
                >
                  {duplicateNotice}
                </div>
              )}
            </div>

            {isBatchMode && !batchReport && (
              <div className="doc-batch-panel" aria-label="Selected files for batch upload">
                <p className="doc-batch-heading">
                  {uploadFiles.length} files selected (each file uses its filename as title):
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

            {error && (editingDoc || error !== fileSelectionError) && <FieldError message={error} />}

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
                    `Upload ${uploadFiles.length} Files`
                  ) : (
                    STRINGS.documents.uploadBtn
                  )}
                </button>
              )}
            </div>
          </form>
        </Modal>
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
