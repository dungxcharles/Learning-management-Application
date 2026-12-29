import { STRINGS } from '../../../constants/strings.js'

/**
 * WeeklyClassesFigure — FE-WEL-11 §2 (#1)
 * 7s looping HTML/CSS timeline illustrating weekly materials, assignments, and Student view isolation.
 */
export default function WeeklyClassesFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.weekly

  return (
    <div className={`fig-canvas fig-weekly${active ? ' is-active' : ''}`}>
      <div className="fig-header">
        <div className="fig-title-group">
          <span className="fig-dot fig-dot--accent" />
          <span className="fig-title">{f.className}</span>
        </div>
        <span className="fig-pill fig-weekly-view-pill">{f.studentView}</span>
      </div>

      <div className="fig-weekly-cols">
        <div className="fig-weekly-col">
          <div className="fig-col-label">{f.weeks[0]}</div>
          <div className="fig-file-card">{f.w1Item}</div>
        </div>
        <div className="fig-weekly-col">
          <div className="fig-col-label">{f.weeks[1]}</div>
          <div className="fig-file-card">{f.w2Item}</div>
        </div>
        <div className="fig-weekly-col fig-weekly-col--active">
          <div className="fig-col-label">{f.weeks[2]}</div>
          <div className="fig-file-card fig-w3-slide">{f.slideFile}</div>
          <div className="fig-file-card fig-w3-reading">{f.readingFile}</div>
          <div className="fig-file-card fig-file-card--accent fig-w3-assign">
            <span>{f.assignmentTitle}</span>
            <span className="fig-mini-badge fig-mini-badge--warn">{f.dueBadge}</span>
          </div>
        </div>
      </div>

      <div className="fig-weekly-class-strip">
        <span className="fig-class-chip fig-class-chip--own">{f.ownClasses[0]}</span>
        <span className="fig-class-chip fig-class-chip--other">{f.otherClasses[0]}</span>
        <span className="fig-class-chip fig-class-chip--own">{f.ownClasses[1]}</span>
        <span className="fig-class-chip fig-class-chip--other">{f.otherClasses[1]}</span>
      </div>
    </div>
  )
}
