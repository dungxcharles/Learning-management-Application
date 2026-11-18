import AssetImage from './AssetImage.jsx'

export function getFileSlot(filename = '') {
  const lower = filename.toLowerCase()
  if (lower.endsWith('.pdf')) return 'ui-file-pdf'
  if (lower.endsWith('.docx') || lower.endsWith('.doc')) return 'ui-file-docx'
  return 'ui-file-txt'
}

/**
 * FileChip — ui-spec §6.7, FE-VIS-01.04
 * File indicator chip with file extension icon slot, name, size, and optional actions.
 */
export default function FileChip({
  filename = '',
  size,
  onRemove,
  onDownload,
  className = '',
}) {
  const slot = getFileSlot(filename)

  return (
    <div className={`file-chip ${className}`}>
      <AssetImage slot={slot} width={16} height={16} alt="" />
      <span className="file-chip-name" title={filename}>
        {filename}
      </span>
      {size && <span className="file-chip-size">({size})</span>}

      {onDownload && (
        <button
          type="button"
          className="file-chip-download"
          onClick={onDownload}
          aria-label={`Download ${filename}`}
          title="Download"
        >
          <AssetImage slot="ui-download" width={14} height={14} alt="" />
        </button>
      )}

      {onRemove && (
        <button
          type="button"
          className="file-chip-remove"
          onClick={onRemove}
          aria-label={`Remove ${filename}`}
          title="Remove"
        >
          <AssetImage slot="ui-close" width={12} height={12} alt="Remove" />
        </button>
      )}
    </div>
  )
}

