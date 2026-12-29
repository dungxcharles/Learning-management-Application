import { useEffect, useState } from 'react'

const read = (query) => typeof window !== 'undefined' && Boolean(window.matchMedia?.(query).matches)

/** Tracks a CSS media query. */
export function useMediaQuery(query) {
  const [matches, setMatches] = useState(() => read(query))

  useEffect(() => {
    const media = window.matchMedia?.(query)
    if (!media) return undefined
    const update = () => setMatches(media.matches)
    update()
    media.addEventListener('change', update)
    return () => media.removeEventListener('change', update)
  }, [query])

  return matches
}
