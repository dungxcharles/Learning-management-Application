import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import WelcomeNavbar from '../components/welcome/WelcomeNavbar.jsx'
import WelcomeHero from '../components/welcome/WelcomeHero.jsx'
import IntroVideo from '../components/welcome/IntroVideo.jsx'
import HeroShaderBackground from '../components/welcome/HeroShaderBackground.jsx'
import TestimonialsMarquee from '../components/welcome/TestimonialsMarquee.jsx'
import FigureShowcase from '../components/welcome/FigureShowcase.jsx'
import StatementSection from '../components/welcome/StatementSection.jsx'
import BenefitsPanel from '../components/welcome/BenefitsPanel.jsx'
import FeaturesPanel from '../components/welcome/FeaturesPanel.jsx'
import TutorialRows from '../components/welcome/TutorialRows.jsx'
import Faq from '../components/welcome/Faq.jsx'
import WelcomeFooter from '../components/welcome/WelcomeFooter.jsx'

/**
 * WelcomePage — Landing page at '/' (ui-spec §6.1, Welcome v2.2 FE-WEL-09..16, FE-D-26..35)
 * Note: BubbleRail (FE-WEL-13) is intentionally unmounted per FE-D-34 while preserving its source code.
 */
export default function WelcomePage() {
  useDocumentTitle('') // Renders just "LearnClass"

  return (
    <div className="welcome-page" style={{ position: 'relative', minHeight: '100vh' }}>
      {/* Fullscreen ambient orange smoke visible immediately from 0ms (FE-D-34) */}
      <div className="welcome-bg-fixed" aria-hidden="true">
        <HeroShaderBackground />
      </div>

      <div className="welcome-content" style={{ position: 'relative', zIndex: 1 }}>
        <WelcomeNavbar />
        <IntroVideo hero={<WelcomeHero />} />
        <TestimonialsMarquee />
        <FigureShowcase />
        <StatementSection variant="setup" />
        <section id="benefits" className="welcome-panels-section">
          <BenefitsPanel />
        </section>
        <StatementSection variant="roles" />
        <section id="capabilities" className="welcome-panels-section">
          <FeaturesPanel />
        </section>
        <TutorialRows />
        <Faq />
        <WelcomeFooter />
      </div>
    </div>
  )
}
