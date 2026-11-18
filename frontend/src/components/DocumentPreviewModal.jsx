import { useEffect } from 'react'
import { documentService } from '../services/documentService.js'
import { STRINGS } from '../constants/strings.js'

function formatFileSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

/**
 * DocumentPreviewModal — FE-PL-05, INDEX.md
 * Accessible preview modal showing document metadata and generated prototype content.
 */
export default function DocumentPreviewModal({ open, doc, onClose, onOpen }) {
  useEffect(() => {
    if (!open) return
    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        onClose()
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [open, onClose])

  if (!open || !doc) return null

  const filename = doc.originalFilename || doc.title
  const previewText = documentService.getPreview(doc)

  return (
    <div className="modal-backdrop" onClick={onClose} role="presentation">
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="doc-preview-title"
        style={{ maxWidth: '640px', width: '100%' }}
        onClick={(e) => e.stopPropagation()}
      >
        <h3 id="doc-preview-title" className="modal-title" style={{ wordBreak: 'break-word' }}>
          {filename}
        </h3>

        <div
          style={{
            fontSize: '12px',
            color: 'var(--color-text-muted)',
            marginBottom: 'var(--space-4)',
          }}
        >
          <span>{formatFileSize(doc.fileSizeBytes)}</span>
          <span> • </span>
          <span>
            {doc.uploadedAt ? new Date(doc.uploadedAt).toLocaleDateString('en-US') : '—'}
          </span>
          {doc.description && (
            <div style={{ marginTop: '4px', fontStyle: 'italic' }}>
              {doc.description}
            </div>
          )}
        </div>

        <div
          style={{
            backgroundColor: 'var(--color-surface-subtle)',
            border: '1px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            padding: 'var(--space-4)',
            fontFamily: 'var(--font-mono)',
            fontSize: '13px',
            lineHeight: 1.6,
            color: 'var(--color-text)',
            maxHeight: '300px',
            overflowY: 'auto',
            whiteSpace: 'pre-wrap',
            marginBottom: 'var(--space-2)',
          }}
        >
          {previewText}
        </div>

        <div
          style={{
            fontSize: '11px',
            color: 'var(--color-text-faint)',
            marginBottom: 'var(--space-6)',
          }}
        >
          {STRINGS.documents.previewSample}
        </div>

        <div className="modal-actions">
          <button
            type="button"
            className="btn btn-secondary"
            onClick={onClose}
          >
            Close
          </button>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => {
              if (onOpen) onOpen(doc)
              onClose()
            }}
          >
            {STRINGS.documents.menu.open}
          </button>
        </div>
      </div>
    </div>
  )
}
