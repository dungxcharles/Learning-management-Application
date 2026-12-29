import StagedReveal from '../motion/StagedReveal.jsx'
import SplitText from '../motion/SplitText.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * StatementSection — FE-WEL-12, FE-WEL-16, FE-D-29, FE-D-34, FE-D-35
 * Editorial asymmetric SplitText typography supporting two placements:
 * - variant="setup": above BenefitsPanel ("Less setup, / more teaching.")
 * - variant="roles": between BenefitsPanel and FeaturesPanel ("Teachers stay organized. / Students stay focused.")
 */
export default function StatementSection({ variant = 'setup' }) {
  const s = STRINGS.welcome.statement
  const isRoles = variant === 'roles'

  const sectionId = isRoles ? 'statement-roles' : 'statement'
  const eyebrow = isRoles ? s.mid.eyebrow : s.eyebrow
  const headline = isRoles ? s.mid.headline : s.headline
  const lead = isRoles ? s.mid.lead : s.lead1

  return (
    <section
      id={sectionId}
      className={`statement-section${isRoles ? ' statement-section--compact' : ''}`}
    >
      <StagedReveal threshold={0.35} className="statement-grid statement-block">
        <p className="statement-eyebrow mo-intro" style={{ '--d': 0 }}>
          {eyebrow}
        </p>

        <h2 className="statement-h-xl statement-h-xl--left">
          <SplitText text={headline[0]} trigger="inview" threshold={0.35} />
        </h2>

        <p className="statement-h-xl statement-h-xl--right">
          <SplitText text={headline[1]} trigger="inview" threshold={0.35} delay={300} />
        </p>

        <p className="statement-lead-1 mo-intro" style={{ '--d': 1.5 }}>
          {lead}
        </p>
      </StagedReveal>
    </section>
  )
}
