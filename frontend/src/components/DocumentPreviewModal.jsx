import { useEffect } from 'react'
import { STRINGS } from '../constants/strings.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'

function formatFileSize(bytes) {
  const numeric = Number(bytes)
  if (!Number.isFinite(numeric) || numeric <= 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.min(sizes.length - 1, Math.floor(Math.log(numeric) / Math.log(k)))
  if (i === 0) return `${numeric} B`
  return `${(numeric / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

/**
 * DocumentPreviewModal — FE-PL-05, PB-02.03 (G11-lite)
 * Displays truthful document metadata (original filename, type, size, posted GMT+7,
 * optional description) and Download action.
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

  const filename = doc.originalFilename || doc.originalFileName || doc.title
  const fileType = doc.fileType ? String(doc.fileType).toUpperCase() : '—'
  const postedAt = formatDateTimeGmt7(doc.createdAt || doc.uploadedAt)

  return (
    <div className="modal-backdrop" onClick={onClose} role="presentation">
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="doc-preview-title"
        style={{ maxWidth: '560px', width: '100%' }}
        onClick={(e) => e.stopPropagation()}
      >
        <h3 id="doc-preview-title" className="modal-title" style={{ wordBreak: 'break-word' }}>
          {doc.title || filename}
        </h3>

        <dl
          style={{
            display: 'grid',
            gridTemplateColumns: 'minmax(110px, auto) 1fr',
            gap: 'var(--space-2) var(--space-4)',
            backgroundColor: 'var(--color-surface-subtle)',
            border: '1px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            padding: 'var(--space-4)',
            fontSize: '13px',
            margin: '0 0 var(--space-4)',
          }}
        >
          <dt style={{ fontWeight: 600, color: 'var(--color-text-muted)' }}>{STRINGS.common.file}</dt>
          <dd style={{ margin: 0, color: 'var(--color-text)', overflowWrap: 'anywhere' }}>{filename}</dd>

          <dt style={{ fontWeight: 600, color: 'var(--color-text-muted)' }}>{STRINGS.common.type}</dt>
          <dd style={{ margin: 0, color: 'var(--color-text)' }}>{fileType}</dd>

          <dt style={{ fontWeight: 600, color: 'var(--color-text-muted)' }}>{STRINGS.common.size}</dt>
          <dd style={{ margin: 0, color: 'var(--color-text)' }}>{formatFileSize(doc.fileSizeBytes ?? doc.fileSize)}</dd>

          <dt style={{ fontWeight: 600, color: 'var(--color-text-muted)' }}>Posted (GMT+7)</dt>
          <dd style={{ margin: 0, color: 'var(--color-text)' }}>
            {postedAt === '—' ? '—' : `${postedAt} GMT+7`}
          </dd>

          {doc.description && (
            <>
              <dt style={{ fontWeight: 600, color: 'var(--color-text-muted)' }}>
                {STRINGS.documents.descriptionLabel}
              </dt>
              <dd style={{ margin: 0, color: 'var(--color-text)', whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}>
                {doc.description}
              </dd>
            </>
          )}
        </dl>

        <p
          style={{
            fontSize: '12px',
            color: 'var(--color-text-muted)',
            margin: '0 0 var(--space-5)',
          }}
        >
          {STRINGS.documents.previewNote}
        </p>

        <div className="modal-actions">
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
      </div>
    </div>
  )
}
