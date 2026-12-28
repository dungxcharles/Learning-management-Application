import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import {
  buildStudentResults,
  buildTeacherResults,
  collectStudentResults,
  collectTeacherResults,
} from '../src/services/overviewResultsData.js'

const dateTimeModuleUrl = new URL('../src/utils/dateTime.js', import.meta.url).href
const testDir = fileURLToPath(new URL('.', import.meta.url))

test('student results keep score 0.00 distinct from Awaiting grade, include submitTime, and build exact targets', async () => {
  const classes = [{ id: 1, name: 'Physics' }]
  const res = await collectStudentResults(
    classes,
    {
      readResource: async (_classId, source) => {
        if (source === 'quizzes') {
          return [
            { id: 10, classId: 1, title: 'Quiz Zero', status: 'PUBLISHED', studentStatus: 'SUBMITTED', attemptId: 501, score: 0 },
            { id: 11, classId: 1, title: 'Quiz InProgress', status: 'PUBLISHED', studentStatus: 'IN_PROGRESS', attemptId: 502, score: null },
            { id: 12, classId: 1, title: 'Quiz NotStarted', status: 'PUBLISHED', studentStatus: 'NOT_STARTED', attemptId: null, score: null },
          ]
        }
        return [
          {
            id: 20, classId: 1, title: 'Asg Ungraded', status: 'PUBLISHED', studentStatus: 'SUBMITTED',
            ownSubmission: { id: 801, submittedAt: '2026-12-27T11:00:00.000000Z', score: null },
          },
          {
            id: 21, classId: 1, title: 'Asg Graded Zero', status: 'PUBLISHED', studentStatus: 'GRADED',
            ownSubmission: { id: 802, submittedAt: '2026-12-27T10:30:00.000000Z', score: 0 },
          },
          {
            id: 22, classId: 1, title: 'Asg Graded High', status: 'PUBLISHED', studentStatus: 'GRADED',
            ownSubmission: { id: 803, submittedAt: '2026-12-27T12:00:00.000000Z', score: 8.5 },
          },
          {
            id: 23, classId: 1, title: 'Asg Missing', status: 'PUBLISHED', studentStatus: 'MISSING',
            ownSubmission: null,
          },
        ]
      },
      readAttemptResult: async (attemptId) => {
        assert.equal(attemptId, 501)
        return { attemptId: 501, submitTime: '2026-12-27T11:30:00.000000Z', score: 0 }
      },
    },
  )

  assert.equal(res.failures.length, 0)
  assert.equal(res.items.length, 4)
  assert.deepEqual(
    res.items.map((item) => ({
      title: item.title,
      type: item.type,
      score: item.score,
      numericScore: item.numericScore,
      isAwaitingGrade: item.isAwaitingGrade,
      targetPath: item.targetPath,
    })),
    [
      { title: 'Asg Graded High', type: 'Assignment', score: '8.50', numericScore: 8.5, isAwaitingGrade: false, targetPath: '/classes/1/assignments?assignmentId=22' },
      { title: 'Quiz Zero', type: 'Quiz', score: '0.00', numericScore: 0, isAwaitingGrade: false, targetPath: '/classes/1/quizzes?quizId=10' },
      { title: 'Asg Ungraded', type: 'Assignment', score: null, numericScore: null, isAwaitingGrade: true, targetPath: '/classes/1/assignments?assignmentId=20' },
      { title: 'Asg Graded Zero', type: 'Assignment', score: '0.00', numericScore: 0, isAwaitingGrade: false, targetPath: '/classes/1/assignments?assignmentId=21' },
    ],
  )
  assert.equal(res.items[1].submittedAt, '2026-12-27T11:30:00.000000Z')
})

