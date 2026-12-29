import { STRINGS } from '../../../constants/strings.js'

/**
 * ProgressCheckinsFigure — FE-WEL-11 §2 (#5)
 * 7s looping HTML/CSS timeline illustrating completion count, stat bars, and highlighting students who need help.
 */
export default function ProgressCheckinsFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.checkins

  return (
    <div className={`fig-canvas fig-checkins${active ? ' is-active' : ''}`}>
      <div className="fig-header">
        <span className="fig-title">{f.completedLabel}</span>
        <span className="fig-mono-tag fig-checkins-counter">
          <span className="fig-counter-start">{f.counterStart}</span>
          <span className="fig-counter-end">{f.counterEnd}</span>
        </span>
      </div>

      <div className="fig-stats-row">
        {f.stats.map((st, idx) => (
          <div key={st.label} className="fig-stat-card" style={{ '--bar-pct': `${st.pct}%`, '--st-i': idx }}>
            <span className="fig-stat-label">{st.label}</span>
            <span className="fig-stat-value">{st.value}</span>
            <div className="fig-stat-track">
              <div className="fig-stat-fill" />
            </div>
          </div>
        ))}
      </div>

      <div className="fig-student-rows">
        {f.students.map((stu, idx) => (
          <div
            key={stu.name}
            className={`fig-student-row${stu.done ? ' fig-student-row--done' : ' fig-student-row--missing'}`}
            style={{ '--row-i': idx }}
          >
            <span className="fig-student-name">{stu.name}</span>
            <div className="fig-student-right">
              <span className="fig-student-score">{stu.score}</span>
              <span
                className={`fig-mini-badge ${
                  stu.done ? 'fig-mini-badge--success fig-badge-flip' : 'fig-mini-badge--warn'
                }`}
              >
                {stu.done ? f.completedLabel : f.notCompletedLabel}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
