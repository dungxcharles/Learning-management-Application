// Client copy of the new-password rule (Spec §5.1). The server stays authoritative.
const MAX_UTF8_BYTES = 72 // BCrypt ignores everything after the 72nd byte (SUP-21).

/** Returns the STRINGS.auth.errors key of the problem, or null when the password is valid. */
export function getNewPasswordProblem(password) {
  if (!password || password.length < 6 || password.length > 72 || password !== password.trim()) {
    return 'passwordInvalid'
  }
  if (new TextEncoder().encode(password).length > MAX_UTF8_BYTES) return 'passwordTooManyBytes'
  return null
}