test('teacher results read stats directly from LP-01..04 without client recalculation, preserve 0.00 vs em-dash, and cap concurrency <= 4', async () => {
  let active = 0
  let peak = 0
  const progressCalls = []
  const classes = [
    { id: 1, name: 'Class A' },
    { id: 2, name: 'Class B' },
  ]

  const res = await collectTeacherResults(classes, {
    readResource: async (classId, source) => {
      if (classId === 1 && source === 'quizzes') {
        return [
          { id: 101, classId: 1, title: 'Draft Quiz Ignored', status: 'DRAFT', deadline: '2027-01-01T10:00:00Z' },
          { id: 102, classId: 1, title: 'Quiz 3.34', status: 'PUBLISHED', deadline: '2026-12-28T10:00:00Z' },
          { id: 103, classId: 1, title: 'Quiz Unscored', status: 'PUBLISHED', deadline: '2026-12-29T10:00:00Z' },
        ]
      }
      if (classId === 1 && source === 'assignments') {
        return [
          { id: 201, classId: 1, title: 'Asg 4.00', status: 'PUBLISHED', deadline: '2026-12-30T10:00:00Z' },
          { id: 202, classId: 1, title: 'Asg Zero Avg', status: 'PUBLISHED', deadline: '2026-12-27T10:00:00Z' },
        ]
      }
      if (classId === 2 && source === 'quizzes') {
        return [
          { id: 301, classId: 2, title: 'Class B Quiz 1', status: 'PUBLISHED', deadline: '2026-12-26T10:00:00Z' },
          { id: 302, classId: 2, title: 'Class B Quiz 2', status: 'PUBLISHED', deadline: '2026-12-25T10:00:00Z' },
        ]
      }
      return []
    },
    readProgress: async (classId, type, id) => {
      progressCalls.push(`${classId}:${type}:${id}`)
      active += 1
      peak = Math.max(peak, active)
      await new Promise((resolve) => setTimeout(resolve, 4))
      active -= 1
      // Intentionally omit students[] to prove values come strictly from server stats.
      if (id === 102) return { stats: { eligible: 10, completed: 6, incomplete: 4, average: 3.34, max: 6.67, min: 0 } }
      if (id === 103) return { stats: { eligible: 5, completed: 0, incomplete: 5, average: null, max: null, min: null } }
      if (id === 201) return { stats: { eligible: 4, completed: 3, incomplete: 1, submitted: 3, graded: 2, average: 4, max: 8, min: 0 } }
      if (id === 202) return { stats: { eligible: 2, completed: 1, incomplete: 1, submitted: 1, graded: 1, average: 0, max: 0, min: 0 } }
      return { stats: { eligible: 3, completed: 2, incomplete: 1, average: 7.5, max: 9, min: 6 } }
    },
  })

  assert.equal(progressCalls.length, 6)
  assert.ok(peak <= 4 && peak >= 2, `expected bounded concurrency <= 4, got ${peak}`)
  assert.equal(res.failures.length, 0)
  assert.equal(res.items.some((i) => i.title === 'Draft Quiz Ignored'), false)

  const byId = Object.fromEntries(res.items.map((item) => [item.id, item]))
  assert.deepEqual(
    { completed: byId[102].completed, eligible: byId[102].eligible, average: byId[102].average },
    { completed: 6, eligible: 10, average: '3.34' },
  )
  assert.deepEqual(
    { completed: byId[103].completed, eligible: byId[103].eligible, average: byId[103].average, numericAverage: byId[103].numericAverage },
    { completed: 0, eligible: 5, average: '—', numericAverage: null },
  )
  assert.deepEqual(
    { completed: byId[201].completed, eligible: byId[201].eligible, average: byId[201].average },
    { completed: 3, eligible: 4, average: '4.00' },
  )
  assert.deepEqual(
    { completed: byId[202].completed, eligible: byId[202].eligible, average: byId[202].average, numericAverage: byId[202].numericAverage },
    { completed: 1, eligible: 2, average: '0.00', numericAverage: 0 },
  )
  assert.equal(byId[201].targetPath, '/classes/1/progress?type=assignment&id=201')
  assert.equal(byId[102].targetPath, '/classes/1/progress?type=quiz&id=102')
})

