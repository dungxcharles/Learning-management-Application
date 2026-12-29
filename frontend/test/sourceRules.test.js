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

test('KT-006, KT-025: every manifest slot points to a file, and no portrait photo is left', () => {
  for (const [slot, asset] of Object.entries(ASSET_MANIFEST)) {
    assert.ok(existsSync(new URL(`public${asset.src}`, root)), `${slot}: ${asset.src}`)
  }
  assert.equal(existsSync(new URL('public/assets/avatars', root)), false)
})

test('KT-005: dates are formatted only by utils/dateTime.js', () => {
  assert.deepEqual(scan(/toLocale(Date|Time)?String\(|Intl\.DateTimeFormat/), [])
})
