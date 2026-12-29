import { useState } from 'react'
import AssetImage from '../AssetImage.jsx'
import DrawnUnderline from './DrawnUnderline.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * Faq — ui-spec §6.1 (FE-WEL-05, FE-WEL-16, FE-D-35)
 * Accordion with 8 questions and decorated section header.
 */
export default function Faq() {
  const { eyebrow, titlePrefix, titleAccent, description, items } = STRINGS.welcome.faq
  const [openIndex, setOpenIndex] = useState(null)

  const toggle = (idx) => {
    setOpenIndex(openIndex === idx ? null : idx)
  }

  return (
    <section
      id="faq"
      className="welcome-section welcome-faq-section"
      style={{
        padding: '80px var(--space-6)',
        maxWidth: '880px',
        margin: '0 auto',
        scrollMarginTop: '80px',
      }}
    >
      <div style={{ textAlign: 'center', marginBottom: '56px' }}>
        <span className="welcome-eyebrow-pill">{eyebrow}</span>
        <h2
          style={{
            fontSize: 'clamp(30px, 4vw, 38px)',
            fontWeight: 800,
            letterSpacing: '-0.025em',
            margin: '0 0 var(--space-3)',
            color: 'var(--color-text)',
          }}
        >
          {titlePrefix}{' '}
          <DrawnUnderline>
            <span className="welcome-heading-accent">{titleAccent}</span>
          </DrawnUnderline>
        </h2>
        <p style={{ fontSize: '17px', color: 'var(--color-text-muted)', margin: 0 }}>
          {description}
        </p>
      </div>

      <div
        className="faq-list"
        style={{
          display: 'flex',
          flexDirection: 'column',
          borderTop: '1px solid var(--color-border)',
        }}
      >
        {items.map((item, idx) => {
          const isOpen = openIndex === idx
          const answerId = `faq-answer-${idx}`
          const headerId = `faq-header-${idx}`

          return (
            <div
              key={idx}
              style={{
                borderBottom: '1px solid var(--color-border)',
                transition: 'background-color var(--dur-fast)',
              }}
            >
              <button
                type="button"
                id={headerId}
                aria-expanded={isOpen}
                aria-controls={answerId}
                onClick={() => toggle(idx)}
                style={{
                  width: '100%',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: '24px 0',
                  background: 'none',
                  border: 'none',
                  textAlign: 'left',
                  cursor: 'pointer',
                  color: 'var(--color-text)',
                  fontSize: '18px',
                  fontWeight: 600,
                }}
              >
                <span>{item.q}</span>
                <span
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    transform: isOpen ? 'rotate(180deg)' : 'rotate(0deg)',
                    transition: 'transform 250ms ease',
                    flexShrink: 0,
                    marginLeft: 'var(--space-4)',
                  }}
                >
                  <AssetImage slot="ui-chevron-down" alt="" width={16} height={16} />
                </span>
              </button>

              <div
                id={answerId}
                role="region"
                aria-labelledby={headerId}
                style={{
                  maxHeight: isOpen ? '160px' : '0px',
                  opacity: isOpen ? 1 : 0,
                  overflow: 'hidden',
                  transition: 'max-height 250ms ease, opacity 250ms ease',
                }}
              >
                <p
                  className="faq-answer-text"
                  style={{
                    margin: '0 0 24px',
                    color: 'var(--color-text-muted)',
                    fontSize: '15px',
                    lineHeight: 1.6,
                  }}
                >
                  {item.a}
                </p>
              </div>
            </div>
          )
        })}
      </div>
    </section>
  )
}

