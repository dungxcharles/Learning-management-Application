import AssetImage from '../../AssetImage.jsx'
import { STRINGS } from '../../../constants/strings.js'

/**
 * QuickQuizzesFigure — Authentic LearnClass QuizTakeView -> QuizResultView
 * 7s looping HTML/CSS timeline: clock pill, segmented strip, autosave, radio select, emerald 10.00/10 card.
 */
export default function QuickQuizzesFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.quick

  return (
    <div className={`fig-canvas fig-quick${active ? ' is-active' : ''}`}>
      {/* Real QuizTakeView Header */}
      <div className="fig-quiz-header">
        <div className="fig-quiz-header-left">
          <span className="fig-eyebrow-tag">{f.eyebrow}</span>
          <div className="fig-quiz-title">{f.quizTitle}</div>
          <div className="fig-quick-save-slot">
            <span className="fig-save-text fig-save-text--saving">{f.saving}</span>
            <span className="fig-save-text fig-save-text--saved">{f.saved}</span>
          </div>
        </div>
        <div className="fig-clock-pill">
          <AssetImage slot="ui-clock" alt="" width={13} height={13} />
          <span className="fig-clock-num">{f.timerStart}</span>
        </div>
      </div>

      {/* Real Segmented Progress Strip */}
      <div className="fig-quiz-strip">
        <span className="fig-quiz-seg fig-quiz-seg--1" />
        <span className="fig-quiz-seg fig-quiz-seg--2" />
      </div>

      {/* Question Card + Result Overlay */}
      <div className="fig-quick-stage">
        <div className="fig-quick-card">
          <div className="fig-q-meta">
            <span className="fig-q-num">{f.questionLabel}</span>
            <span className="fig-q-kind">{f.singleChoice}</span>
          </div>
          <div className="fig-question-text">{f.questionPrompt}</div>
          <div className="fig-options-list">
            {f.options.map((opt, idx) => (
              <div
                key={opt}
                className={`fig-option-row${idx === 0 ? ' fig-option-row--target' : ''}`}
              >
                <span className="fig-radio-dot" />
                <span>{opt}</span>
              </div>
            ))}
          </div>
          <span className="fig-fake-cursor" />
        </div>

        {/* Authentic QuizResultView Instant Score Card */}
        <div className="fig-score-pop">
          <span className="fig-score-icon">
            <AssetImage slot="ui-check-circle" alt="" width={24} height={24} />
          </span>
          <span className="fig-score-heading">{f.completedTitle}</span>
          <div className="fig-score-big-row">
            <span className="fig-score-big">{f.scoreValue}</span>
            <span className="fig-score-denom">{f.scoreOutOf}</span>
          </div>
          <span className="fig-score-meta">{f.scoreMeta}</span>
        </div>
      </div>
    </div>
  )
}
