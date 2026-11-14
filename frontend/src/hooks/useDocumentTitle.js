import { useEffect } from 'react'

/**
 * useDocumentTitle — Sets browser tab title.
 */
export function useDocumentTitle(title) {
  useEffect(() => {
    const original = document.title
    document.title = title ? `${title} — LearnClass` : 'LearnClass'
    return () => {
      document.title = original
    }
  }, [title])
}

