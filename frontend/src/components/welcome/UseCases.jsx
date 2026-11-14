import { useState } from 'react'
import { Link } from 'react-router-dom'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * UseCases — ui-spec §6.1 (FE-WEL-04)
 * Tabbed section displaying use cases with orange CSS bullets and artwork.
 */
export default function UseCases() {
  const { title, description, prompt, cta, tabs } = STRINGS.welcome.useCases
  const [activeTab, setActiveTab] = useState(0)
  const [fadeState, setFadeState] = useState(true)

  const currentTab = tabs[activeTab] || tabs[0]

  const switchTab = (index) => {
    if (index === activeTab) return
    setFadeState(false)
    setTimeout(() => {
      setActiveTab(index)
      setFadeState(true)
    }, 120)
  }

  const handleKeyDown = (e, idx) => {
    if (e.key === 'ArrowDown' || e.key === 'ArrowRight') {
      e.preventDefault()
      switchTab((idx + 1) % tabs.length)
    } else if (e.key === 'ArrowUp' || e.key === 'ArrowLeft') {
      e.preventDefault()
      switchTab((idx - 1 + tabs.length) % tabs.length)
    }
  }

  return (
    <section
      id="use-cases"
      className="welcome-section welcome-usecases-section"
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
          {title}
        </h2>
        <p style={{ fontSize: '17px', color: 'var(--color-text-muted)', margin: 0 }}>
          {description}
        </p>
      </div>

      <div
        className="usecases-container"
        style={{
          display: 'grid',
          gridTemplateColumns: 'minmax(260px, 320px) 1fr',
          gap: 'var(--space-8)',
          backgroundColor: 'var(--color-bg)',
          borderRadius: 'var(--radius-xl)',
          border: '1px solid var(--color-border)',
          padding: 'var(--space-8)',
          boxShadow: 'var(--shadow-md)',
          marginBottom: 'var(--space-8)',
        }}
      >
        {/* Left Column: Tab List */}
        <div
          role="tablist"
          aria-label={title}
          style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}
        >
          {tabs.map((tab, idx) => {
            const isSelected = idx === activeTab
            return (
              <button
                key={tab.id}
                type="button"
                role="tab"
                aria-selected={isSelected}
                tabIndex={isSelected ? 0 : -1}
                onClick={() => switchTab(idx)}
                onKeyDown={(e) => handleKeyDown(e, idx)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 'var(--space-3)',
                  padding: '14px 18px',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid',
                  borderColor: isSelected ? 'var(--color-accent)' : 'transparent',
                  backgroundColor: isSelected ? 'var(--color-accent-tint)' : 'transparent',
                  color: isSelected ? 'var(--color-accent-hover)' : 'var(--color-text)',
                  fontWeight: isSelected ? 600 : 500,
                  fontSize: '15px',
                  textAlign: 'left',
                  cursor: 'pointer',
                  transition: 'all var(--dur-fast)',
                }}
              >
                <AssetImage slot={tab.slot} alt="" width={20} height={20} />
                <span>{tab.name}</span>
              </button>
            )
          })}
        </div>

        {/* Right Column: Tab Content */}
        <div
          role="tabpanel"
          style={{
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'space-between',
            gap: 'var(--space-6)',
            opacity: fadeState ? 1 : 0,
            transform: fadeState ? 'translateY(0)' : 'translateY(6px)',
            transition: 'opacity 200ms ease, transform 200ms ease',
          }}
        >
          <div>
            <h3
              style={{
                fontSize: '22px',
                fontWeight: 700,
                color: 'var(--color-text)',
                margin: '0 0 var(--space-4)',
              }}
            >
              {currentTab.lead}
            </h3>

            <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
              {currentTab.bullets.map((bullet, i) => (
                <li
                  key={i}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 'var(--space-3)',
                    fontSize: '15px',
                    color: 'var(--color-text-muted)',
                  }}
                >
                  <span
                    style={{
                      width: '7px',
                      height: '7px',
                      borderRadius: '50%',
                      backgroundColor: 'var(--color-accent)',
                      display: 'inline-block',
                      flexShrink: 0,
                    }}
                    aria-hidden="true"
                  />
                  <span>{bullet}</span>
                </li>
              ))}
            </ul>
          </div>

          <div style={{ borderRadius: 'var(--radius-lg)', overflow: 'hidden' }}>
            <AssetImage
              slot={currentTab.artSlot}
              alt={currentTab.name}
              style={{ width: '100%', aspectRatio: '16/10', display: 'block' }}
            />
          </div>
        </div>
      </div>

      {/* Bottom Callout */}
      <div style={{ textAlign: 'center', fontSize: '16px', color: 'var(--color-text-muted)' }}>
        <span>{prompt}{' '}</span>
        <Link
          to="/register"
          style={{
            color: 'var(--color-accent)',
            fontWeight: 600,
            textDecoration: 'underline',
          }}
        >
          {cta}
        </Link>
      </div>
    </section>
  )
}

