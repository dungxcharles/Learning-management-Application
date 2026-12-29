/**
 * MascotEffects — Stage and 6 SVG prop animations (FE-MO-03 §8.3, §8.5, §8.7).
 * Stage coordinate space: viewBox="0 0 192 160".
 * Cat occupies x: 96..192, y: 64..160 (head 144,104; mouth 144,114; paws 134,149 & 154,149; ground y=152).
 * Props mount ONLY while an effect is active and unmount immediately upon completion.
 * All colors come from CSS classes mapped to tokens in mascot.css.
 */

function PawStampProps() {
  return (
    <g className="fx-paw-stamp">
      <g className="fx-paper-sheet">
        <rect className="fx-paper-bg" x="48" y="132" width="76" height="22" rx="3" />
        <path className="fx-paper-line" d="M56 139 h28 M56 144 h22 M56 149 h26" />
        <g className="fx-stamp-mark">
          <ellipse className="fx-stamp-accent" cx="105" cy="145" rx="6" ry="4.5" />
          <circle className="fx-stamp-accent" cx="98" cy="139" r="2.1" />
          <circle className="fx-stamp-accent" cx="103" cy="137" r="2.1" />
          <circle className="fx-stamp-accent" cx="108" cy="137" r="2.1" />
          <circle className="fx-stamp-accent" cx="112" cy="139.5" r="2.1" />
        </g>
      </g>
    </g>
  )
}

function CardboardBoxProps() {
  return (
    <g className="fx-cardboard-box">
      <g className="fx-box-flag">
        <path className="fx-flag-pole" d="M112 108 V82" />
        <path className="fx-flag-cloth" d="M112 82 L134 89 L112 96 Z" />
      </g>
      <g className="fx-box-front">
        <path className="fx-box-flap" d="M98 112 L108 102 L180 102 L188 112 Z" />
        <rect className="fx-box-body" x="98" y="112" width="90" height="42" rx="4" />
        <path className="fx-box-seam" d="M143 112 V154" />
      </g>
    </g>
  )
}

function CrumplePaperProps() {
  return (
    <g className="fx-crumple-paper">
      {/* Small left collection box */}
      <g className="fx-bin-box">
        <rect className="fx-box-body" x="14" y="124" width="42" height="30" rx="3" />
        <path className="fx-box-flap" d="M10 124 L18 118 L52 118 L60 124 Z" />
      </g>
      {/* Flat paper sheet that shrinks into crumpled ball */}
      <g className="fx-flat-paper">
        <rect className="fx-paper-bg" x="78" y="42" width="38" height="46" rx="3" />
        <path className="fx-paper-line" d="M84 52 h26 M84 60 h22 M84 68 h24 M84 76 h18" />
      </g>
      {/* Crumpled paper ball */}
      <g className="fx-paper-ball">
        <path
          className="fx-paper-bg"
          d="M90 134 L96 128 L104 130 L108 137 L103 145 L94 146 L88 140 Z"
        />
        <path className="fx-paper-line" d="M93 133 L101 139 M103 133 L95 142" />
      </g>
    </g>
  )
}

function KnockCupProps() {
  return (
    <g className="fx-knock-cup">
      {/* Shelf ledge on left */}
      <rect className="fx-shelf" x="24" y="112" width="76" height="6" rx="3" />
      {/* Cup that slides off edge and falls */}
      <g className="fx-cup">
        <path className="fx-cup-body" d="M74 90 H94 L91 112 H77 Z" />
        <path className="fx-cup-handle" d="M93 95 Q100 95 100 101 Q100 107 92 107" />
      </g>
      {/* Three splash droplets on ground */}
      <g className="fx-splash">
        <circle className="fx-drop fx-drop-1" cx="46" cy="148" r="3" />
        <circle className="fx-drop fx-drop-2" cx="38" cy="144" r="2.4" />
        <circle className="fx-drop fx-drop-3" cx="56" cy="145" r="2.2" />
      </g>
    </g>
  )
}

function MouseRunProps() {
  return (
    <g className="fx-mouse-run">
      <g className="fx-mouse-mover">
        <g className="fx-mouse-bob">
          <path className="fx-mouse-tail" d="M12 146 Q2 144 0 138" />
          <ellipse className="fx-mouse-body" cx="22" cy="145" rx="11" ry="6.5" />
          <circle className="fx-mouse-body" cx="31" cy="143" r="4.5" />
          <circle className="fx-mouse-ear" cx="28" cy="138" r="3" />
          <circle className="cat-ink" cx="33" cy="142" r="1" />
        </g>
      </g>
    </g>
  )
}

function FishCatchProps() {
  return (
    <g className="fx-fish-catch">
      <g className="fx-fish-mover">
        <g className="fx-fish-wiggle">
          {/* Tail fin */}
          <path className="fx-fish-fin" d="M22 44 L10 36 L12 44 L10 52 Z" />
          <path className="fx-fish-fin-shade" d="M22 44 L10 36 L12 44 L10 52 Z" />
          {/* Body */}
          <ellipse className="fx-fish-body" cx="34" cy="44" rx="14" ry="7.5" />
          {/* Belly */}
          <path className="fx-fish-belly" d="M24 46 Q34 52 44 46 Q34 48 24 46 Z" />
          {/* Dorsal fin */}
          <path className="fx-fish-fin" d="M30 37 L36 31 L40 37 Z" />
          <path className="fx-fish-fin-shade" d="M30 37 L36 31 L40 37 Z" />
          {/* Eye */}
          <circle className="cat-white" cx="43" cy="42" r="2" />
          <circle className="cat-ink" cx="43.6" cy="42" r="1" />
        </g>
      </g>
    </g>
  )
}

const PROP_RENDERERS = {
  'paw-stamp': PawStampProps,
  'cardboard-box': CardboardBoxProps,
  'crumple-paper': CrumplePaperProps,
  'knock-cup': KnockCupProps,
  'mouse-run': MouseRunProps,
  'fish-catch': FishCatchProps,
}

/**
 * MascotStage — Overlay SVG stage that mounts prop art only while an effect is active.
 */
export function MascotStage({ activeEffectId, playKey }) {
  const PropComponent = activeEffectId ? PROP_RENDERERS[activeEffectId] : null

  return (
    <svg
      className="mascot-stage"
      viewBox="0 0 192 160"
      aria-hidden="true"
      focusable="false"
      data-effect={activeEffectId || undefined}
    >
      {PropComponent ? <PropComponent key={playKey} /> : null}
    </svg>
  )
}

export default MascotStage
