import { STRINGS } from '../../../constants/strings.js'

/**
 * ExamReviewFigure — FE-WEL-11 §2 (#4)
 * 7s looping HTML/CSS timeline illustrating review notes fan-out, shuffled questions/options, and post-deadline review.
 */
export default function ExamReviewFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.exam

  return (
    <div className={`fig-canvas fig-exam${active ? ' is-active' : ''}`}>
      <div className="fig-header">
        <span className="fig-title">{f.notesTitle}</span>
        <span className="fig-mini-badge fig-mini-badge--danger fig-exam-deadline">
          {f.deadlinePassed}
        </span>
      </div>

      <div className="fig-notes-fan">
        {f.noteCards.map((note, idx) => (
          <div key={note} className={`fig-note-card fig-note-card--${idx}`}>
            {note}
          </div>
        ))}
      </div>

      <div className="fig-exam-list">
        {f.questions.map((q, idx) => {
          const isCorrect = idx !== 2
          return (
            <div key={q} className={`fig-exam-q fig-exam-q--${idx}`}>
              <span className="fig-exam-q-text">{q}</span>
              <span
                className={`fig-mini-badge fig-exam-review-badge ${
                  isCorrect ? 'fig-mini-badge--success' : 'fig-mini-badge--danger'
                }`}
              >
                {isCorrect ? f.correct : f.incorrect}
              </span>
            </div>
          )
        })}
      </div>
    </div>
  )
}
