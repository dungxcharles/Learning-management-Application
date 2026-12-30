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
    welcomePresence,
    prefersReduced,
    forcedPose,
    sleepNowNonce,
  } = useMascot()

  const catRef = useRef(null)
  const isStrolling = welcomePresence === 'stroll-in' || welcomePresence === 'stroll-out'
  const isOffscreen = welcomePresence === 'offscreen'
  const isActive = !isCollapsed && !isHidden && !isOffscreen && !isStrolling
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

  if (isHidden || isOffscreen) {
    return null
  }

  const shouldDelayEntrance = section !== 'welcome' && !hasEntered && !prefersReduced
  const displayPose = isStrolling ? welcomePresence : pose
  const presenceClass = isStrolling ? `mascot--${welcomePresence}` : ''

  return (
    <div className={`mascot ${isCollapsed ? 'mascot--collapsed' : ''} ${presenceClass}`}>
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
            pose={displayPose}
            zone={isStrolling ? 'far' : zone}
            onPointerDown={isStrolling ? undefined : handleCatPointerDown}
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
