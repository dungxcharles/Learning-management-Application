import { useEffect, useState } from 'react'

/**
 * Toast notification — Spec §9.2.
 * Shows success / error / info messages. Auto-dismiss after `duration` ms.
 *
 * Types: 'success' | 'error' | 'info' — text label always shown (not color-only, §9.5).
 */
export default function Toast({ toast, onClose }) {
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    if (!toast) return
    setVisible(true)
    const timer = setTimeout(() => {
      setVisible(false)
      setTimeout(() => onClose?.(), 300)
    }, toast.duration ?? 4000)
    return () => clearTimeout(timer)
  }, [toast, onClose])

  if (!toast) return null

  const labels = { success: 'Thành công', error: 'Lỗi', info: 'Thông báo' }
  const label = labels[toast.type] ?? 'Thông báo'

  return (
    <div
      className={`toast toast-${toast.type} ${visible ? 'toast-visible' : ''}`}
      role="alert"
    >
      <span className="toast-badge">{label}</span>
      <span className="toast-message">{toast.message}</span>
      <button className="toast-close" onClick={onClose} aria-label="Đóng">×</button>
    </div>
  )
}
