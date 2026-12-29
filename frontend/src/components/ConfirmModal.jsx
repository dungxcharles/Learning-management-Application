import { useEffect, useRef } from 'react'
import { STRINGS } from '../constants/strings.js'

/**
 * Confirmation modal — Spec §5.4, §9.2, FE-AUTH-02 §4
 * Shared by delete, leave, sign-out, and submit confirmations.
 * Focuses Cancel button on open (prevents accidental Enter confirm) and restores focus on close.
 */
export default function ConfirmModal({
  open,
  title = STRINGS.common.confirm,
  message,
  confirmLabel = STRINGS.common.confirm,
  cancelLabel = STRINGS.common.cancel,
  danger = false,
  onConfirm,
  onCancel,
  loading = false,
}) {
  const cancelBtnRef = useRef(null)
  const previousFocusRef = useRef(null)

  useEffect(() => {
    if (!open) return
    previousFocusRef.current = document.activeElement
    cancelBtnRef.current?.focus()

    const onKey = (e) => {
      if (e.key === 'Escape') onCancel?.()
    }
    window.addEventListener('keydown', onKey)
    return () => {
      window.removeEventListener('keydown', onKey)
      const prev = previousFocusRef.current
      if (prev && prev.isConnected && typeof prev.focus === 'function') {
        prev.focus()
      }
    }
  }, [open, onCancel])

  if (!open) return null

  return (
    <div className="modal-backdrop" onClick={onCancel}>
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
        onClick={(e) => e.stopPropagation()}
      >
        <h3 id="modal-title" className="modal-title">{title}</h3>
        {message && <p className="modal-message">{message}</p>}
        <div className="modal-actions">
          <button
            ref={cancelBtnRef}
            type="button"
            className="btn btn-secondary"
            onClick={onCancel}
            disabled={loading}
          >
            {cancelLabel}
          </button>
          <button
            type="button"
            className={danger ? 'btn btn-danger' : 'btn btn-primary'}
            onClick={onConfirm}
            disabled={loading}
          >
            {loading ? STRINGS.common.processing : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  )
}
