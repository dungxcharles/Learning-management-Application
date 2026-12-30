import test from 'node:test'
import assert from 'node:assert/strict'
import { existsSync, readFileSync, readdirSync } from 'node:fs'

const frontendRoot = new URL('../', import.meta.url)
const repoRoot = new URL('../../', import.meta.url)

const readFrontend = (rel) => readFileSync(new URL(rel, frontendRoot), 'utf8')
const readRepo = (rel) => readFileSync(new URL(rel, repoRoot), 'utf8')

const walkFiles = (baseUrl, relDir, filter) =>
  readdirSync(new URL(relDir, baseUrl), { recursive: true })
    .map((name) => `${relDir}${String(name).replaceAll('\\', '/')}`)
    .filter(filter)

const jsSources = walkFiles(frontendRoot, 'src/', (name) => /\.(js|jsx)$/.test(name))

function stripComments(code) {
  return code
    .replace(/\/\*[\s\S]*?\*\//g, '')
    .replace(/(^|[^:\\])\/\/[^\n]*/g, '$1')
}

test('DRIFT-07: UI pages and components must not import api/axios directly (Technical Spec §1)', () => {
  const uiFiles = jsSources.filter((name) => name.startsWith('src/pages/') || name.startsWith('src/components/'))
  const violations = uiFiles.filter((name) => /from\s+['"][^'"]*api\/axios(?:\.js)?['"]/.test(readFrontend(name)))
  assert.deepEqual(violations, [])
})

test('DRIFT-08: mock/db.js is isolated to DEV-only DemoStatesPage (FE-D-01, AUD-07)', () => {
  const nonMockFiles = jsSources.filter((name) => !name.startsWith('src/mock/'))
  const importers = nonMockFiles.filter((name) => /mock\/db(?:\.js)?/.test(readFrontend(name)))
  assert.deepEqual(importers, ['src/pages/DemoStatesPage.jsx'])

  const routes = readFrontend('src/routes.jsx')
  assert.match(routes, /import\.meta\.env\.DEV[\s\S]*DemoStatesPage/)
  assert.match(routes, /path="\/demo-states"/)
})

test('DRIFT-09: frontend/package.json stays strictly within approved dependencies (FE-D-05, FE-D-06)', () => {
  const pkg = JSON.parse(readFrontend('package.json'))
  assert.deepEqual(Object.keys(pkg.dependencies || {}).sort(), [
    'axios',
    'react',
    'react-dom',
    'react-router-dom',
  ])
  assert.deepEqual(Object.keys(pkg.devDependencies || {}).sort(), [
    '@vitejs/plugin-react',
    'vite',
  ])
})

test('DRIFT-10: no Vietnamese diacritics leak into production UI code or string tables (FE-D-02)', () => {
  const vietnamese = /[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]/
  const violations = []
  for (const file of jsSources) {
    if (file.startsWith('src/mock/') || file === 'src/pages/DemoStatesPage.jsx') continue
    const stripped = stripComments(readFrontend(file))
    stripped.split('\n').forEach((line, index) => {
      if (vietnamese.test(line)) violations.push(`${file}:${index + 1}`)
    })
  }
  assert.deepEqual(violations, [])
})

test('DRIFT-11: no dangerouslySetInnerHTML or eval() in frontend source (Technical Spec §4)', () => {
  const violations = jsSources.filter((name) => {
    const code = stripComments(readFrontend(name))
    return /\bdangerouslySetInnerHTML\b|\beval\s*\(/.test(code)
  })
  assert.deepEqual(violations, [])
})

test('DRIFT-12: deadline evaluation modules never trust client Date.now() (Spec §5.2, AUD-05)', () => {
  const deadlineModules = [
    'src/services/globalStatusFilter.js',
    'src/components/class/quizEditPolicy.js',
    'src/components/class/assignmentSavePublish.js',
  ]
  const violations = deadlineModules.filter((name) => /\bDate\.now\s*\(/.test(stripComments(readFrontend(name))))
  assert.deepEqual(violations, [])
})

test('DRIFT-13: all 6 SDD frontend specs exist and stay 1-to-1 synchronized with src/ modules', () => {
  const specFiles = [
    'docs/frontend/README.md',
    'docs/frontend/wireframes-spec.md',
    'docs/frontend/design-system-spec.md',
    'docs/frontend/component-spec.md',
    'docs/frontend/technical-spec.md',
    'docs/frontend/testing-and-anti-drift-spec.md',
  ]
  for (const file of specFiles) {
    assert.ok(existsSync(new URL(file, repoRoot)), `Missing SDD spec file: ${file}`)
  }

  const combinedSpec = `${readRepo('docs/frontend/component-spec.md')}\n${readRepo('docs/frontend/technical-spec.md')}`
  const trackedFiles = [
    ...walkFiles(frontendRoot, 'src/pages/', (n) => n.endsWith('.jsx')),
    ...walkFiles(frontendRoot, 'src/components/', (n) => n.endsWith('.jsx')),
    ...walkFiles(frontendRoot, 'src/hooks/', (n) => n.endsWith('.js')),
    ...walkFiles(frontendRoot, 'src/services/', (n) => n.endsWith('.js')),
  ]

  const undocumented = trackedFiles.filter((file) => {
    const basename = file.split('/').pop()
    const stem = basename.replace(/\.(jsx|js)$/, '')
    return !combinedSpec.includes(basename) && !combinedSpec.includes(stem)
  })
  assert.deepEqual(undocumented, [], `Undocumented frontend modules: ${undocumented.join(', ')}`)
})
