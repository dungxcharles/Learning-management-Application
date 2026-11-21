import { useState } from 'react'
import AssetImage from './AssetImage.jsx'
import DocumentRowMenu from './DocumentRowMenu.jsx'
import DocumentPreviewModal from './DocumentPreviewModal.jsx'
import { getFileSlot } from './FileChip.jsx'
import { documentService } from '../services/documentService.js'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'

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
 * DocumentList — FE-PL-05, FE-PL-09, INDEX.md
 * Flat document table with file icon, interactive filename, date, size, and popover menu.
 */
export default function DocumentList({
  documents = [],
  showClass = false,
  canManage = false,
  onEdit,
  onDelete,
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
      <div className="table-card">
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
              <th style={{ width: '160px', textAlign: 'left' }}>
                {STRINGS.documents?.columns?.date || 'Date posted'}
              </th>
              <th style={{ width: '100px', textAlign: 'left' }}>
                {STRINGS.documents?.columns?.size || 'Size'}
              </th>
              <th style={{ width: '48px', textAlign: 'center' }} aria-label="Actions">
                <span className="visually-hidden">Actions</span>
              </th>
            </tr>
          </thead>
          <tbody>
            {documents.map((doc) => {
              const filename = doc.originalFilename || doc.title
              const slot = getFileSlot(filename)
              const isMenuOpen = openMenuId === doc.id

              return (
                <tr
                  key={doc.id}
                  style={{ transition: 'background-color var(--dur-fast)' }}
                >
                  {/* Name column */}
                  <td>
                    <div style={{ display: 'flex', alignItems: 'flex-start', gap: 'var(--space-3)', minWidth: 0 }}>
                      <span style={{ flexShrink: 0, display: 'inline-flex' }}>
                        <AssetImage slot={slot} width={20} height={20} alt="" />
                      </span>
                      <div style={{ minWidth: 0 }}>
                        <div style={{ color: 'var(--color-text)', fontWeight: 600, fontSize: '14px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                          {doc.title}
                        </div>
                        {doc.description && (
                          <div style={{ color: 'var(--color-text-muted)', fontSize: '12px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                            {doc.description}
                          </div>
                        )}
                        <button
                          type="button"
                          onClick={() => handleOpen(doc)}
                          title={filename}
                          style={{
                            background: 'none',
                            border: 'none',
                            padding: 0,
                            color: 'var(--color-text-muted)',
                            fontWeight: 400,
                            fontSize: '12px',
                            textAlign: 'left',
                            cursor: 'pointer',
                            overflow: 'hidden',
                            textOverflow: 'ellipsis',
                            whiteSpace: 'nowrap',
                            textDecoration: 'none',
                            fontFamily: 'inherit',
                          }}
                          onMouseEnter={(e) => { e.currentTarget.style.textDecoration = 'underline' }}
                          onMouseLeave={(e) => { e.currentTarget.style.textDecoration = 'none' }}
                          onFocus={(e) => { e.currentTarget.style.textDecoration = 'underline' }}
                          onBlur={(e) => { e.currentTarget.style.textDecoration = 'none' }}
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
                    {formatDate(doc.uploadedAt)}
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
