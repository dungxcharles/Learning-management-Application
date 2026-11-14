import { useState } from 'react'
import DrawnUnderline from './DrawnUnderline.jsx'
import MediaSlot from '../MediaSlot.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * FeatureSwitcher — ui-spec §6.1 (FE-WEL-02)
 * Left column radio selector + right column content & video with cross-fade.
 */
export default function FeatureSwitcher() {
  const { titlePrefix, titleAccent, description, label, items } = STRINGS.welcome.switcher
  const [selectedIndex, setSelectedIndex] = useState(0)
  const [fadeState, setFadeState] = useState(true)

  const activeItem = items[selectedIndex] || items[0]

  const selectItem = (index) => {
    if (index === selectedIndex) return
    setFadeState(false)
    setTimeout(() => {
      setSelectedIndex(index)
      setFadeState(true)
    }, 120)
  }

  const handleKeyDown = (e, index) => {
    if (e.key === 'ArrowDown' || e.key === 'ArrowRight') {
      e.preventDefault()
      const next = (index + 1) % items.length
      selectItem(next)
    } else if (e.key === 'ArrowUp' || e.key === 'ArrowLeft') {
      e.preventDefault()
      const prev = (index - 1 + items.length) % items.length
      selectItem(prev)
    }
  }

  return (
    <section
      id="features"
      className="welcome-section welcome-switcher-section"
      style={{
        padding: '80px var(--space-6)',
        maxWidth: '1200px',
        margin: '0 auto',
        scrollMarginTop: '80px',
      }}
    >
      <div style={{ textAlign: 'center', maxWidth: '720px', margin: '0 auto 60px' }}>
        <h2
          style={{
            fontSize: '38px',
            fontWeight: 800,
            letterSpacing: '-0.02em',
            margin: '0 0 var(--space-3)',
            color: 'var(--color-text)',
          }}
        >
          {titlePrefix} <DrawnUnderline>{titleAccent}</DrawnUnderline>
        </h2>
        <p style={{ fontSize: '17px', color: 'var(--color-text-muted)', margin: 0 }}>
          {description}
        </p>
      </div>

      <div
        className="switcher-grid"
        style={{
          display: 'grid',
          gridTemplateColumns: 'minmax(280px, 340px) 1fr',
          gap: 'var(--space-8)',
          backgroundColor: 'var(--color-bg)',
          borderRadius: 'var(--radius-xl)',
          border: '1px solid var(--color-border)',
          padding: 'var(--space-8)',
          boxShadow: 'var(--shadow-lg)',
        }}
      >
        {/* Left Column: Radio Group */}
        <div
          role="radiogroup"
          aria-label={label}
          style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}
        >
          <span
            style={{
              fontSize: '12px',
              fontWeight: 700,
              textTransform: 'uppercase',
              color: 'var(--color-text-faint)',
              letterSpacing: '0.05em',
              marginBottom: 'var(--space-1)',
            }}
          >
            {label}
          </span>

          {items.map((item, idx) => {
            const isSelected = idx === selectedIndex
            return (
              <button
                key={item.id}
                type="button"
                role="radio"
                aria-checked={isSelected}
                tabIndex={isSelected ? 0 : -1}
                onClick={() => selectItem(idx)}
                onKeyDown={(e) => handleKeyDown(e, idx)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 'var(--space-3)',
                  padding: '16px 20px',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid',
                  borderColor: isSelected ? 'var(--color-accent)' : 'var(--color-border)',
                  backgroundColor: isSelected ? 'var(--color-accent-tint)' : 'var(--color-surface)',
                  color: isSelected ? 'var(--color-accent-hover)' : 'var(--color-text)',
                  fontWeight: isSelected ? 600 : 500,
                  fontSize: '15px',
                  textAlign: 'left',
                  cursor: 'pointer',
                  transition: 'all var(--dur-fast)',
                }}
              >
                <span
                  style={{
                    width: '18px',
                    height: '18px',
                    borderRadius: '50%',
                    border: '2px solid',
                    borderColor: isSelected ? 'var(--color-accent)' : 'var(--color-text-faint)',
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0,
                  }}
                  aria-hidden="true"
                >
                  {isSelected && (
                    <span
                      style={{
                        width: '8px',
                        height: '8px',
                        borderRadius: '50%',
                        backgroundColor: 'var(--color-accent)',
                      }}
                    />
                  )}
                </span>
                <span>{item.label}</span>
              </button>
            )
          })}
        </div>

        {/* Right Column: Title, Description & Video Media */}
        <div
          style={{
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'space-between',
            opacity: fadeState ? 1 : 0,
            transform: fadeState ? 'translateY(0)' : 'translateY(6px)',
            transition: 'opacity 200ms ease, transform 200ms ease',
          }}
        >
          <div style={{ marginBottom: 'var(--space-6)' }}>
            <h3
              style={{
                fontSize: '24px',
                fontWeight: 700,
                color: 'var(--color-text)',
                margin: '0 0 var(--space-2)',
              }}
            >
              {activeItem.title}
            </h3>
            <p
              style={{
                fontSize: '15px',
                color: 'var(--color-text-muted)',
                lineHeight: 1.6,
                margin: 0,
              }}
            >
              {activeItem.description}
            </p>
          </div>

          <MediaSlot
            slot={activeItem.videoSlot}
            title={activeItem.title}
          />
        </div>
      </div>
    </section>
  )
}

