// Keeps the page the user was on when a private API call ends the session (SUP-10).
const PUBLIC_PAGES = new Set(['/', '/login', '/register', '/401', '/403', '/404', '/409', '/network-error'])

/** Login URL that remembers the current in-app page; null on public pages, which stay open without a session. */
export function buildLoginUrl(currentLocation) {
  const pathname = currentLocation?.pathname
  if (!pathname) return '/login'
  if (PUBLIC_PAGES.has(pathname)) return null
  return `/login?from=${encodeURIComponent(`${pathname}${currentLocation.search ?? ''}`)}`
}

/** Reads `?from=` back as { pathname, search }; null unless it is a path inside this app. */
export function readLoginReturn(loginSearch) {
  const from = new URLSearchParams(loginSearch ?? '').get('from')
  if (!from || !from.startsWith('/') || /^\/[/\\]/.test(from)) return null
  const queryStart = from.indexOf('?')
  return queryStart < 0
    ? { pathname: from, search: '' }
    : { pathname: from.slice(0, queryStart), search: from.slice(queryStart) }
}
