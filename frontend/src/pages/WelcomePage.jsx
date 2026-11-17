import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import WelcomeNavbar from '../components/welcome/WelcomeNavbar.jsx'
import WelcomeHero from '../components/welcome/WelcomeHero.jsx'
import TestimonialsMarquee from '../components/welcome/TestimonialsMarquee.jsx'
import FeatureSwitcher from '../components/welcome/FeatureSwitcher.jsx'
import BenefitsPanel from '../components/welcome/BenefitsPanel.jsx'
import FeaturesPanel from '../components/welcome/FeaturesPanel.jsx'
import UseCases from '../components/welcome/UseCases.jsx'
import Faq from '../components/welcome/Faq.jsx'
import WelcomeFooter from '../components/welcome/WelcomeFooter.jsx'

/**
 * WelcomePage — Landing page at '/' (ui-spec §6.1, FE-WEL-01..06)
 */
export default function WelcomePage() {
  useDocumentTitle('') // Renders just "LearnClass"

  return (
    <div className="welcome-page" style={{ backgroundColor: 'var(--color-bg)', minHeight: '100vh' }}>
      <WelcomeNavbar />
      <WelcomeHero />
      <TestimonialsMarquee />
      <FeatureSwitcher />

      {/* Benefits and Features Section */}
      <section
        id="benefits"
        className="welcome-section welcome-benefits-section"
        style={{
          maxWidth: '1200px',
          margin: '0 auto',
          padding: '40px var(--space-6)',
          scrollMarginTop: '80px',
        }}
      >
        <BenefitsPanel />
        <FeaturesPanel />
      </section>

      <UseCases />
      <Faq />
      <WelcomeFooter />
    </div>
  )
}

