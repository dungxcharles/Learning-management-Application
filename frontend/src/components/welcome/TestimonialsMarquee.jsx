import { SAMPLE_TESTIMONIALS } from '../../constants/sampleTestimonials.js'
import TestimonialCard from './TestimonialCard.jsx'
import DrawnUnderline from './DrawnUnderline.jsx'
import { STRINGS } from '../../constants/strings.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * TestimonialsMarquee — ui-spec §6.1 (FE-WEL-07, FE-WEL-16), FE-D-08, FE-D-35
 * Two counter-scrolling infinite marquee rows with decorated heading.
 */
export default function TestimonialsMarquee() {
  const { eyebrow, titlePrefix, titleAccent, description } = STRINGS.welcome.testimonials
  const prefersReduced = usePrefersReducedMotion()

  const teachers = SAMPLE_TESTIMONIALS.filter((t) => t.group === 'teacher')
  const students = SAMPLE_TESTIMONIALS.filter((t) => t.group === 'student')

  return (
    <section
      id="testimonials"
      aria-labelledby="testimonials-title"
      className="welcome-section welcome-testimonials-section"
      style={{
        padding: '60px 0 80px',
        overflow: 'hidden',
        position: 'relative',
        scrollMarginTop: '80px',
      }}
    >
      <div style={{ textAlign: 'center', maxWidth: '760px', margin: '0 auto 48px', padding: '0 var(--space-6)' }}>
        <span className="welcome-eyebrow-pill">{eyebrow}</span>
        <h2
          id="testimonials-title"
          style={{
            fontSize: 'clamp(30px, 4vw, 40px)',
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
        <p style={{ fontSize: '17px', color: 'var(--color-text-muted)', margin: 0, lineHeight: 1.6 }}>
          {description}
        </p>
      </div>

      {/* Marquee Container with edge gradients */}
      <div
        className="marquee-container"
        style={{
          display: 'flex',
          flexDirection: 'column',
          gap: 'var(--space-5)',
          width: '100%',
          overflow: prefersReduced ? 'auto' : 'hidden',
          WebkitMaskImage: prefersReduced
            ? 'none'
            : 'linear-gradient(to right, transparent, black 15%, black 85%, transparent)',
          maskImage: prefersReduced
            ? 'none'
            : 'linear-gradient(to right, transparent, black 15%, black 85%, transparent)',
        }}
      >
        {/* Row 1: Teachers scrolling Left (103s) (FE-WEL-08 §4.3) */}
        <div
          className="marquee-row marquee-row-left"
          style={{
            display: 'flex',
            overflow: prefersReduced ? 'auto' : 'hidden',
            width: '100%',
          }}
        >
          <div
            className="marquee-track marquee-track-left"
            style={{
              display: 'flex',
              gap: 'var(--space-5)',
              width: prefersReduced ? 'max-content' : 'max-content',
              animation: prefersReduced ? 'none' : 'marqueeLeft 103s linear infinite',
            }}
          >
            {teachers.map((item, idx) => (
              <TestimonialCard key={`t-${item.id}`} item={item} index={idx} />
            ))}
            {!prefersReduced &&
              teachers.map((item, idx) => (
                <div key={`t-dup-${item.id}`} aria-hidden="true">
                  <TestimonialCard item={item} index={idx} />
                </div>
              ))}
          </div>
        </div>

        {/* Row 2: Students scrolling Right (120s) (FE-WEL-08 §4.3) */}
        <div
          className="marquee-row marquee-row-right"
          style={{
            display: 'flex',
            overflow: prefersReduced ? 'auto' : 'hidden',
            width: '100%',
          }}
        >
          <div
            className="marquee-track marquee-track-right"
            style={{
              display: 'flex',
              gap: 'var(--space-5)',
              width: prefersReduced ? 'max-content' : 'max-content',
              animation: prefersReduced ? 'none' : 'marqueeRight 120s linear infinite',
            }}
          >
            {students.map((item, idx) => (
              <TestimonialCard key={`s-${item.id}`} item={item} index={idx} />
            ))}
            {!prefersReduced &&
              students.map((item, idx) => (
                <div key={`s-dup-${item.id}`} aria-hidden="true">
                  <TestimonialCard item={item} index={idx} />
                </div>
              ))}
          </div>
        </div>
      </div>
    </section>
  )
}

