import { useState, useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import { getSectionFromPathname } from '../constants/mascot.js'

export { getSectionFromPathname }

/**
 * useMascotSection — FE-MO-03 §5
 * Returns the current section key based on pathname and active quiz-taking view.
 */
export function useMascotSection() {
  const location = useLocation()
  const [section, setSection] = useState(() => getSectionFromPathname(location.pathname))

  useEffect(() => {
    const checkSection = () => {
      // Check if quiz taking view is active in DOM or attribute
      const isQuizTaking =
        document.body.dataset.quizTaking === 'true' ||
        Boolean(document.querySelector('.quiz-take-view, [data-quiz-taking="true"]'))

      if (isQuizTaking) {
        setSection('quiz-taking')
        return
      }

      setSection(getSectionFromPathname(location.pathname))
    }

    checkSection()

    // Observe body for quiz-taking DOM attribute changes
    const observer = new MutationObserver(checkSection)
    observer.observe(document.body, {
      attributes: true,
      attributeFilter: ['data-quiz-taking'],
      childList: true,
      subtree: true,
    })

    return () => {
      observer.disconnect()
    }
  }, [location.pathname])

  return section
}
