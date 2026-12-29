import { useRef } from 'react'
import Modal from './Modal.jsx'
import { STRINGS } from '../constants/strings.js'

/**
 * Confirmation modal — Spec §5.4, §9.2, FE-AUTH-02 §4
 * Shared by delete, leave, sign-out, and submit confirmations.
 * Focuses Cancel button on open (prevents accidental Enter confirm); focus, Escape and `loading` rules live in Modal.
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

  if (!open) return null

  return (
    <Modal labelledBy="modal-title" busy={loading} onClose={onCancel} initialFocusRef={cancelBtnRef}>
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
    </Modal>
  )
}
