import { useRef, useState, useEffect } from 'react'
import StagedReveal from '../motion/StagedReveal.jsx'
import SplitText from '../motion/SplitText.jsx'
import Typewriter from '../motion/Typewriter.jsx'
import WeeklyClassesFigure from './figures/WeeklyClassesFigure.jsx'
import QuickQuizzesFigure from './figures/QuickQuizzesFigure.jsx'
import HomeworkProjectsFigure from './figures/HomeworkProjectsFigure.jsx'
import ExamReviewFigure from './figures/ExamReviewFigure.jsx'
import ProgressCheckinsFigure from './figures/ProgressCheckinsFigure.jsx'
import { STRINGS } from '../../constants/strings.js'
import { usePinnedSteps } from '../../hooks/usePinnedSteps.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

const FIGURE_COMPONENTS = [
  WeeklyClassesFigure,
  QuickQuizzesFigure,
  HomeworkProjectsFigure,
  ExamReviewFigure,
  ProgressCheckinsFigure,
]

function formatStepLabel(index, total) {
  const n = String(index + 1).padStart(2, '0')
  const t = String(total).padStart(2, '0')
  return STRINGS.welcome.showcase.stepLabel
    .replace('{n}', n)
    .replace('{total}', t)
}

/**
 * FigureShowcase — FE-WEL-11, FE-D-28
 * Pinned 5-step use-case showcase (text left, HTML/CSS animated figure right).
 * Replaces both FeatureSwitcher and UseCases at #features.
 */
