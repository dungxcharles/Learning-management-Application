import { useEffect, useLayoutEffect, useRef } from 'react'
import { canDismissModal, getFocusRecovery, getTabTarget } from './modalBehavior.js'

const FOCUSABLE = 'a[href], button, input, select, textarea, iframe, [tabindex]'

function isUsable(el) {
  return Boolean(el?.isConnected) && !el.disabled && el.tabIndex >= 0 && el.getClientRects().length > 0
}

function getFocusable(dialog) {
  return Array.from(dialog.querySelectorAll(FOCUSABLE)).filter(isUsable)
}

/**
 * Modal — KT-013, KT-003. Khung chung cho mọi hộp thoại; chỉ render khi đang mở.
 * Đưa focus vào khi mở (`initialFocusRef`, hoặc ô nhập đầu tiên, hoặc nút đầu tiên), giữ Tab bên trong,
 * Escape và nền để đóng, trả focus về nút đã mở. `busy` khóa mọi cách đóng.
 */
export default function Modal({ labelledBy, className = '', busy = false, onClose, initialFocusRef, children }) {
  const dialogRef = useRef(null)
  // Đọc lúc render: khi effect chạy thì nút mở (ví dụ mục trong menu) có thể đã mất.
  const openerRef = useRef(undefined)
  if (openerRef.current === undefined) openerRef.current = document.activeElement
  const previousRef = useRef(null)
  const parkedRef = useRef(false)
  // Callback mới nhất, để render lại của component cha không chạy lại các effect focus.
  const latestRef = useRef(null)
  latestRef.current = { busy, onClose }

  const requestClose = (event) => {
    const { busy: isBusy, onClose: close } = latestRef.current
    if (canDismissModal({ busy: isBusy, isComposing: event?.isComposing })) close?.()
  }

  // Chỉ chạy khi mở và đóng.
  useLayoutEffect(() => {
    const items = getFocusable(dialogRef.current)
    const target = initialFocusRef?.current
      ?? items.find((el) => el.matches('input, select, textarea'))
      ?? items[0]
      ?? dialogRef.current
    target.focus()
  }, [])

  useEffect(() => {
    const dialog = dialogRef.current
    const onKeyDown = (event) => {
      if (event.key === 'Escape') {
        requestClose(event)
      } else if (event.key === 'Tab') {
        const items = getFocusable(dialog)
        const active = document.activeElement
        const target = getTabTarget({
          count: items.length,
          index: items.indexOf(active),
          preceding: items.filter((el) => el.compareDocumentPosition(active) & Node.DOCUMENT_POSITION_FOLLOWING).length,
          inside: dialog.contains(active),
          backward: event.shiftKey,
        })
        if (target === null) return
        event.preventDefault()
        ;(items[target] ?? dialog).focus()
      }
    }
    document.addEventListener('keydown', onKeyDown)
    return () => {
      document.removeEventListener('keydown', onKeyDown)
      const active = document.activeElement
      const opener = openerRef.current
      if ((!active || active === document.body || dialog.contains(active)) && opener?.isConnected) opener.focus?.()
    }
  }, [])

  // Nút đang focus bị khóa khi gửi, hoặc bị gỡ khỏi modal: không để focus rơi ra trang phía sau.
  useLayoutEffect(() => {
    const dialog = dialogRef.current
    const active = document.activeElement
    if (active && active !== document.body && !dialog.contains(active)) return
    const recovery = getFocusRecovery({
      busy,
      focusUsable: active === dialog || (dialog.contains(active) && !active.disabled),
      parked: parkedRef.current && active === dialog,
      previousUsable: isUsable(previousRef.current),
    })
    if (recovery === 'keep') return
    if (recovery === 'dialog') {
      previousRef.current = active
      parkedRef.current = true
      dialog.focus()
      return
    }
    const target = recovery === 'previous' ? previousRef.current : getFocusable(dialog)[0]
    previousRef.current = null
    parkedRef.current = false
    ;(target ?? dialog).focus()
  })

  return (
    <div
      className="modal-backdrop"
      role="presentation"
      onMouseDown={(event) => { if (event.target === event.currentTarget) event.preventDefault() }}
      onClick={(event) => { if (event.target === event.currentTarget) requestClose() }}
    >
      <div
        ref={dialogRef}
        className={`modal ${className}`.trim()}
        role="dialog"
        aria-modal="true"
        aria-labelledby={labelledBy}
        aria-busy={busy || undefined}
        tabIndex={-1}
      >
        {children}
      </div>
    </div>
  )
}
