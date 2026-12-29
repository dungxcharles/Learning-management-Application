import test from 'node:test'
import assert from 'node:assert/strict'
import { AxiosError } from 'axios'
import api from '../src/api/axios.js'
import { authService, resolvePostLoginRedirect } from '../src/services/authService.js'
import { buildLoginUrl, readLoginReturn } from '../src/services/loginRedirect.js'

function setup(adapter, cachedEntries = []) {
  const values = new Map([['jwt', 'previous-token'], ['learnclass_auth_user', '{"id":7}'], ...cachedEntries])
  globalThis.localStorage = {
    get length() { return values.size },
    key: (index) => [...values.keys()][index] ?? null,
    getItem: (key) => values.get(key) ?? null,
    setItem: (key, value) => values.set(key, String(value)),
    removeItem: (key) => values.delete(key),
  }
  globalThis.window = { location: { href: '/login' } }
  api.defaults.adapter = async (config) => adapter(config)
  return values
}

function rejectResponse(config, status, errorCode, message = 'Server message') {
  const response = { config, status, statusText: String(status), headers: {}, data: { errorCode, message } }
  throw new AxiosError(message, AxiosError.ERR_BAD_REQUEST, config, null, response)
}

test('invalid login rejects to the form without clearing session or navigating', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => {
    assert.equal(config.url, '/auth/login')
    assert.deepEqual(JSON.parse(config.data), { username: 'teacher_a', password: 'incorrect' })
    return rejectResponse(config, 401, 'AUTH_INVALID')
  }, [[draftKey, '{"pending":{"1":"4"}}']])
  window.location.href = '/login?from=classes'
  await assert.rejects(authService.login(' teacher_a ', 'incorrect'), (error) => {
    assert.equal(error.status, 401)
    assert.equal(error.code, 'AUTH_INVALID')
    return true
  })
  assert.equal(window.location.href, '/login?from=classes')
  assert.equal(values.get('jwt'), 'previous-token')
  assert.equal(values.get('learnclass_auth_user'), '{"id":7}')
  assert.equal(values.get(draftKey), '{"pending":{"1":"4"}}')
})

test('a successful retry replaces cached credentials with the returned user', async () => {
  let requests = 0
  const user = { id: 23, username: 'teacher_a', role: 'TEACHER' }
  const values = setup((config) => {
    requests++
    if (requests === 1) return rejectResponse(config, 401, 'AUTH_INVALID')
    return { config, status: 200, statusText: 'OK', headers: {}, data: { accessToken: 'new-token', user } }
  })
  await assert.rejects(authService.login('teacher_a', 'incorrect'))
  assert.deepEqual(await authService.login('teacher_a', 'correct'), user)
  assert.equal(requests, 2)
  assert.equal(values.get('jwt'), 'new-token')
  assert.deepEqual(JSON.parse(values.get('learnclass_auth_user')), user)
})

test('a private API 401 clears session and redirects even for AUTH_INVALID', async () => {
  const values = setup((config) => rejectResponse(config, 401, 'AUTH_INVALID'))
  window.location.href = '/classes'
  await assert.rejects(api.get('/classes'))
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  assert.equal(window.location.href, '/login')
})

test('an unexpected login 401 is not mistaken for a credential validation error', async () => {
  const values = setup((config) => rejectResponse(config, 401, 'UNAUTHORIZED'))
  window.location.href = '/classes'
  await assert.rejects(authService.login('teacher_a', 'correct'))
  assert.equal(values.has('jwt'), false)
  assert.equal(window.location.href, '/login')
})

test('a forbidden response preserves the session and exposes its status', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => rejectResponse(config, 403, 'FORBIDDEN'), [[draftKey, 'pending answers']])
  window.location.href = '/classes/99'
  await assert.rejects(api.get('/classes/99'), (error) => error.status === 403 && error.code === 'FORBIDDEN')
  assert.equal(values.get('jwt'), 'previous-token')
  assert.equal(values.get('learnclass_auth_user'), '{"id":7}')
  assert.equal(values.get(draftKey), 'pending answers')
  assert.equal(window.location.href, '/classes/99')
})

test('a login server failure is propagated without silently logging out', async () => {
  const values = setup((config) => rejectResponse(config, 500, 'INTERNAL_ERROR', 'Please try again'))
  await assert.rejects(authService.login('teacher_a', 'correct'), (error) => error.status === 500 && error.message === 'Please try again')
  assert.equal(values.get('jwt'), 'previous-token')
})

