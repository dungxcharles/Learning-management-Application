import { useEffect, useRef, useState } from 'react'
import { STRINGS } from '../constants/strings.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { documentService } from '../services/documentService.js'
import AssetImage from './AssetImage.jsx'
import Loading from './Loading.jsx'
import Modal from './Modal.jsx'
import {
  DOCUMENT_PREVIEW_KINDS,
  createBlobUrlManager,
  getDocumentPreviewKind,
  mapDocumentPreviewError,
} from './documentPreviewAndBatch.js'

function formatFileSize(bytes) {
  const numeric = Number(bytes)
  if (!Number.isFinite(numeric) || numeric <= 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.min(sizes.length - 1, Math.floor(Math.log(numeric) / Math.log(k)))
  if (i === 0) return `${numeric} B`
  return `${(numeric / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

// The browser's PDF viewer takes focus once, shortly after it has loaded.
const PDF_FOCUS_GRAB_MS = 2000

function isAbort(err) {
  return Boolean(err && (err.name === 'AbortError' || err.name === 'CanceledError' || err.code === 'ERR_CANCELED'))
}

/**
 * DocumentPreviewModal — PB-06.03 (G11 medium)
 * - TXT: fetches real blob via JWT and renders safe escaped React text inside <pre> (zero XSS).
 * - PDF: fetches real blob via JWT, renders Blob URL in <iframe>, revokes ObjectURL on close/switch/unmount.
 * - DOCX: renders truthful metadata + Download button (zero placeholder preview text, zero DOCX converter).
 * Keys pressed inside the PDF <iframe> never reach this page, so Escape works only while focus is outside it.
 */
export default function DocumentPreviewModal({ open, doc, onClose, onOpen }) {
  const [loading, setLoading] = useState(false)
  const [textContent, setTextContent] = useState(null)
  const [pdfUrl, setPdfUrl] = useState(null)
  const [previewError, setPreviewError] = useState(null)
  const [retryTick, setRetryTick] = useState(0)
  const blobManagerRef = useRef(null)
  const closeBtnRef = useRef(null)
  const pdfFrameRef = useRef(null)

  if (!blobManagerRef.current) {
    blobManagerRef.current = createBlobUrlManager()
  }

  const previewKind = doc ? getDocumentPreviewKind(doc) : DOCUMENT_PREVIEW_KINDS.OTHER
  const supportsInlinePreview = previewKind === DOCUMENT_PREVIEW_KINDS.TXT || previewKind === DOCUMENT_PREVIEW_KINDS.PDF

  useEffect(() => {
    const manager = blobManagerRef.current
    manager.revoke()
    setPdfUrl(null)
    setTextContent(null)
    setPreviewError(null)

    if (!open || !doc?.id || !supportsInlinePreview) {
      setLoading(false)
      return () => {
        manager.revoke()
      }
    }

    const controller = new AbortController()
    let active = true
    setLoading(true)

    documentService.fetchDocumentBlob(doc.id, { signal: controller.signal })
      .then(async (blob) => {
        if (!active || controller.signal.aborted) return
        if (previewKind === DOCUMENT_PREVIEW_KINDS.TXT) {
          const text = await blob.text()
          if (!active || controller.signal.aborted) return
          setTextContent(text)
        } else if (previewKind === DOCUMENT_PREVIEW_KINDS.PDF) {
          const pdfBlob = blob.type === 'application/pdf'
            ? blob
            : new Blob([blob], { type: 'application/pdf' })
          const nextUrl = manager.replace(pdfBlob)
          setPdfUrl(nextUrl)
        }
      })
      .catch((err) => {
        if (!active || controller.signal.aborted || isAbort(err)) return
        setPreviewError(mapDocumentPreviewError(err))
      })
      .finally(() => {
        if (active && !controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => {
      active = false
      controller.abort()
      manager.revoke()
    }
  }, [open, doc?.id, previewKind, supportsInlinePreview, retryTick])

  // KT-012: hand focus back when the PDF viewer grabs it on load. Pressing Tab means the user moved it on purpose.
  useEffect(() => {
    if (!pdfUrl) return undefined
    const onBlur = () => setTimeout(() => {
      if (pdfFrameRef.current && document.activeElement === pdfFrameRef.current) closeBtnRef.current?.focus()
    })
    const stop = () => window.removeEventListener('blur', onBlur)
    const onKeyDown = (event) => { if (event.key === 'Tab') stop() }
    window.addEventListener('blur', onBlur)
    document.addEventListener('keydown', onKeyDown)
    const timer = setTimeout(stop, PDF_FOCUS_GRAB_MS)
    return () => {
      stop()
      document.removeEventListener('keydown', onKeyDown)
      clearTimeout(timer)
    }
  }, [pdfUrl])

  if (!open || !doc) return null

  const filename = doc.originalFilename || doc.originalFileName || doc.title
  const fileType = doc.fileType ? String(doc.fileType).toUpperCase() : previewKind
  const postedAt = formatDateTimeGmt7(doc.createdAt || doc.uploadedAt)

  return (
    <Modal
      className={`doc-preview-modal ${supportsInlinePreview ? 'doc-preview-modal--wide' : ''}`}
      labelledBy="doc-preview-title"
      onClose={onClose}
      initialFocusRef={closeBtnRef}
    >
      <div className="doc-preview-header">
        <h3 id="doc-preview-title" className="modal-title">
          {doc.title || filename}
        </h3>
        <button
          ref={closeBtnRef}
          type="button"
          className="doc-preview-close"
          onClick={onClose}
          aria-label="Close preview"
        >
          <AssetImage slot="ui-close" alt="" width={16} height={16} />
        </button>
      </div>

      <div className="doc-preview-meta-bar">
        <span className="doc-preview-meta-file" title={filename}>{filename}</span>
        <span className="doc-preview-meta-sep" aria-hidden="true">·</span>
        <span>{fileType}</span>
        <span className="doc-preview-meta-sep" aria-hidden="true">·</span>
        <span>{formatFileSize(doc.fileSizeBytes ?? doc.fileSize)}</span>
        <span className="doc-preview-meta-sep" aria-hidden="true">·</span>
        <span>{postedAt === '—' ? 'Posted —' : `Posted ${postedAt} GMT+7`}</span>
      </div>

      {doc.description && (
        <p className="doc-preview-desc">{doc.description}</p>
      )}

      {supportsInlinePreview ? (
        <div className="doc-preview-surface" data-preview-kind={previewKind}>
          {loading && (
            <div className="doc-preview-loading" role="status">
              <Loading label="Loading preview..." />
            </div>
          )}

          {!loading && previewError && (
            <div className="doc-preview-error" role="alert">
              <p>{previewError.message}</p>
              {previewError.retryable && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setRetryTick((n) => n + 1)}
                >
                  Retry
                </button>
              )}
            </div>
          )}

          {!loading && !previewError && previewKind === DOCUMENT_PREVIEW_KINDS.TXT && textContent !== null && (
            <pre className="doc-preview-text" data-testid="doc-preview-txt">{textContent}</pre>
          )}

          {!loading && !previewError && previewKind === DOCUMENT_PREVIEW_KINDS.PDF && pdfUrl && (
            <iframe
              ref={pdfFrameRef}
              className="doc-preview-pdf"
              src={pdfUrl}
              title={`PDF preview of ${filename}`}
              data-testid="doc-preview-pdf"
            />
          )}
        </div>
      ) : (
        <p className="doc-preview-note">
          {previewKind === DOCUMENT_PREVIEW_KINDS.DOCX
            ? 'In-browser preview is available for TXT and PDF files. Download this DOCX file to view its full contents.'
            : STRINGS.documents.previewNote}
        </p>
      )}

      <div className="modal-actions doc-preview-footer">
        <button
          type="button"
          className="btn btn-secondary"
          onClick={onClose}
        >
          {STRINGS.common.close}
        </button>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => {
            if (onOpen) onOpen(doc)
            onClose()
          }}
        >
          {STRINGS.documents.downloadBtn}
        </button>
      </div>
    </Modal>
  )
}
