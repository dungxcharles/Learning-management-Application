import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import AssetImage from './AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'

/**
 * DocumentRowMenu — FE-PL-05, INDEX.md
 * Accessible popover menu for document rows: Open, Preview, and (Teacher) Edit, Delete.
 */
export default function DocumentRowMenu({
  doc,
  isOpen,
  onToggle,
  onClose,
  canManage = false,
  onOpen,
  onPreview,
  onEdit,
  onDelete,
}) {
  const buttonRef = useRef(null)
  const menuRef = useRef(null)
  // FE-PL fix: menu bị .table-card (overflow:hidden, bo góc bảng) cắt når dòng
  // cuối — không đủ chỗ phía dưới thì lật menu lên trên (flip up).
  const [flipUp, setFlipUp] = useState(false)

  useLayoutEffect(() => {
    if (!isOpen || !buttonRef.current || !menuRef.current) return
    const btn = buttonRef.current.getBoundingClientRect()
    // Tổ tiên gần nhất có khả năng cắt (overflow:hidden) — đo theo nó, fallback viewport
    const clipper = buttonRef.current.closest('.table-card, .content-card, .page-panel')
    const clip = clipper ? clipper.getBoundingClientRect() : null
    const limitBottom = clip ? Math.min(clip.bottom, window.innerHeight) : window.innerHeight
    const limitTop = clip ? Math.max(clip.top, 0) : 0
    const menuH = menuRef.current.offsetHeight
    const spaceBelow = limitBottom - btn.bottom
    const spaceAbove = btn.top - limitTop
    setFlipUp(spaceBelow < menuH + 8 && spaceAbove > menuH + 8)
  }, [isOpen])

  useEffect(() => {
    if (!isOpen) return

    const handleOutsideClick = (e) => {
      if (
        menuRef.current &&
        !menuRef.current.contains(e.target) &&
        buttonRef.current &&
        !buttonRef.current.contains(e.target)
      ) {
        onClose()
      }
    }

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        onClose()
        buttonRef.current?.focus()
      } else if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault()
        const items = menuRef.current?.querySelectorAll('[role="menuitem"]')
        if (!items || items.length === 0) return
        const activeIdx = Array.from(items).indexOf(document.activeElement)
        let nextIdx = 0
        if (e.key === 'ArrowDown') {
          nextIdx = activeIdx < items.length - 1 ? activeIdx + 1 : 0
        } else {
          nextIdx = activeIdx > 0 ? activeIdx - 1 : items.length - 1
        }
        items[nextIdx]?.focus()
      }
    }

    document.addEventListener('mousedown', handleOutsideClick)
    document.addEventListener('keydown', handleKeyDown)

    return () => {
      document.removeEventListener('mousedown', handleOutsideClick)
      document.removeEventListener('keydown', handleKeyDown)
    }
  }, [isOpen, onClose])

  return (
    <div style={{ position: 'relative', display: 'inline-block' }}>
      <button
        ref={buttonRef}
        type="button"
        aria-label="Document options"
        aria-haspopup="menu"
        aria-expanded={isOpen}
        onClick={(e) => {
          e.stopPropagation()
          onToggle()
        }}
        style={{
          background: 'none',
          border: 'none',
          cursor: 'pointer',
          padding: '6px',
          borderRadius: 'var(--radius-sm)',
          color: 'var(--color-text-muted)',
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        <AssetImage slot="ui-more" alt="" width={16} height={16} />
      </button>

      {isOpen && (
        <div
          ref={menuRef}
          role="menu"
          aria-label="Document actions"
          style={{
            position: 'absolute',
            right: 0,
            ...(flipUp ? { bottom: 'calc(100% + 4px)' } : { top: 'calc(100% + 4px)' }),
            backgroundColor: 'var(--color-bg)',
            border: '1px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            boxShadow: 'var(--shadow-md)',
            minWidth: '140px',
            zIndex: 100,
            padding: '4px 0',
          }}
          onClick={(e) => e.stopPropagation()}
        >
          <button
            type="button"
            role="menuitem"
            style={menuItemStyle}
            onClick={() => {
              onClose()
              onOpen(doc)
            }}
          >
            {STRINGS.documents.menu.download}
          </button>

          <button
            type="button"
            role="menuitem"
            style={menuItemStyle}
            onClick={() => {
              onClose()
              onPreview(doc)
            }}
          >
            {STRINGS.documents.menu.preview}
          </button>

          {canManage && (
            <>
              <hr
                style={{
                  border: 'none',
                  borderTop: '1px solid var(--color-border)',
                  margin: '4px 0',
                }}
              />
              <button
                type="button"
                role="menuitem"
                style={menuItemStyle}
                onClick={() => {
                  onClose()
                  onEdit(doc)
                }}
              >
                {STRINGS.documents.menu.edit}
              </button>
              <button
                type="button"
                role="menuitem"
                style={{ ...menuItemStyle, color: 'var(--color-danger)' }}
                onClick={() => {
                  onClose()
                  onDelete(doc)
                }}
              >
                {STRINGS.documents.menu.delete}
              </button>
            </>
          )}
        </div>
      )}
    </div>
  )
}

const menuItemStyle = {
  display: 'block',
  width: '100%',
  textAlign: 'left',
  background: 'none',
  border: 'none',
  padding: '8px 16px',
  fontSize: '13px',
  color: 'var(--color-text)',
  cursor: 'pointer',
  fontFamily: 'inherit',
}
