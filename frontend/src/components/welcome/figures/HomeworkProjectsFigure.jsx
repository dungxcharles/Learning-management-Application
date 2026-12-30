import AssetImage from '../../AssetImage.jsx'
import { STRINGS } from '../../../constants/strings.js'

/**
 * HomeworkProjectsFigure — Authentic LearnClass AttachButton + FileChip + AssignmentGradingView Row
 * 8s looping HTML/CSS timeline matching real AssignmentsTab & AssignmentGradingView UI.
 */
export default function HomeworkProjectsFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.homework

  return (
    <div className={`fig-canvas fig-homework${active ? ' is-active' : ''}`}>
      {/* Header */}
      <div className="fig-app-banner fig-app-banner--compact">
        <div className="fig-banner-top">
          <span className="fig-eyebrow-tag">{f.eyebrow}</span>
          <span className="fig-mini-badge fig-mini-badge--danger fig-hw-deadline">
            {f.deadlinePassed}
          </span>
        </div>
        <div className="fig-banner-title">{f.title}</div>
      </div>

      {/* Real AttachButton + FileChip Replacement Box (No fake dropzone) */}
      <div className="fig-hw-submit-card">
        <div className="fig-hw-attach-bar">
          <span className="fig-attach-btn">
            <AssetImage slot="ui-attach" alt="" width={13} height={13} />
            <span>{f.attachLabel}</span>
          </span>
          <div className="fig-hw-progress-track">
            <div className="fig-hw-progress-bar" />
          </div>
          <span className="fig-primary-pill fig-hw-submit-pill">{f.submitLabel}</span>
        </div>

        <div className="fig-hw-files">
          <div className="fig-file-chip fig-hw-chip--v1">
            <span className="fig-file-chip-left">
              <AssetImage slot="ui-file-docx" alt="" width={14} height={14} />
              <span className="fig-hw-filename">{f.fileV1}</span>
            </span>
            <span className="fig-mini-badge fig-mini-badge--info fig-hw-v1-submitted">{f.submitted}</span>
            <span className="fig-mini-badge fig-mini-badge--neutral fig-hw-v1-replaced">{f.replaced}</span>
          </div>

          <div className="fig-file-chip fig-file-chip--active fig-hw-chip--v2">
            <span className="fig-file-chip-left">
              <AssetImage slot="ui-file-pdf" alt="" width={14} height={14} />
              <span className="fig-hw-filename">{f.fileV2}</span>
            </span>
            <span className="fig-mini-badge fig-mini-badge--success">{f.submitted}</span>
          </div>
        </div>
      </div>

      {/* Real Teacher Grading Row (AssignmentGradingView) */}
      <div className="fig-hw-grade-card">
        <div className="fig-hw-grade-top">
          <div className="fig-avatar-group">
            <span className="fig-avatar">{f.studentInitials}</span>
            <span className="fig-student-name">{f.studentName}</span>
            <span className="fig-mini-badge fig-mini-badge--success">{f.graded}</span>
          </div>
          <span className="fig-grade-input-box">{f.gradeValue}</span>
        </div>
        <div className="fig-hw-grade-bottom">
          <span className="fig-feedback-pill">{f.feedback}</span>
          <span className="fig-primary-pill fig-hw-save-pill">{f.saveAll}</span>
        </div>
      </div>
    </div>
  )
}
