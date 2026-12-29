/**
 * True when the request left but no HTTP response came back (network drop, timeout):
 * the server may already have saved the change, so never tell the user that nothing happened (KT-003, PM-04).
 */
export function isResponseLost(err) {
  const status = err?.status ?? err?.response?.status ?? null
  return !status && !err?.response
    && Boolean(err?.request || err?.code === 'ERR_NETWORK' || err?.code === 'ECONNABORTED')
}
