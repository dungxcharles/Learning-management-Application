import { forwardRef } from 'react'

/**
 * CatSvg — Inline SVG orange cat mascot (FE-MO-03 §3.2–§3.4, FE-D-25).
 * Layer contract strictly matches docs/mascot-reference/cat-base.svg.
 * All colors are applied via CSS classes using design tokens in mascot.css (no hex/rgb, no inline fill/stroke).
 * Tree structure stays static across data-pose transitions.
 */
const CatSvg = forwardRef(function CatSvg({ pose = 'sit', zone = 'far', onPointerDown }, ref) {
  return (
    <svg
      ref={ref}
      className="mascot-cat"
      viewBox="0 0 96 96"
      aria-hidden="true"
      focusable="false"
      data-pose={pose}
      data-zone={zone}
      data-swat-side="left"
      onPointerDown={onPointerDown}
    >
      <g className="cat-rig">
        <ellipse className="cat-shadow cat-shadow-fill" cx="48" cy="88" rx="30" ry="4" />

        <g className="cat-tail">
          <path className="cat-tail-normal cat-stroke-tail" d="M74 78 Q92 76 88 60" />
          <path className="cat-tail-puff cat-stroke-tail-puff" d="M74 78 Q91 68 86 48" />
        </g>

        <g className="cat-body">
          <path
            className="cat-body-sit cat-fur"
            d="M14 84 Q10 58 34 54 L62 54 Q86 58 82 84 Q82 88 76 88 L20 88 Q14 88 14 84 Z"
          />
          <path className="cat-body-sit cat-stroke-body-stripe" d="M66 60 l2 8 M74 62 l1 8" />

          {/* Bristled fur spikes along back for swat-hiss */}
          <path
            className="cat-back-bristle cat-fur"
            d="M18 65 L12 58 L22 59 L18 52 L28 55 L26 48 L35 54 Z"
          />

          {/* Standing tall legs for watch pose */}
          <g className="cat-legs-stand">
            <path
              className="cat-fur"
              d="M30 69.5 Q30 64 35.5 64 Q41 64 41 69.5 V82.5 Q41 88 35.5 88 Q30 88 30 82.5 Z M55 69.5 Q55 64 60.5 64 Q66 64 66 69.5 V82.5 Q66 88 60.5 88 Q55 88 55 82.5 Z"
            />
            <path
              className="cat-cream"
              d="M29 86 A6.5 3.5 0 1 0 42 86 A6.5 3.5 0 1 0 29 86 Z M54 86 A6.5 3.5 0 1 0 67 86 A6.5 3.5 0 1 0 54 86 Z"
            />
          </g>

          {/* Loaf rest body */}
          <g className="cat-body-loaf">
            <path
              className="cat-fur"
              d="M10 86 Q8 64 30 60 L66 60 Q88 64 86 86 Q86 89 80 89 L16 89 Q10 89 10 86 Z"
            />
            <path className="cat-stroke-body-stripe" d="M68 66 l2 7 M76 68 l1 7" />
            <path className="cat-stroke-tail" d="M80 84 Q88 84 82 78" />
          </g>

          {/* Curled donut sleep body */}
          <g className="cat-body-curl">
            <ellipse className="cat-fur" cx="48" cy="74" rx="34" ry="16" />
            <path className="cat-stroke-body-stripe" d="M62 63 l2 7 M70 65 l1 7" />
            <path className="cat-stroke-tail" d="M74 78 Q62 88 34 84" />
          </g>
        </g>

        {/* Fur shine marks on left shoulder during lick-fur */}
        <g className="cat-shine">
          <path className="cat-stroke-shine" d="M20 64 q4 -3 9 -1 M18 70 q4 -3 9 -1 M22 76 q4 -3 8 -1" />
        </g>

        {/* Base front paws */}
        <g className="cat-paws">
          <ellipse className="cat-cream" cx="38" cy="85" rx="8" ry="4.5" />
          <ellipse className="cat-cream" cx="58" cy="85" rx="8" ry="4.5" />
        </g>

        {/* Raised left paw (swat-hiss left, paw-stamp, knock-cup) */}
        <g className="cat-paw-raised cat-paw-raised-left">
          <path className="cat-fur" d="M34 68 L20 60 Q16 58 18 54 L26 52 L38 62 Z" />
          <ellipse className="cat-cream" cx="19" cy="56" rx="7" ry="5" />
          <path className="cat-claws cat-stroke-claw" d="M13 53 l-5 -2 M12 56 l-5 0 M13 59 l-5 2" />
        </g>

        {/* Raised right paw (lick-paw, swat-hiss right) */}
        <g className="cat-paw-raised cat-paw-raised-right">
          <path className="cat-fur" d="M62 68 L72 58 Q76 55 72 51 L64 52 L56 62 Z" />
          <ellipse className="cat-cream" cx="67" cy="54" rx="7" ry="5" />
          <path className="cat-claws cat-stroke-claw" d="M73 51 l5 -2 M74 54 l5 0 M73 57 l5 2" />
        </g>

        {/* Sleep marks drawn as paths (FE-D-25: no text glyphs) */}
        <g className="cat-zzz">
          <path className="cat-zzz-1 cat-stroke-zzz" d="M64 24 h7 l-7 7 h7" />
          <path className="cat-zzz-2 cat-stroke-zzz" d="M75 14 h9 l-9 9 h9" />
        </g>

        <g className="cat-head">
          {/* Ears */}
          <path className="cat-fur" d="M25 30 L22 10 Q22 7 25 8 L40 18 Z M71 30 L74 10 Q74 7 71 8 L56 18 Z" />
          <path className="cat-pink-ear" d="M27 26 L25 14 L36 20 Z M69 26 L71 14 L60 20 Z" />

          {/* Head ellipse, 3 forehead stripes, cream muzzle */}
          <ellipse className="cat-fur" cx="48" cy="40" rx="26" ry="22" />
          <path className="cat-stroke-stripe" d="M48 20 v6 M42 21 l1 5 M54 21 l-1 5" />
          <ellipse className="cat-cream" cx="48" cy="48" rx="11" ry="8" />

          {/* Default half-lidded smug eyes */}
          <g className="cat-eyes-open">
            <path className="cat-ink" d="M31 39 H41 Q41 47 36 47 Q31 47 31 39 Z M55 39 H65 Q65 47 60 47 Q55 47 55 39 Z" />
            <circle className="cat-white" cx="38" cy="43" r="1.2" />
            <circle className="cat-white" cx="62" cy="43" r="1.2" />
          </g>

          {/* Closed satisfied eyes */}
          <g className="cat-eyes-closed">
            <path className="cat-stroke-eyes-closed" d="M31 41 Q36 45 41 41 M55 41 Q60 45 65 41" />
          </g>

          {/* Wide round eyes with tracking pupils (watch, fish-catch, mouse-run) */}
          <g className="cat-eyes-wide">
            <path className="cat-white" d="M30 41 A6 6 0 1 0 42 41 A6 6 0 1 0 30 41 Z M54 41 A6 6 0 1 0 66 41 A6 6 0 1 0 54 41 Z" />
            <g className="cat-pupils">
              <path className="cat-ink" d="M33 41 A3 3 0 1 0 39 41 A3 3 0 1 0 33 41 Z M57 41 A3 3 0 1 0 63 41 A3 3 0 1 0 57 41 Z" />
              <path className="cat-white" d="M36.2 39.8 A1 1 0 1 0 38.2 39.8 A1 1 0 1 0 36.2 39.8 Z M60.2 39.8 A1 1 0 1 0 62.2 39.8 A1 1 0 1 0 60.2 39.8 Z" />
            </g>
          </g>

          {/* Angry eyes and furrowed brows (swat-hiss) */}
          <g className="cat-eyes-angry">
            <path className="cat-ink" d="M30 39 L42 42 Q41 47 36 47 Q31 47 30 39 Z M66 39 L54 42 Q55 47 60 47 Q65 47 66 39 Z" />
            <path className="cat-stroke-brow" d="M29 34 L42 38 M67 34 L54 38" />
          </g>

          {/* Signature raised right brow */}
          <path className="cat-brow cat-stroke-brow" d="M55 33 Q61 29 66 33" />

          {/* Pink triangle nose */}
          <path className="cat-nose" d="M45.5 45 H50.5 L48 48 Z" />

          {/* Closed smug mouth */}
          <g className="cat-mouth-closed">
            <path className="cat-stroke-mouth" d="M48 48 V50 M48 50 Q44 53 41 51 M48 50 Q52 53 56 49" />
          </g>

          {/* Open mouth (hiss, yawn, fish-catch) */}
          <g className="cat-mouth-open">
            <path className="cat-mouth-inside" d="M42 49 Q48 47 54 49 Q54 57 48 57 Q42 57 42 49 Z" />
          </g>

          {/* Tongue (lick-fur, lick-paw, fish-catch lip lick) */}
          <g className="cat-tongue">
            <path className="cat-tongue-fill" d="M41 49.5 Q34 49 27 55 Q26 58 29 58.5 Q36 57.5 42 53 Z" />
            <path className="cat-tongue-crease" d="M40 52 Q34 53.5 29 56.5" />
          </g>
        </g>
      </g>
    </svg>
  )
})

export default CatSvg
