// Session-owned storage must not survive logout or an invalid private session
// (Spec §9.2 / TC-STAB-AUTH-04). Keep unrelated browser preferences intact.
export function clearSessionStorage(storage = localStorage) {
  storage.removeItem('jwt')
  storage.removeItem('learnclass_auth_user')

  // Iterate backwards because removing an entry changes Storage's key indexes.
  for (let index = storage.length - 1; index >= 0; index--) {
    const key = storage.key(index)
    if (key?.startsWith('learnclass:quiz-draft:')) storage.removeItem(key)
  }
}
