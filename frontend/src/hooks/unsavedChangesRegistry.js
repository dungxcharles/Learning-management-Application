/**
 * Shared registry of active unsaved-changes leave guards (QA-11 / SUP-19).
 * Allows account actions such as Sign out / Switch account to ask before ending the session.
 */
const activeGuards = new Set()

export function registerUnsavedLeaveGuard(requestLeave) {
  activeGuards.add(requestLeave)
  return () => {
    activeGuards.delete(requestLeave)
  }
}

export function confirmUnsavedLeave(proceed) {
  const guards = [...activeGuards]
  if (guards.length === 0) {
    proceed()
    return
  }
  const runStep = (index) => {
    if (index >= guards.length) {
      proceed()
      return
    }
    guards[index](() => runStep(index + 1))
  }
  runStep(0)
}
