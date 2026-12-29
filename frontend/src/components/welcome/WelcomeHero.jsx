import { Link } from 'react-router-dom'
import FloatingChip from './FloatingChip.jsx'
import StagedReveal from '../motion/StagedReveal.jsx'
import SplitText from '../motion/SplitText.jsx'
import DrawnUnderline from './DrawnUnderline.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * WelcomeHero — ui-spec §6.1 (FE-WEL-01, FE-WEL-08 §3, FE-WEL-10 §2, FE-D-34)
 * Centered 100vh Hero over immediate smoke background:
 * 0ms smoke ready -> 200ms SplitText title + frosted scrim -> 850-950ms desc, strong-magnet CTA & upper chips
 * -> 1350ms fixed WelcomeNavbar reveals last.
 */
export default function WelcomeHero() {
  const { titleLine1, titleLine2Prefix, titleAccent, description, cta, chips } = STRINGS.welcome.hero

  // 6 chips clustered in the upper half and closer to .hero-copy without overlapping text (FE-D-34)
  const chipPositions = [
    { top: '16%', left: 'max(32px, calc(50% - 540px))', duration: 7, delay: 0 },
    { top: '35%', left: 'max(48px, calc(50% - 590px))', duration: 8, delay: 1.2 },
    { top: '54%', left: 'max(36px, calc(50% - 520px))', duration: 6.5, delay: 0.5 },
    { top: '17%', right: 'max(32px, calc(50% - 545px))', duration: 7.5, delay: 1.8 },
    { top: '36%', right: 'max(48px, calc(50% - 585px))', duration: 8.5, delay: 0.8 },
    { top: '55%', right: 'max(40px, calc(50% - 515px))', duration: 7.2, delay: 2.1 },
  ]

  return (
    <div className="welcome-hero-wrap">
      {/* Floating decorative chips around upper hero (hidden < 1280px in CSS) */}
      <div className="hero-chips-container" aria-hidden="true">
        {chips.map((chip, idx) => {
          const pos = chipPositions[idx] || {}
          return (
            <FloatingChip
              key={chip.id}
              id={chip.id}
              slot={chip.slot}
              label={chip.label}
              rotate={chip.rotate}
              duration={pos.duration}
              delay={pos.delay}
              introDelayMs={920 + idx * 60}
              style={{
                top: pos.top,
                left: pos.left,
                right: pos.right,
              }}
            />
          )
        })}
      </div>

      <header className="welcome-hero">
        <StagedReveal trigger="mount" className="hero-copy">
          <h1 className="hero-statement-title">
            <span className="hero-title-line">
              <SplitText text={titleLine1} trigger="mount" delay={200} />
            </span>
            <span className="hero-title-line">
              <SplitText text={titleLine2Prefix} trigger="mount" delay={520} />{' '}
              <DrawnUnderline delay={780}>
                <SplitText
                  text={titleAccent}
                  trigger="mount"
                  delay={600}
                  className="hero-title-accent"
                />
              </DrawnUnderline>
            </span>
          </h1>

          <p className="hero-statement-desc mo-intro" style={{ animationDelay: '850ms' }}>
            {description}
          </p>

          {/* Outer wrapper runs intro entrance so inner Link transform is free for PointerFx magnet-strong */}
          <div className="hero-cta-wrap mo-intro-cta" style={{ animationDelay: '950ms' }}>
            <Link
              to="/register"
              className="btn btn-primary hero-cta-btn"
              data-fx="magnet-strong"
            >
              {cta}
            </Link>
          </div>
        </StagedReveal>
      </header>
    </div>
  )
}