test('an invalid private session clears private quiz drafts and preserves unrelated storage', async () => {
  const draftKeys = ['learnclass:quiz-draft:s7:q2:a3', 'learnclass:quiz-draft:s8:q4:a5']
  const values = setup((config) => rejectResponse(config, 401, 'UNAUTHORIZED'), [
    ...draftKeys.map((key) => [key, 'pending answers']),
    ['preferred-theme', 'light'],
    ['other-app:cache', 'keep'],
  ])
  window.location.href = '/classes'
  await assert.rejects(api.get('/classes'), (error) => error.status === 401 && error.code === 'UNAUTHORIZED')
  assert.equal(window.location.href, '/login')
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  for (const key of draftKeys) assert.equal(values.has(key), false, `Private cache remained: ${key}`)
  assert.equal(values.get('preferred-theme'), 'light')
  assert.equal(values.get('other-app:cache'), 'keep')
})

test('logout clears private drafts after invalidating the server session', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => {
    assert.equal(config.url, '/auth/logout')
    assert.equal(config.headers.Authorization, 'Bearer previous-token')
    assert.equal(values.get(draftKey), 'pending answers')
    return { config, status: 200, statusText: 'OK', headers: {}, data: null }
  }, [[draftKey, 'pending answers'], ['preferred-theme', 'light']])
  await authService.logout()
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  assert.equal(values.has(draftKey), false)
  assert.equal(values.get('preferred-theme'), 'light')
})

test('a failed logout still clears private cache before another account can sign in', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => rejectResponse(config, 500, 'INTERNAL_ERROR'), [[draftKey, 'pending answers']])
  await assert.rejects(authService.logout(), (error) => error.status === 500)
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  assert.equal(values.has(draftKey), false)
})

test('PB-06.02 (G06): switchAccount invokes AU-03 logout, wipes previous session/drafts, and leaves zero parallel JWTs', async () => {
  const draftKey = 'learnclass:quiz-draft:s1:q9:a4'
  let logoutCalled = false
  const values = setup((config) => {
    if (config.url === '/auth/logout') {
      logoutCalled = true
      assert.equal(config.headers.Authorization, 'Bearer previous-token')
      return { config, status: 200, statusText: 'OK', headers: {}, data: null }
    }
    if (config.url === '/auth/login') {
      assert.equal(values.has('jwt'), false)
      return {
        config,
        status: 200,
        statusText: 'OK',
        headers: {},
        data: { accessToken: 'teacher-jwt', user: { id: 99, username: 'teacher_a', role: 'TEACHER' } },
      }
    }
    throw new Error(`Unexpected request: ${config.url}`)
  }, [[draftKey, '{"pending":{"1":"2"}}'], ['preferred-theme', 'light']])

  const observedUsers = []
  const unsubscribe = authService.subscribe((u) => observedUsers.push(u))
  try {
    await authService.switchAccount()
    assert.equal(logoutCalled, true)
    assert.equal(values.has('jwt'), false)
    assert.equal(values.has('learnclass_auth_user'), false)
    assert.equal(values.has(draftKey), false)
    assert.equal(values.get('preferred-theme'), 'light')
    assert.equal(observedUsers[0], null)

    const nextUser = await authService.login('teacher_a', 'secret123')
    assert.equal(nextUser.username, 'teacher_a')
    assert.equal(values.get('jwt'), 'teacher-jwt')
    assert.equal([...values.keys()].filter((k) => k.toLowerCase().includes('jwt')).length, 1)
  } finally {
    unsubscribe()
  }
})

test('GK-06: resolvePostLoginRedirect preserves query string on deep links and rejects unsafe targets', () => {
  assert.equal(
    resolvePostLoginRedirect({ pathname: '/classes/1/progress', search: '?type=assignment&id=1' }),
    '/classes/1/progress?type=assignment&id=1',
  )
  assert.equal(
    resolvePostLoginRedirect({ pathname: '/assignments', search: '?classId=1&status=past_due' }),
    '/assignments?classId=1&status=past_due',
  )
  assert.equal(
    resolvePostLoginRedirect({ pathname: '/home', search: '' }),
    '/home',
  )
  assert.equal(resolvePostLoginRedirect(undefined), '/classes')
  assert.equal(resolvePostLoginRedirect(null), '/classes')
  assert.equal(resolvePostLoginRedirect({ pathname: '//evil.example/phish', search: '?a=1' }), '/classes')
  assert.equal(resolvePostLoginRedirect({ pathname: '/\\evil.example/phish', search: '?a=1' }), '/classes')
  assert.equal(resolvePostLoginRedirect({ pathname: '/\\', search: '' }), '/classes')
  assert.equal(resolvePostLoginRedirect({ pathname: '/classes\\evil', search: '' }), '/classes')
  assert.equal(resolvePostLoginRedirect({ pathname: 'https://evil.example', search: '' }), '/classes')
})

test('QA-05: an expired session on welcome page "/" clears cache and notifies subscribers without navigating', async () => {
  const values = setup((config) => rejectResponse(config, 401, 'UNAUTHORIZED'))
  window.location = { href: '/', pathname: '/', search: '' }
  const notified = new Promise((resolve) => {
    const unsubscribe = authService.subscribe((user) => { unsubscribe(); resolve(user) })
  })
  await authService.initSession()
  assert.equal(await notified, null)
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  assert.equal(window.location.href, '/')
})

