import { useRef, useState } from 'react'
import AssetImage from './AssetImage.jsx'
import FileChip from './FileChip.jsx'
import { STRINGS } from '../constants/strings.js'

function formatFileSize(bytes) {
  if (!bytes) return ''
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`
}

/**
 * AttachButton — FE-PL-06, INDEX.md
 * Shared file attachment control:
 * Solid secondary button with attach icon, full-width block, helper text, and FileChip.
 */
export default function AttachButton({
  file,
  existingFileName,
  onSelect,
  onRemove,
  accept = '.pdf,.docx,.txt',
  maxSizeMB = 10,
  disabled = false,
  helper,
  error: externalError,
  id = 'attach-file-input',
  className = '',
}) {
  const inputRef = useRef(null)
  const [internalError, setInternalError] = useState('')

  const handleButtonClick = () => {
    if (disabled) return
    inputRef.current?.click()
  }

  const handleChange = (e) => {
    const selected = e.target.files?.[0]
    setInternalError('')
    // Clear input value so selecting the same file again triggers change
    e.target.value = ''

    if (!selected) return

    // Validate size
    if (selected.size > maxSizeMB * 1024 * 1024) {
      setInternalError(`File size must not exceed ${maxSizeMB} MB.`)
      return
    }

    // Validate extension if accept provided
    if (accept) {
      const allowedExts = accept
        .split(',')
        .map((ext) => ext.trim().toLowerCase().replace('.', ''))
      const fileExt = selected.name
        .slice(((selected.name.lastIndexOf('.') - 1) >>> 0) + 2)
        .toLowerCase()

      if (!allowedExts.includes(fileExt)) {
        setInternalError(`Supported formats: ${allowedExts.map((e) => e.toUpperCase()).join(', ')}.`)
        return
      }
    }

    if (onSelect) {
      onSelect(selected)
    }
  }

  const activeError = externalError || internalError
  const hasFile = Boolean(file || existingFileName)
  const filename = file ? file.name : existingFileName
  const filesize = file ? formatFileSize(file.size) : undefined

  return (
    <div className={`attach-block ${className}`}>
      {/* Hidden native input */}
      <input
        ref={inputRef}
        type="file"
        id={id}
        accept={accept}
        onChange={handleChange}
        disabled={disabled}
        hidden
        style={{ display: 'none' }}
        aria-hidden="true"
      />

      {/* Row 1: Attach Button + FileChip */}
      <div className="attach-block-row">
        <button
          type="button"
          className="btn btn-secondary"
          onClick={handleButtonClick}
          disabled={disabled}
          style={{
            height: 'var(--control-height, 40px)',
            padding: '0 var(--space-4)',
            fontSize: '14px',
            fontWeight: 500,
            flexShrink: 0,
          }}
          aria-label={STRINGS.common?.attach || 'Attach'}
        >
          <AssetImage slot="ui-attach" alt="" width={16} height={16} />
          <span>{STRINGS.common?.attach || 'Attach'}</span>
        </button>

        {hasFile && (
          <FileChip
            filename={filename}
            size={filesize}
            onRemove={
              !disabled && onRemove
                ? () => {
                    setInternalError('')
                    onRemove()
                  }
                : undefined
            }
          />
        )}
      </div>

      {/* Row 2: Helper text */}
      {helper && (
        <div style={{ fontSize: '12px', color: 'var(--color-text-muted)' }}>
          {helper}
        </div>
      )}

      {/* Row 3: Validation Error */}
      {activeError && (
        <div
          style={{
            fontSize: '12px',
            color: 'var(--color-danger)',
            fontWeight: 500,
          }}
          role="alert"
        >
          {activeError}
        </div>
      )}
    </div>
  )
}
