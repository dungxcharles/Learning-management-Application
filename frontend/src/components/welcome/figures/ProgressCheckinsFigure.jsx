import AssetImage from '../../AssetImage.jsx'
import { STRINGS } from '../../../constants/strings.js'

/**
 * ProgressCheckinsFigure — Authentic LearnClass ProgressTab (Completion Bar + KPI Cards + Avatar Roster)
 * 7.5s looping HTML/CSS timeline matching real ProgressTab UI.
 */
export default function ProgressCheckinsFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.checkins

  return (
    <div className={`fig-canvas fig-checkins${active ? ' is-active' : ''}`}>
      {/* Header + Quizzes/Assignments TabStrip */}
      <div className="fig-progress-head">
        <div>
          <span className="fig-eyebrow-tag">{f.eyebrow}</span>
          <div className="fig-banner-title">{f.title}</div>
        </div>
        <div className="fig-tabstrip fig-tabstrip--tight">
          <span className="fig-tab-pill">
            <AssetImage slot="nav-quizzes" alt="" width={11} height={11} />
            <span>{f.tabs[0]}</span>
          </span>
          <span className="fig-tab-pill is-active">
            <AssetImage slot="nav-assignments" alt="" width={11} height={11} />
            <span>{f.tabs[1]}</span>
          </span>
        </div>
      </div>

      {/* Real Class Completion Rate Bar */}
      <div className="fig-rate-card">
        <div className="fig-rate-top">
          <span className="fig-rate-label">{f.rateLabel}</span>
          <span className="fig-mono-tag fig-rate-num">{f.rateEnd}</span>
        </div>
        <div className="fig-rate-track">
          <div className="fig-rate-fill" />
        </div>
      </div>

      {/* Real Color-Accented KPI Cards */}
      <div className="fig-kpi-grid">
        {f.kpis.map((kpi, idx) => (
          <div key={kpi.label} className={`fig-kpi-card fig-kpi-card--${kpi.tone}`} style={{ '--st-i': idx }}>
            <span className="fig-kpi-label">{kpi.label}</span>
            <span className={`fig-kpi-val fig-kpi-val--${kpi.tone}`}>{kpi.value}</span>
          </div>
        ))}
      </div>

      {/* Real Student Roster Table Rows */}
      <div className="fig-roster-card">
        {f.students.map((stu, idx) => (
          <div
            key={stu.name}
            className={`fig-roster-row${stu.tone === 'danger' ? ' fig-roster-row--alert' : ''}`}
            style={{ '--row-i': idx }}
          >
            <div className="fig-avatar-group">
              <span className="fig-avatar">{stu.initials}</span>
              <span className="fig-student-name">{stu.name}</span>
            </div>
            <div className="fig-roster-right">
              <span className={`fig-roster-score${stu.score === '—' ? ' is-empty' : ''}`}>
                {stu.score}
              </span>
              <span className={`fig-mini-badge fig-mini-badge--${stu.tone}`}>
                {stu.status}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
