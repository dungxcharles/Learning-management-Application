import { SAMPLE_TESTIMONIALS } from '../../constants/sampleTestimonials.js'
import TestimonialCard from './TestimonialCard.jsx'
import { STRINGS } from '../../constants/strings.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * TestimonialsMarquee — ui-spec §6.1 (FE-WEL-07), FE-D-08
 * Two counter-scrolling infinite marquee rows (Teacher to left 120s, Student to right 140s).
 * Pauses on hover, smooth fade edges with mask-image.
 * Accessible with aria-labelledby and prefers-reduced-motion fallback.
 */
export default function TestimonialsMarquee() {
  const { title, description } = STRINGS.welcome.testimonials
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
      <div style={{ textAlign: 'center', maxWidth: '720px', margin: '0 auto 48px', padding: '0 var(--space-6)' }}>
        <h2
          id="testimonials-title"
          style={{
            fontSize: '36px',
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
            : 'linear-gradient(to right, transparent, black 6%, black 94%, transparent)',
          maskImage: prefersReduced
            ? 'none'
            : 'linear-gradient(to right, transparent, black 6%, black 94%, transparent)',
        }}
      >
        {/* Row 1: Teachers scrolling Left (120s) */}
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
              animation: prefersReduced ? 'none' : 'marqueeLeft 120s linear infinite',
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

        {/* Row 2: Students scrolling Right (140s) */}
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
              animation: prefersReduced ? 'none' : 'marqueeRight 140s linear infinite',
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

