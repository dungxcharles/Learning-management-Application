import StagedReveal from '../motion/StagedReveal.jsx'
import MediaSlot from '../MediaSlot.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

function TutorialRow({ item, index }) {
  const isReversed = index % 2 === 1
  const prefersReduced = usePrefersReducedMotion()
  const [rowRef, rowInView] = useInView({ threshold: 0.3, once: true })
  const [nearRef, isNear] = useInView({ threshold: 0, once: true, rootMargin: '100% 0px' })

  const setRefs = (el) => {
    rowRef.current = el
    nearRef.current = el
  }

  return (
    <div
      ref={setRefs}
      className={`tutorial-row${isReversed ? ' tutorial-row--reversed' : ''}${
        rowInView || prefersReduced ? ' is-in' : ''
      }`}
    >
      <div className="tutorial-row-copy">
        <span className="tutorial-row-num">{String(index + 1).padStart(2, '0')}</span>
        <h3 className="tutorial-row-title">{item.title}</h3>
        <p className="tutorial-row-desc">{item.description}</p>
      </div>

      <div className="tutorial-row-media">
        <MediaSlot
          slot={item.videoSlot}
          title={item.title}
          ariaLabel={item.title}
          controls
          autoPlay={!prefersReduced}
          isActive={!prefersReduced}
          preload={isNear ? 'metadata' : 'none'}
          threshold={0.5}
          style={{
            borderRadius: 'var(--radius-md)',
            border: '1px solid var(--color-border)',
            boxShadow: 'var(--shadow-lg)',
          }}
        />
      </div>
    </div>
  )
}

/**
 * TutorialRows — FE-WEL-14 §1, FE-D-31
 * 5 alternating walkthrough video rows (text-video / video-text) placed before FAQ.
 */
export default function TutorialRows() {
  const { eyebrow, titlePrefix, titleAccent, description } = STRINGS.welcome.tutorials
  const items = STRINGS.welcome.switcher.items

  return (
    <section id="tutorials" className="tutorials-section">
      <StagedReveal className="tutorials-header">
        <span className="mo-intro welcome-eyebrow-pill" style={{ '--d': 0 }}>
          {eyebrow}
        </span>
        <h2 className="mo-intro tutorials-title" style={{ '--d': 0.5 }}>
          {titlePrefix}{' '}
          <span className="welcome-heading-accent">{titleAccent}</span>
        </h2>
        <p className="mo-intro tutorials-desc" style={{ '--d': 1 }}>
          {description}
        </p>
      </StagedReveal>

      <div className="tutorials-list">
        {items.map((item, idx) => (
          <TutorialRow key={item.id} item={item} index={idx} />
        ))}
      </div>
    </section>
  )
}
