import { useRef } from 'react'
import { useMascot } from '../../context/MascotContext.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useMascotBrain } from '../../hooks/useMascotBrain.js'
import CatSvg from './CatSvg.jsx'
import MascotStage from './MascotEffects.jsx'

/**
 * Mascot — Persistent inline-SVG orange cat companion living outside <Routes> (FE-MO-03).
 * Renders CatSvg, MascotStage (active props only), event chip label, and Hide/Show control.
 */
export default function Mascot() {
  const {
    isCollapsed,
    toggleCollapse,
    hasEntered,
    effect,
    dismissEffect,
    section,
    isHidden,
    prefersReduced,
    forcedPose,
    sleepNowNonce,
  } = useMascot()

  const catRef = useRef(null)
  const isActive = !isCollapsed && !isHidden
  const activeEffectId = effect && effect.active ? effect.id : null

  const { pose, zone, handleCatPointerDown } = useMascotBrain({
    catRef,
    isActive,
    hasEntered,
    activeEffectId,
    prefersReduced,
    forcedPose,
    sleepNowNonce,
    section,
  })

  if (isHidden) {
    return null
  }

  const shouldDelayEntrance = !hasEntered && !prefersReduced

  return (
    <div className={`mascot ${isCollapsed ? 'mascot--collapsed' : ''}`}>
      {!isCollapsed && effect && (
        <div
          key={effect.playKey}
          className={`mascot-chip ${effect.leaving ? 'mascot-chip--leaving' : ''}`}
          onClick={dismissEffect}
          aria-hidden="true"
        >
          {effect.event === 'submit' ? STRINGS.mascot.submit : STRINGS.mascot.assign}
        </div>
      )}

      {!isCollapsed && (
        <div
          className={`mascot-visual ${shouldDelayEntrance ? 'mascot-enter' : ''}`}
          style={shouldDelayEntrance ? { '--mo-base': '1500ms' } : undefined}
        >
          <CatSvg
            ref={catRef}
            pose={pose}
            zone={zone}
            onPointerDown={handleCatPointerDown}
          />
          <MascotStage activeEffectId={activeEffectId} playKey={effect?.playKey || 0} />
        </div>
      )}

      <button
        type="button"
        className="mascot-toggle-btn"
        onClick={toggleCollapse}
        aria-label={isCollapsed ? STRINGS.mascot.show : STRINGS.mascot.hide}
        aria-pressed={isCollapsed ? 'false' : 'true'}
      >
        {isCollapsed ? STRINGS.mascot.show : STRINGS.mascot.hide}
      </button>
    </div>
  )
}
