import test from 'node:test'
import assert from 'node:assert/strict'
import {
  EFFECTS,
  HIDDEN_SECTIONS,
  getEffectMeta,
  getSectionFromPathname,
  pickEffect,
} from '../src/constants/mascot.js'
import { ASSET_MANIFEST } from '../src/assets/manifest.js'
import { SAMPLE_TESTIMONIALS } from '../src/constants/sampleTestimonials.js'
import { STRINGS } from '../src/constants/strings.js'
import { getInitials } from '../src/utils/initials.js'

test('FE-MO-03: getSectionFromPathname hides mascot on auth and quiz-taking routes', () => {
  assert.equal(getSectionFromPathname('/'), 'welcome')
  assert.equal(getSectionFromPathname('/login'), 'auth')
  assert.equal(getSectionFromPathname('/register'), 'auth')
  assert.equal(getSectionFromPathname('/classes/1/quizzes/take'), 'quiz-taking')
  assert.equal(getSectionFromPathname('/classes/1/assignments'), 'assignments')
  assert.equal(getSectionFromPathname('/classes/1/stream'), 'stream')
  assert.equal(getSectionFromPathname('/classes/1/members'), 'members')
  assert.equal(getSectionFromPathname('/classes/1/progress'), 'progress')
  assert.equal(getSectionFromPathname('/home'), 'default')
  assert.ok(HIDDEN_SECTIONS.includes('auth'))
  assert.ok(HIDDEN_SECTIONS.includes('quiz-taking'))
})

test('FE-MO-03: pickEffect avoids immediate repeats when pool has multiple items and getEffectMeta resolves', () => {
  for (let i = 0; i < 20; i++) {
    const picked = pickEffect(EFFECTS.submit, 'paw-stamp')
    assert.notEqual(picked, 'paw-stamp')
    assert.ok(getEffectMeta('submit', picked))
  }
  assert.equal(pickEffect(EFFECTS.assign, 'fish-catch'), 'fish-catch')
  assert.equal(getEffectMeta('assign', 'fish-catch')?.durationMs, 3000)
  assert.equal(getEffectMeta('unknown', 'paw-stamp'), null)
})

test('Welcome v2 manifest and STRINGS completeness (24 testimonials with initials and no portrait slot, intro media, figures, mascot copy)', () => {
  assert.equal(ASSET_MANIFEST['auth-hero']?.src, '/assets/auth/hero-a.jpg')
  assert.equal(ASSET_MANIFEST['media-intro']?.type, 'image')
  assert.deepEqual(Object.keys(ASSET_MANIFEST).filter((key) => key.startsWith('avatar-')), [])
  assert.equal(new Set(SAMPLE_TESTIMONIALS.map((item) => item.name)).size, 24)
  for (const item of SAMPLE_TESTIMONIALS) assert.match(getInitials(item.name), /^[A-Z]{2}$/)
  assert.equal(STRINGS.mascot.submit, 'Turned in!')
  assert.equal(STRINGS.mascot.assign, 'Assigned!')
  assert.equal(STRINGS.welcome.nav.openApp, 'Open app')
  assert.equal(STRINGS.welcome.nav.signIn, 'Sign in')
  assert.equal(STRINGS.welcome.nav.signUp, 'Sign up')
  assert.ok(STRINGS.welcome.showcase.figures.weekly.className)
  assert.ok(STRINGS.welcome.showcase.figures.quick.scoreValue)
  assert.ok(STRINGS.welcome.showcase.figures.homework.gradeValue)
  assert.ok(STRINGS.welcome.showcase.figures.exam.reviewTitle)
  assert.equal(STRINGS.welcome.showcase.figures.checkins.stats.length, 3)
})
