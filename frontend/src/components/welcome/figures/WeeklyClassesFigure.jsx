import AssetImage from '../../AssetImage.jsx'
import { STRINGS } from '../../../constants/strings.js'

const TAB_SLOTS = ['nav-stream', 'nav-documents', 'nav-quizzes', 'nav-assignments']

/**
 * WeeklyClassesFigure — Authentic LearnClass Class Hero + TabStrip + Chronological Stream
 * 7s looping HTML/CSS animation matching actual ClassDetailPage & StreamTab UI.
 */
export default function WeeklyClassesFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.weekly

  return (
    <div className={`fig-canvas fig-weekly${active ? ' is-active' : ''}`}>
      {/* Real LearnClass Class Hero Banner */}
      <div className="fig-app-banner">
        <div className="fig-banner-top">
          <span className="fig-eyebrow-tag">{f.eyebrow}</span>
          <span className="fig-code-pill">
            <span>{f.joinCode}</span>
            <AssetImage slot="ui-copy" alt="" width={11} height={11} />
          </span>
        </div>
        <div className="fig-banner-title">{f.className}</div>
      </div>

      {/* Real LearnClass TabStrip */}
      <div className="fig-tabstrip">
        {f.tabs.map((label, idx) => (
          <span key={label} className={`fig-tab-pill${idx === 0 ? ' is-active' : ''}`}>
            <AssetImage slot={TAB_SLOTS[idx]} alt="" width={12} height={12} />
            <span>{label}</span>
          </span>
        ))}
      </div>

      {/* Real Chronological Stream Items */}
      <div className="fig-stream-list">
        {f.stream.map((item, idx) => (
          <div key={item.title} className={`fig-stream-group fig-stream-item--${idx}`}>
            <span className="fig-stream-date">{item.date}</span>
            <div className="fig-stream-card">
              <span className={`fig-type-pill fig-type-pill--${item.tone}`}>
                <span className="fig-type-dot" />
                {item.type}
              </span>
              <span className="fig-stream-title">{item.title}</span>
              <span className="fig-stream-meta">{item.meta}</span>
            </div>
          </div>
        ))}
      </div>

      {/* Student View Class Isolation Strip */}
      <div className="fig-weekly-footer">
        <span className="fig-pill fig-weekly-view-pill">{f.studentView}</span>
        <div className="fig-weekly-chips">
          <span className="fig-class-chip fig-class-chip--own">{f.ownClasses[0]}</span>
          <span className="fig-class-chip fig-class-chip--other">{f.otherClasses[0]}</span>
          <span className="fig-class-chip fig-class-chip--own">{f.ownClasses[1]}</span>
          <span className="fig-class-chip fig-class-chip--other">{f.otherClasses[1]}</span>
        </div>
      </div>
    </div>
  )
}