test('teacher results surface missing stats or progress failure and Retry calls only failed items', async () => {
  const classes = [{ id: 1, name: 'Class A' }]
  const resourceCalls = []
  const progressCalls = []

  const first = await collectTeacherResults(classes, {
    readResource: async (classId, source) => {
      resourceCalls.push(`${classId}:${source}`)
      if (source === 'quizzes') {
        return [
          { id: 1, classId: 1, title: 'Quiz OK', status: 'PUBLISHED', deadline: '2026-12-28T10:00:00Z' },
          { id: 2, classId: 1, title: 'Quiz Bad Stats', status: 'PUBLISHED', deadline: '2026-12-27T10:00:00Z' },
        ]
      }
      return []
    },
    readProgress: async (_classId, _type, id) => {
      progressCalls.push(id)
      if (id === 2) return { students: [] } // missing stats must fail explicitly
      return { stats: { eligible: 2, completed: 2, incomplete: 0, average: 9 } }
    },
  })

  assert.equal(first.items.length, 1)
  assert.equal(first.failures.length, 1)
  assert.equal(first.failures[0].label, 'Class A — Quiz Bad Stats')

  const retryResources = []
  const retryProgress = []
  const second = await collectTeacherResults(
    classes,
    {
      readResource: async (classId, source) => {
        retryResources.push(`${classId}:${source}`)
        return []
      },
      readProgress: async (_classId, _type, id) => {
        retryProgress.push(id)
        return { stats: { eligible: 2, completed: 1, incomplete: 1, average: 5 } }
      },
    },
    { previous: first },
  )

  assert.deepEqual(retryResources, [])
  assert.deepEqual(retryProgress, [2])
  assert.equal(second.failures.length, 0)
  assert.equal(second.items.length, 2)
  assert.equal(second.items.find((i) => i.id === 2).average, '5.00')

  // Abort stops requests before starting
  const aborted = new AbortController()
  aborted.abort()
  let called = 0
  const empty = await collectTeacherResults(
    classes,
    { readResource: async () => { called += 1; return [] }, readProgress: async () => { called += 1; return {} } },
    { signal: aborted.signal },
  )
  assert.equal(called, 0)
  assert.deepEqual(empty.items, [])
  assert.deepEqual(buildStudentResults([]), [])
  assert.deepEqual(buildTeacherResults([]), [])
})

test('Results GMT+7 formatting is identical across UTC, Asia/Ho_Chi_Minh, and America/Los_Angeles', () => {
  const iso = '2026-12-27T18:05:00.000000Z'
  const expected = '28/12/2026 01:05'
  for (const tz of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
    const out = execFileSync(
      process.execPath,
      ['--input-type=module', '-e', `import { formatDateTimeGmt7 } from ${JSON.stringify(dateTimeModuleUrl)}; console.log(formatDateTimeGmt7(${JSON.stringify(iso)}));`],
      { cwd: testDir, env: { ...process.env, TZ: tz }, encoding: 'utf8' },
    ).trim()
    assert.equal(out, expected, `Expected ${expected} in TZ=${tz}, got ${out}`)
  }
})

test('production overview pages have zero imports of legacyOverviewService, legacyStreamService, or mock/db.js', () => {
  const pages = [
    '../src/pages/HomePage.jsx',
    '../src/pages/OverviewDocumentsPage.jsx',
    '../src/pages/ResultsPage.jsx',
  ]
  const forbidden = /(legacyOverviewService|legacyStreamService|mock\/db\.js)/
  for (const rel of pages) {
    const source = readFileSync(new URL(rel, import.meta.url), 'utf8')
    assert.equal(forbidden.test(source), false, `${rel} must not reference legacy/mock modules`)
  }
})
