import { useState } from 'react'
import AssetImage from './AssetImage.jsx'
import DocumentRowMenu from './DocumentRowMenu.jsx'
import DocumentPreviewModal from './DocumentPreviewModal.jsx'
import { getFileSlot } from './FileChip.jsx'
import { documentService } from '../services/documentService.js'
import { STRINGS } from '../constants/strings.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { useToast } from '../context/ToastContext.jsx'

function formatFileSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

/**
 * DocumentList — FE-PL-05, FE-PL-09, INDEX.md
 * Flat document table with file icon, interactive filename, date, size, and popover menu.
 */
export default function DocumentList({
  documents = [],
  showClass = false,
  canManage = false,
  onEdit,
  onDelete,
  spotlightId = null,
  spotlightPhase = null,
  onDismissSpotlight,
}) {
  const { showToast } = useToast()
  const [openMenuId, setOpenMenuId] = useState(null)
  const [previewDoc, setPreviewDoc] = useState(null)

  const handleOpen = async (doc) => {
    try {
      await documentService.downloadDocument(doc)
    } catch {
      showToast({ type: 'error', message: STRINGS.documents.errors.downloadFailed })
    }
  }

  const handlePreview = (doc) => {
    setPreviewDoc(doc)
  }

  return (
    <>
      <div className={`table-card ${spotlightId ? 'table-card--spotlight-scope' : ''}`}>
        <table className="data-table" style={{ width: '100%', tableLayout: 'fixed' }}>
          <thead>
            <tr>
              <th style={{ textAlign: 'left' }}>
                {STRINGS.documents?.columns?.name || 'Name'}
              </th>
              {showClass && (
                <th style={{ width: '160px', textAlign: 'left' }}>
                  Class
                </th>
              )}
              <th style={{ width: '180px', textAlign: 'left' }}>
                {STRINGS.documents?.columns?.date || 'Date posted (GMT+7)'}
              </th>
              <th style={{ width: '100px', textAlign: 'left' }}>
                {STRINGS.documents?.columns?.size || 'Size'}
              </th>
              <th style={{ width: '48px', textAlign: 'center' }} aria-label="Actions">
                <span className="visually-hidden">Actions</span>
              </th>
            </tr>
          </thead>
          <tbody
            className={spotlightId ? 'is-spotlighting' : undefined}
            data-spotlight-phase={spotlightPhase || undefined}
          >
            {documents.map((doc) => {
              const filename = doc.originalFilename || doc.title
              const slot = getFileSlot(filename)
              const isMenuOpen = openMenuId === doc.id
              const isSpotlightTarget = spotlightId !== null && String(doc.id) === String(spotlightId)

              return (
                <tr
                  key={doc.id}
                  data-spotlight-id={String(doc.id)}
                  className={isSpotlightTarget ? 'is-spotlight-target' : undefined}
                  data-spotlight-phase={isSpotlightTarget ? spotlightPhase || undefined : undefined}
                  onPointerDown={spotlightId && !isSpotlightTarget ? onDismissSpotlight : undefined}
                  style={isSpotlightTarget ? undefined : { transition: 'background-color var(--dur-fast), opacity 180ms var(--ease-out)' }}
                >
                  {/* Name column */}
                  <td>
                    <div style={{ display: 'flex', alignItems: 'flex-start', gap: 'var(--space-3)', minWidth: 0 }}>
                      <span style={{ flexShrink: 0, display: 'inline-flex' }}>
                        <AssetImage slot={slot} width={20} height={20} alt="" />
                      </span>
                      <div style={{ minWidth: 0 }}>
                        <button
                          type="button"
                          onClick={() => handlePreview(doc)}
                          title={`Preview ${doc.title || filename}`}
                          className="doc-list-title-btn"
                        >
                          {doc.title}
                        </button>
                        {doc.description && (
                          <div style={{ color: 'var(--color-text-muted)', fontSize: '12px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                            {doc.description}
                          </div>
                        )}
                        <button
                          type="button"
                          onClick={() => handlePreview(doc)}
                          title={filename}
                          className="doc-list-filename-btn"
                        >
                          {filename} · {doc.fileType}
                        </button>
                      </div>
                    </div>
                  </td>

                  {/* Optional Class column for overview */}
                  {showClass && (
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {doc.className || doc.classId || '—'}
                    </td>
                  )}

                  {/* Date posted column */}
                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    {formatDateTimeGmt7(doc.uploadedAt)}
                  </td>

                  {/* Size column */}
                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    {formatFileSize(doc.fileSizeBytes)}
                  </td>

                  {/* Options menu column */}
                  <td style={{ textAlign: 'center', overflow: 'visible' }}>
                    <DocumentRowMenu
                      doc={doc}
                      isOpen={isMenuOpen}
                      onToggle={() => setOpenMenuId(isMenuOpen ? null : doc.id)}
                      onClose={() => setOpenMenuId(null)}
                      canManage={canManage}
                      onOpen={handleOpen}
                      onPreview={handlePreview}
                      onEdit={onEdit}
                      onDelete={onDelete}
                    />
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>

      {/* Preview Modal */}
      <DocumentPreviewModal
        open={Boolean(previewDoc)}
        doc={previewDoc}
        onClose={() => setPreviewDoc(null)}
        onOpen={handleOpen}
      />
    </>
  )
}
