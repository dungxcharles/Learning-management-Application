import AssetImage from './AssetImage.jsx'

/**
 * AuthSplitLayout — FE-PL-15, FE-D-18
 * Full-screen container with auth-hero image filling the entire background frame.
 * The left half displays the illustration, brand, and tagline embedded inside the hero artwork.
 * The right half contains the centered white Sign-in form card overlaying the background.
 */
export default function AuthSplitLayout({ children }) {
  return (
    <div className="auth-split-page">
      <div className="auth-split-card">
        {/* Full Frame Background Hero Artwork Layer (z-index: 0) */}
        <div className="auth-hero-bg-layer" aria-hidden="true">
          <AssetImage
            slot="auth-hero"
            alt=""
            width="100%"
            height="100%"
            className="auth-hero-bg-img"
          />
        </div>

        {/* 2-Column Overlay Grid (z-index: 1) */}
        <div className="auth-split-grid">
          {/* Left Column: Left empty to show through the hero artwork */}
          <div className="auth-split-left-empty" aria-hidden="true" />

          {/* Right Column: Centers the authentication form card */}
          <div className="auth-split-right">
            <div className="auth-form-card mo-intro is-in" style={{ '--d': 0 }}>
              {children}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