export default function FigureShowcase() {
  const { tabs } = STRINGS.welcome.useCases
  const { typewriterPrefix, typewriterWords, typewriterAriaLabel } = STRINGS.welcome.statement
  const pinRef = useRef(null)
  const prefersReduced = usePrefersReducedMotion()
  const [isDesktopLarge, setIsDesktopLarge] = useState(false)
  const [tabVisible, setTabVisible] = useState(() =>
    typeof document !== 'undefined' ? !document.hidden : true
  )

  const isPinnedMode = isDesktopLarge && !prefersReduced

  useEffect(() => {
    if (typeof window === 'undefined') return
    const mq = window.matchMedia('(min-width: 1024px) and (min-height: 720px)')
    const update = () => setIsDesktopLarge(mq.matches)
    update()
    mq.addEventListener('change', update)
    return () => mq.removeEventListener('change', update)
  }, [])

  useEffect(() => {
    const onVis = () => setTabVisible(!document.hidden)
    document.addEventListener('visibilitychange', onVis)
    return () => document.removeEventListener('visibilitychange', onVis)
  }, [])

  const { activeIndex, scrollToStep } = usePinnedSteps(pinRef, tabs.length, {
    stepScroll: 0.7,
    stickTop: 84,
    enabled: isPinnedMode,
  })

  const handleKeyDown = (e, idx) => {
    let next = idx
    if (e.key === 'ArrowDown' || e.key === 'ArrowRight') {
      e.preventDefault()
      next = (idx + 1) % tabs.length
    } else if (e.key === 'ArrowUp' || e.key === 'ArrowLeft') {
      e.preventDefault()
      next = (idx - 1 + tabs.length) % tabs.length
    } else if (e.key === 'Home') {
      e.preventDefault()
      next = 0
    } else if (e.key === 'End') {
      e.preventDefault()
      next = tabs.length - 1
    } else {
      return
    }
    scrollToStep(next)
    const buttons = e.currentTarget.parentElement?.querySelectorAll('button[role="tab"]')
    buttons?.[next]?.focus()
  }

  return (
    <section id="features" className="figure-showcase-section">
      {/* Typewriter header replacing old Use Cases title/description (FE-D-35) */}
      <StagedReveal className="figure-showcase-header">
        <h2 className="mo-intro figure-showcase-title figure-showcase-typewriter-title" style={{ '--d': 0 }}>
          <span>{typewriterPrefix} </span>
          <span className="statement-typewriter-slot">
            <Typewriter words={typewriterWords} />
          </span>
        </h2>
      </StagedReveal>

      {isPinnedMode ? (
        <div
          ref={pinRef}
          className="figure-showcase-pin"
          style={{ '--step-count': tabs.length }}
        >
          <div className="figure-showcase-sticky">
            {/* Left column: vertical progress, step label, lead + bullets, step selector */}
            <div className="figure-showcase-left">
              <div className="figure-showcase-progress-wrap">
                <div className="figure-progress-rail" aria-hidden="true">
                  {tabs.map((tab, idx) => {
                    const state =
                      idx < activeIndex ? 'past' : idx === activeIndex ? 'current' : 'future'
                    return (
                      <span
                        key={tab.id}
                        className={`figure-progress-seg figure-progress-seg--${state}`}
                      >
                        {state === 'current' && <span className="figure-progress-fill" />}
                      </span>
                    )
                  })}
                </div>

                <div className="figure-showcase-copy">
                  <div className="figure-step-meta">
                    <span className="figure-step-counter">
                      {formatStepLabel(activeIndex, tabs.length)}
                    </span>
                    <span className="figure-step-name">{tabs[activeIndex]?.name}</span>
                  </div>

                  <div className="figure-copy-stage">
                    {tabs.map((tab, idx) => {
                      const isActive = idx === activeIndex
                      return (
                        <div
                          key={tab.id}
                          className={`figure-copy-panel${isActive ? ' is-active' : ''}`}
                          aria-hidden={!isActive}
                        >
                          <h3 className="figure-lead">
                            <SplitText
                              key={`${tab.id}-${isActive ? 'on' : 'off'}`}
                              text={tab.lead}
                              trigger="manual"
                              active={isActive}
                            />
                          </h3>
                          <ul className="figure-bullets">
                            {tab.bullets.map((b) => (
                              <li key={b} className="figure-bullet-item">
                                <span className="figure-bullet-dot" aria-hidden="true" />
                                <span>{b}</span>
                              </li>
                            ))}
                          </ul>
                        </div>
                      )
                    })}
                  </div>

                  {/* Step navigation list (role="tablist") */}
                  <div
                    role="tablist"
                    aria-label={typewriterAriaLabel}
                    className="figure-step-nav"
                  >
                    {tabs.map((tab, idx) => {
                      const isSelected = idx === activeIndex
                      return (
                        <button
                          key={tab.id}
                          type="button"
                          role="tab"
                          aria-selected={isSelected}
                          aria-current={isSelected ? 'step' : undefined}
                          tabIndex={isSelected ? 0 : -1}
                          className={`figure-step-btn${isSelected ? ' is-active' : ''}`}
                          onClick={() => scrollToStep(idx)}
                          onKeyDown={(e) => handleKeyDown(e, idx)}
                        >
                          <span className="figure-step-btn-num">
                            {String(idx + 1).padStart(2, '0')}
                          </span>
                          <span>{tab.name}</span>
                        </button>
                      )
                    })}
                  </div>
                </div>
              </div>
            </div>

            {/* Right column: 4:3 stacked figures */}
            <div className="figure-showcase-right" aria-hidden="true">
              <div className="figure-stage-frame">
                {FIGURE_COMPONENTS.map((FigureComp, idx) => {
                  const isActive = idx === activeIndex
                  return (
                    <div
                      key={tabs[idx]?.id || idx}
                      className={`figure-stage-layer${isActive ? ' is-active' : ''}`}
                    >
                      <FigureComp active={isActive && tabVisible} />
                    </div>
                  )
                })}
              </div>
            </div>
          </div>
        </div>
      ) : (
        /* Responsive / Reduced-motion stacked fallback */
        <div className="figure-showcase-stacked">
          {tabs.map((tab, idx) => {
            const FigureComp = FIGURE_COMPONENTS[idx]
            return (
              <div key={tab.id} className="figure-stacked-item">
                <div className="figure-stacked-copy">
                  <div className="figure-step-meta">
                    <span className="figure-step-counter">
                      {formatStepLabel(idx, tabs.length)}
                    </span>
                    <span className="figure-step-name">{tab.name}</span>
                  </div>
                  <h3 className="figure-lead">{tab.lead}</h3>
                  <ul className="figure-bullets">
                    {tab.bullets.map((b) => (
                      <li key={b} className="figure-bullet-item">
                        <span className="figure-bullet-dot" aria-hidden="true" />
                        <span>{b}</span>
                      </li>
                    ))}
                  </ul>
                </div>
                <div className="figure-stage-frame figure-stage-frame--stacked" aria-hidden="true">
                  {FigureComp && <FigureComp active={!prefersReduced && tabVisible} />}
                </div>
              </div>
            )
          })}
        </div>
      )}
    </section>
  )
}
