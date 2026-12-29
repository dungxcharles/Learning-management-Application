import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import AssetImage from './AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { measureToastLift } from './toastPlacement.js'

/**
 * Toast notification — Spec §9.2, ui-spec §4.3
 * Displays success / error / info messages with English text badges (not color only).
 * Uses AssetImage slot 'ui-close' for close button (no glyphs).
 * Placed at the bottom left, raised above action buttons it would cover (PM-05).
 */
export default function Toast({ toast, onClose }) {
  const [visible, setVisible] = useState(false)
  const boxRef = useRef(null)

  useLayoutEffect(() => {
    if (!toast) return undefined
    const place = () => {
      const box = boxRef.current
      if (!box) return
      box.style.marginBottom = ''
      const lift = measureToastLift(box)
      if (lift > 0) box.style.marginBottom = `${lift}px`
    }
    place()
    // The screen under a visible toast can change: a form opens, a dialog closes, the page scrolls.
    const timer = setInterval(place, 200)
    return () => clearInterval(timer)
  }, [toast])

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

  const label = STRINGS.common.toasts[toast.type] || STRINGS.common.toasts.info

  return (
    <div
      ref={boxRef}
      className={`toast toast-${toast.type} ${visible ? 'toast-visible' : ''}`}
      role="alert"
    >
      <span className="toast-badge">{label}</span>
      <span className="toast-message">{toast.message}</span>
      <button
        type="button"
        className="toast-close-btn"
        onClick={onClose}
        aria-label={STRINGS.common.close}
        style={{
          background: 'none',
          border: 'none',
          padding: 0,
          cursor: 'pointer',
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        <AssetImage slot="ui-close" alt="" width={14} height={14} />
      </button>
    </div>
  )
}
