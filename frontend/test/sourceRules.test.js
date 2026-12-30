import test from 'node:test'
import assert from 'node:assert/strict'
import { existsSync, readFileSync, readdirSync } from 'node:fs'
import { ASSET_MANIFEST } from '../src/assets/manifest.js'

const root = new URL('../', import.meta.url)
const read = (path) => readFileSync(new URL(path, root), 'utf8')
const sources = readdirSync(new URL('src/', root), { recursive: true })
  .map((name) => `src/${String(name).replaceAll('\\', '/')}`)
  .filter((name) => /\.(css|js|jsx)$/.test(name))
const scan = (pattern, { skip = [] } = {}) => sources
  .filter((name) => !skip.includes(name))
  .flatMap((name) => read(name).split('\n').flatMap((line, i) => (pattern.test(line) ? [`${name}:${i + 1}`] : [])))

test('KT-025: colours are written only in tokens.css (ui-spec §4.4)', () => {
  // HeroShaderBackground converts token values for WebGL; it contains no colour of its own.
  const skip = ['src/styles/tokens.css', 'src/components/welcome/HeroShaderBackground.jsx']
  assert.deepEqual(scan(/\brgba?\(\s*\d|\bhsla?\(\s*\d/i, { skip }), [])
  assert.deepEqual(scan(/:\s*['"]?#(?:[0-9a-f]{8}|[0-9a-f]{6}|[0-9a-f]{3,4})\b/i, { skip }), [])
})

test('KT-025: fonts are served by the app itself, with their licences', () => {
  assert.doesNotMatch(read('index.html'), /googleapis|gstatic|preconnect/)
  assert.deepEqual(scan(/fonts\.(googleapis|gstatic)\.com/), [])
  const css = read('src/styles/fonts.css')
  const files = [...css.matchAll(/url\('([^']+)'\)/g)].map((match) => match[1])
  assert.equal(files.length, 4)
  for (const file of files) {
    assert.match(file, /^\/assets\/fonts\//)
    assert.equal(readFileSync(new URL(`public${file}`, root)).subarray(0, 4).toString('latin1'), 'wOF2', file)
  }
  assert.equal(css.match(/font-display: swap/g).length, 4)
  for (const font of ['PlusJakartaSans', 'JetBrainsMono']) {
    assert.match(read(`public/assets/fonts/${font}-OFL.txt`), /SIL Open Font License, Version 1\.1/i)
  }
})

test('KT-006, KT-025: every manifest slot points to a file (including video posters), and no portrait photo is left', () => {
  for (const [slot, asset] of Object.entries(ASSET_MANIFEST)) {
    assert.ok(existsSync(new URL(`public${asset.src}`, root)), `${slot}: ${asset.src}`)
    if (asset.poster) {
      assert.ok(existsSync(new URL(`public${asset.poster}`, root)), `${slot} poster: ${asset.poster}`)
    }
  }
  assert.equal(existsSync(new URL('public/assets/avatars', root)), false)
})

test('KT-005: dates are formatted only by utils/dateTime.js', () => {
  assert.deepEqual(scan(/toLocale(Date|Time)?String\(|Intl\.DateTimeFormat/), [])
})

test('KT-004: a table row that opens something on click also contains a real button', () => {
  const rows = sources.filter((name) => name.endsWith('.jsx'))
    .flatMap((name) => [...read(name).matchAll(/<tr\b[\s\S]*?<\/tr>/g)].map((match) => ({ name, row: match[0] })))
    .filter(({ row }) => /^<tr\b[^]*?\n?\s*onClick=/.test(row.slice(0, row.indexOf('<td'))))
  assert.ok(rows.length > 0, 'the teacher attempt rows of QuizResultView must be found')
  for (const { name, row } of rows) assert.match(row, /<button\b/, `${name}: the row works with a mouse only`)
})

test('KT-011: the Edit Class dialog is filled from the current class every time it opens', () => {
  const page = read('src/pages/ClassDetailPage.jsx')
  const openings = [...page.matchAll(/setShowEditModal\(true\)/g)]
  assert.equal(openings.length, 1, 'one single place opens the dialog')
  const before = page.slice(page.lastIndexOf('=> {', openings[0].index), openings[0].index)
  for (const reset of ['setEditName(cls.name)', "setEditDesc(cls.description ?? '')", "setEditError('')"]) assert.ok(before.includes(reset), reset)
})

test('KT-017: the progress cards follow the width of their container, not of the window', () => {
  const css = sources.filter((name) => name.endsWith('.css')).map(read).join('\n')
  assert.match(css, /\.progress-content \{\s*container-type: inline-size;/)
  const rules = [...css.matchAll(/(@(?:media|container)[^{]*)\{\s*\.progress-kpi-grid \{\s*grid-template-columns: repeat\((\d)/g)].map((match) => [match[1].trim(), match[2]])
  assert.deepEqual(rules, [['@container (min-width: 540px)', '3'], ['@container (min-width: 780px)', '6']])
  assert.match(read('src/components/class/ProgressTab.jsx'), /className="progress-content"[\s\S]*progress-kpi-grid/)
})

test('PM-08: the Welcome background covers the screen and gives its canvas a size', () => {
  assert.match(read('src/pages/WelcomePage.jsx'), /className="welcome-bg-fixed"[^>]*>\s*<HeroShaderBackground \/>/)
  assert.match(read('src/components/welcome/HeroShaderBackground.jsx'), /className=\{isReady \? 'is-ready' : ''\}/)
  assert.match(read('src/index.css'), /@import '\.\/styles\/welcome-v2\.css'/)
  const css = read('src/styles/welcome-v2.css')
  const rule = (selector) => {
    const start = css.indexOf(`\n${selector} {`)
    assert.notEqual(start, -1, `missing rule: ${selector}`)
    return css.slice(start, css.indexOf('\n}', start))
  }
  const layer = rule('.welcome-bg-fixed')
  for (const part of [/position: fixed;/, /inset: 0;/, /z-index: 0;/, /pointer-events: none;/, /background: radial-gradient\(/]) {
    assert.match(layer, part)
  }
  const canvas = rule('.welcome-bg-fixed canvas')
  for (const part of [/width: 100%;/, /height: 100%;/, /opacity: 0;/]) assert.match(canvas, part)
  assert.match(rule('.welcome-bg-fixed canvas.is-ready'), /opacity: 1;/)
})

test('PM-09: the Assigned! effect is played once, only after a successful publish', () => {
  const page = read('src/components/class/AssignmentsTab.jsx')
  assert.equal(page.match(/mascot\.play\('assign'\)/g)?.length, 1)
  assert.match(page, /if \(outcome\.status === 'published'\) \{[^}]*\}\)\s*mascot\.play\('assign'\)/)
})

test('PM-10: Tutorial rows waiting to slide in do not make Welcome scroll sideways', () => {
  assert.match(read('src/components/welcome/TutorialRows.jsx'), /<section id="tutorials" className="tutorials-section">/)
  const css = read('src/styles/welcome-v2.css')
  const section = css.match(/\n\.tutorials-section \{([^}]*)\}/)?.[1] ?? ''
  assert.match(section, /overflow-x: clip;/)
  assert.doesNotMatch(section, /overflow(-[xy])?: (hidden|auto|scroll)/)
})
