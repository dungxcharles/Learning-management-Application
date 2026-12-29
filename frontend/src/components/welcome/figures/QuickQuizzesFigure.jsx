import { STRINGS } from '../../../constants/strings.js'

/**
 * QuickQuizzesFigure — FE-WEL-11 §2 (#2)
 * 7s looping HTML/CSS timeline illustrating timed quiz, SVG countdown ring, autosave, and instant score pop.
 */
export default function QuickQuizzesFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.quick

  return (
    <div className={`fig-canvas fig-quick${active ? ' is-active' : ''}`}>
      <div className="fig-header">
        <span className="fig-mono-tag">{f.questionLabel}</span>
        <div className="fig-quick-status">
          <span className="fig-save-pill fig-save-pill--saving">{f.saving}</span>
          <span className="fig-save-pill fig-save-pill--saved">{f.saved}</span>
          <div className="fig-timer-wrap">
            <svg className="fig-timer-svg" viewBox="0 0 36 36" width="28" height="28">
              <circle className="fig-timer-track" cx="18" cy="18" r="15" />
              <circle className="fig-timer-ring" cx="18" cy="18" r="15" />
            </svg>
            <span className="fig-mono-tag">{f.timerStart}</span>
          </div>
        </div>
      </div>

      <div className="fig-quick-stage">
        <div className="fig-quick-card">
          <div className="fig-question-text">{f.questionPrompt}</div>
          <div className="fig-options-list">
            {f.options.map((opt, idx) => (
              <div
                key={opt}
                className={`fig-option-row${idx === 1 ? ' fig-option-row--target' : ''}`}
              >
                <span className="fig-radio-dot" />
                <span>{opt}</span>
              </div>
            ))}
          </div>
          <span className="fig-fake-cursor" />
        </div>

        <div className="fig-score-pop">
          <span className="fig-score-label">{f.scoreLabel}</span>
          <span className="fig-score-value">{f.scoreValue}</span>
        </div>
      </div>
    </div>
  )
}
