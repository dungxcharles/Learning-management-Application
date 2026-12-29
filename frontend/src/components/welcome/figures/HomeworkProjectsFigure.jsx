import { STRINGS } from '../../../constants/strings.js'

/**
 * HomeworkProjectsFigure — FE-WEL-11 §2 (#3)
 * 8s looping HTML/CSS timeline illustrating file upload, replacement before deadline, grade stamp, and feedback.
 */
export default function HomeworkProjectsFigure({ active = false }) {
  const f = STRINGS.welcome.showcase.figures.homework

  return (
    <div className={`fig-canvas fig-homework${active ? ' is-active' : ''}`}>
      <div className="fig-header">
        <span className="fig-title">{f.sectionTitle}</span>
        <span className="fig-mini-badge fig-mini-badge--danger fig-hw-deadline">
          {f.deadlinePassed}
        </span>
      </div>

      <div className="fig-dropzone">
        <span className="fig-dropzone-label">{f.dropZone}</span>
        <div className="fig-hw-progress-track">
          <div className="fig-hw-progress-bar" />
        </div>
      </div>

      <div className="fig-hw-files">
        <div className="fig-hw-chip fig-hw-chip--v1">
          <span className="fig-hw-filename">{f.fileV1}</span>
          <span className="fig-mini-badge fig-mini-badge--info fig-hw-v1-submitted">{f.submitted}</span>
          <span className="fig-mini-badge fig-mini-badge--neutral fig-hw-v1-replaced">{f.replaced}</span>
        </div>
        <div className="fig-hw-chip fig-hw-chip--v2">
          <span className="fig-hw-filename">{f.fileV2}</span>
          <span className="fig-mini-badge fig-mini-badge--success">{f.submitted}</span>
        </div>
      </div>

      <div className="fig-hw-grade-row">
        <div className="fig-grade-stamp">{f.gradeValue}</div>
        <div className="fig-feedback-box">
          <span className="fig-feedback-text">{f.feedback}</span>
        </div>
      </div>
    </div>
  )
}
