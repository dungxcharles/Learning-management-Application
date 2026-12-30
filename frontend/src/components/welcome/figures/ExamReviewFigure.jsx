import AssetImage from '../../AssetImage.jsx'
import { STRINGS } from '../../../constants/strings.js'

/**
 * ExamReviewFigure — Authentic LearnClass Documents Chips + Shuffle + Post-Deadline Question Breakdown
 * 7.5s looping HTML/CSS timeline matching real DocumentsTab & QuizResultView UI.
 */
export default function ExamReviewFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.exam

  return (
    <div className={`fig-canvas fig-exam${active ? ' is-active' : ''}`}>
      {/* Header */}
      <div className="fig-app-banner fig-app-banner--compact">
        <div className="fig-banner-top">
          <span className="fig-eyebrow-tag">{f.eyebrow}</span>
          <span className="fig-mini-badge fig-mini-badge--danger fig-exam-deadline">
            {f.deadlinePassed}
          </span>
        </div>
        <div className="fig-banner-title">{f.notesTitle}</div>
      </div>

      {/* Real Document File Chips + Shuffle Tag */}
      <div className="fig-exam-docs-row">
        {f.noteCards.map((doc, idx) => (
          <div key={doc.name} className={`fig-doc-chip fig-doc-chip--${idx}`}>
            <AssetImage slot={doc.slot} alt="" width={14} height={14} />
            <span>{doc.name}</span>
          </div>
        ))}
        <span className="fig-mini-badge fig-mini-badge--accent fig-exam-shuffle-pill">
          {f.shuffleLabel}
        </span>
      </div>

      {/* Real Question Breakdown Card */}
      <div className="fig-exam-breakdown">
        <div className="fig-exam-breakdown-head">{f.reviewTitle}</div>
        <div className="fig-exam-list">
          {f.questions.map((q, idx) => (
            <div
              key={q.label}
              className={`fig-exam-q fig-exam-q--${idx} ${
                q.correct ? 'fig-exam-q--ok' : 'fig-exam-q--bad'
              }`}
            >
              <div className="fig-exam-q-left">
                <span className="fig-mono-tag">{q.label}</span>
                <span className="fig-exam-q-text">{q.text}</span>
              </div>
              <span
                className={`fig-mini-badge fig-exam-review-badge ${
                  q.correct ? 'fig-mini-badge--success' : 'fig-mini-badge--danger'
                }`}
              >
                {q.correct ? f.correct : f.incorrect}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