test('SUP-23: a 503 keeps the JWT, cached user and quiz drafts, and does not navigate', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => rejectResponse(config, 503, 'SERVICE_UNAVAILABLE'), [[draftKey, 'pending answers']])
  window.location.href = '/classes'
  await assert.rejects(api.get('/classes'), (error) => error.status === 503 && error.code === 'SERVICE_UNAVAILABLE')
  await assert.rejects(authService.login('teacher_a', 'correct'), (error) => error.status === 503)
  assert.equal(values.get('jwt'), 'previous-token')
  assert.equal(values.get('learnclass_auth_user'), '{"id":7}')
  assert.equal(values.get(draftKey), 'pending answers')
  assert.equal(window.location.href, '/classes')
})

test('SUP-10: a late 401 for an old token does not end the newer session', async () => {
  const draftKey = 'learnclass:quiz-draft:s7:q2:a3'
  const values = setup((config) => {
    values.set('jwt', 'newer-token')
    return rejectResponse(config, 401, 'UNAUTHORIZED')
  }, [[draftKey, 'pending answers']])
  window.location.href = '/classes'
  await assert.rejects(api.get('/classes'), (error) => error.status === 401)
  assert.equal(values.get('jwt'), 'newer-token')
  assert.equal(values.get('learnclass_auth_user'), '{"id":7}')
  assert.equal(values.get(draftKey), 'pending answers')
  assert.equal(window.location.href, '/classes')
})

test('SUP-10: an expired session goes to login and returns to the same page and query', async () => {
  setup((config) => rejectResponse(config, 401, 'UNAUTHORIZED'))
  window.location = { href: '/classes/1/progress?type=quiz&id=2', pathname: '/classes/1/progress', search: '?type=quiz&id=2' }
  await assert.rejects(api.get('/classes/1'))
  const loginUrl = new URL(window.location.href, 'http://app.test')
  assert.equal(loginUrl.pathname, '/login')
  assert.equal(resolvePostLoginRedirect(readLoginReturn(loginUrl.search)), '/classes/1/progress?type=quiz&id=2')
})

test('SUP-10: login return rejects targets outside the app', () => {
  for (const from of ['//evil.example', '/\\evil.example', 'https://evil.example', 'classes', '']) {
    assert.equal(readLoginReturn(`?from=${encodeURIComponent(from)}`), null, from)
  }
  assert.equal(readLoginReturn(''), null)
  assert.equal(buildLoginUrl({}), '/login')
})

test('SUP-10: an expired session is cleared on a public page without leaving that page', async () => {
  const values = setup((config) => rejectResponse(config, 401, 'UNAUTHORIZED'))
  window.location = { href: '/register', pathname: '/register', search: '' }
  const signedOut = new Promise((resolve) => {
    const unsubscribe = authService.subscribe((user) => { unsubscribe(); resolve(user) })
  })
  await authService.initSession()
  assert.equal(await signedOut, null)
  assert.equal(values.has('jwt'), false)
  assert.equal(values.has('learnclass_auth_user'), false)
  assert.equal(window.location.href, '/register')
})

test('SUP-10: initSession returns the cached user at once and rechecks it in the background', async () => {
  let release
  const waiting = new Promise((resolve) => { release = resolve })
  const fresh = { id: 7, displayName: 'Renamed' }
  const values = setup(async (config) => {
    assert.equal(config.url, '/users/me')
    await waiting
    return { config, status: 200, statusText: 'OK', headers: {}, data: fresh }
  })
  const updated = new Promise((resolve) => {
    const unsubscribe = authService.subscribe((user) => { unsubscribe(); resolve(user) })
  })
  assert.deepEqual(await authService.initSession(), { id: 7 })
  release()
  assert.deepEqual(await updated, fresh)
  assert.deepEqual(JSON.parse(values.get('learnclass_auth_user')), fresh)
})

test('SUP-10: a background recheck that fails with 503 keeps the session, and a stale reply is ignored', async () => {
  let values = setup((config) => rejectResponse(config, 503, 'SERVICE_UNAVAILABLE'))
  assert.deepEqual(await authService.initSession(), { id: 7 })
  await new Promise((resolve) => setTimeout(resolve, 5))
  assert.equal(values.get('jwt'), 'previous-token')

  values = setup((config) => {
    values.set('jwt', 'other-account')
    values.set('learnclass_auth_user', '{"id":8}')
    return { config, status: 200, statusText: 'OK', headers: {}, data: { id: 7 } }
  })
  await authService.fetchMe()
  assert.equal(values.get('learnclass_auth_user'), '{"id":8}')
})
