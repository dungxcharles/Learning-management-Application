import { useEffect } from 'react'

/**
 * Confirmation modal — Spec §5.4 / §9.2.
 * Shared by all delete and submit actions (Spec §5.4).
 *
 * Props:
 *   open      — boolean
 *   title     — modal title
 *   message   — explanation text
 *   confirmLabel — confirm button text (default "Xác nhận")
 *   cancelLabel  — cancel button text (default "Hủy")
 *   danger    — red confirm button (delete actions)
 *   onConfirm — called on confirm
 *   onCancel  — called on cancel / backdrop click / Esc
 *   loading   — disable buttons while processing
 */
export default function ConfirmModal({
  open,
  title = 'Xác nhận',
  message,
  confirmLabel = 'Xác nhận',
  cancelLabel = 'Hủy',
  danger = false,
  onConfirm,
  onCancel,
  loading = false,
}) {
  useEffect(() => {
    if (!open) return
    const onKey = (e) => e.key === 'Escape' && onCancel?.()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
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
            className="btn btn-secondary"
            onClick={onCancel}
            disabled={loading}
          >
            {cancelLabel}
          </button>
          <button
            className={danger ? 'btn btn-danger' : 'btn btn-primary'}
            onClick={onConfirm}
            disabled={loading}
          >
            {loading ? 'Đang xử lý...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  )
}
