import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'
import { buildHomeOverview, collectHomeSources } from '../src/services/overviewHomeData.js'

const dateTimeModuleUrl = new URL('../src/utils/dateTime.js', import.meta.url).href
const testDir = fileURLToPath(new URL('.', import.meta.url))

test('recent activity uses publishedAt ?? createdAt, STAB-09 tie-break, excludes DRAFT, never uses deadline, caps at 15', async () => {
  const sameTs = '2026-12-27T10:00:00.123456Z'
  const classes = [
    { id: 1, name: 'Algorithms' },
    { id: 2, name: 'Databases' },
  ]
  const batches = await collectHomeSources(classes, async (classId, source) => {
    if (classId === 1 && source === 'documents') {
      return [
        { id: 11, classId: 1, title: 'Tie Doc', originalFileName: 'a.pdf', createdAt: sameTs },
        ...Array.from({ length: 14 }, (_, i) => ({
          id: 200 + i,
          classId: 1,
          title: `Older Doc ${i}`,
          originalFileName: `d${i}.pdf`,
          createdAt: `2026-12-20T0${Math.floor(i / 6)}:${String((i % 6) * 10).padStart(2, '0')}:00.000000Z`,
        })),
      ]
    }
    if (classId === 1 && source === 'quizzes') {
      return [
        {
          id: 21, classId: 1, title: 'Draft Quiz Hidden', status: 'DRAFT',
          createdAt: '2026-12-28T12:00:00Z', publishedAt: null, deadline: '2027-01-05T10:00:00Z', serverTime: sameTs,
        },
        {
          id: 22, classId: 1, title: 'Tie Quiz Published', status: 'PUBLISHED',
          createdAt: '2026-12-20T00:00:00Z', publishedAt: sameTs, deadline: '2027-06-01T10:00:00Z', serverTime: sameTs,
        },
        {
          id: 23, classId: 1, title: 'Legacy Quiz Created', status: 'PUBLISHED',
          createdAt: '2026-12-27T09:00:00.000000Z', publishedAt: null, deadline: '2027-09-01T10:00:00Z', serverTime: sameTs,
        },
      ]
    }
    if (classId === 2 && source === 'assignments') {
      return [
        {
          id: 31, classId: 2, title: 'Tie Assignment Published', status: 'PUBLISHED',
          createdAt: '2026-12-19T00:00:00Z', publishedAt: sameTs, deadline: '2027-08-01T10:00:00Z', serverTime: sameTs,
        },
        {
          id: 32, classId: 2, title: 'Newest Assignment', status: 'PUBLISHED',
          createdAt: '2026-12-19T00:00:00Z', publishedAt: '2026-12-27T10:00:00.123457Z', deadline: '2026-12-29T10:00:00Z', serverTime: sameTs,
        },
      ]
    }
    return []
  })

  const overview = buildHomeOverview(batches, 'STUDENT')
  assert.equal(overview.activity.length, 15)
  assert.deepEqual(
    overview.activity.slice(0, 5).map((e) => `${e.kind}:${e.id}:${e.timeLabel}`),
    [
      'ASSIGNMENT:32:Published',
      'DOCUMENT:11:Posted',
      'QUIZ:22:Published',
      'ASSIGNMENT:31:Published',
      'QUIZ:23:Created',
    ],
  )
  assert.equal(overview.activity.some((e) => e.title === 'Draft Quiz Hidden'), false)
  // Legacy Quiz 23 has far-future deadline 2027-09-01, yet stays ordered by createdAt (5th, not 1st).
  assert.equal(overview.activity[4].occurredAt, '2026-12-27T09:00:00.000000Z')
  assert.equal(overview.activity[4].targetPath, '/classes/1/quizzes?quizId=23')
  assert.equal(overview.activity[1].targetPath, '/classes/1/documents?documentId=11')
  assert.equal(overview.activity[0].targetPath, '/classes/2/assignments?assignmentId=32')
})

test('upcoming deadlines uses serverTime, sorts deadline ASC, caps at 6, and excludes submitted/graded for Student', async () => {
  // Server clock is set in 2030 to prove client Date.now() is never used.
  const serverTime = '2030-05-01T10:00:00.000000Z'
  const classes = [{ id: 1, name: 'Class A' }]
  const batches = await collectHomeSources(classes, async (_id, source) => {
    if (source === 'quizzes') {
      return [
        { id: 1, classId: 1, title: 'Past Due Quiz', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-01T09:59:59.999999Z', serverTime, studentStatus: 'EXPIRED' },
        { id: 2, classId: 1, title: 'Submitted Future Quiz', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-02T10:00:00Z', serverTime, studentStatus: 'SUBMITTED' },
        { id: 3, classId: 1, title: 'Due #1 Quiz', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-02T12:00:00Z', serverTime, studentStatus: 'NOT_STARTED' },
        { id: 4, classId: 1, title: 'Due #2 InProgress', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-03T12:00:00Z', serverTime, studentStatus: 'IN_PROGRESS' },
        { id: 5, classId: 1, title: 'Draft Future', status: 'DRAFT', createdAt: '2030-04-01T00:00:00Z', publishedAt: null, deadline: '2030-05-01T11:00:00Z', serverTime, studentStatus: null },
      ]
    }
    if (source === 'assignments') {
      return [
        { id: 10, classId: 1, title: 'Submitted Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-02T11:00:00Z', serverTime, studentStatus: 'SUBMITTED' },
        { id: 11, classId: 1, title: 'Graded Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-02T11:30:00Z', serverTime, studentStatus: 'GRADED' },
        { id: 12, classId: 1, title: 'Due #3 Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-04T12:00:00Z', serverTime, studentStatus: 'NOT_SUBMITTED' },
        { id: 13, classId: 1, title: 'Due #4 Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-05T12:00:00Z', serverTime, studentStatus: 'NOT_SUBMITTED' },
        { id: 14, classId: 1, title: 'Due #5 Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-06T12:00:00Z', serverTime, studentStatus: 'NOT_SUBMITTED' },
        { id: 15, classId: 1, title: 'Due #6 Asg', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-07T12:00:00Z', serverTime, studentStatus: 'NOT_SUBMITTED' },
        { id: 16, classId: 1, title: 'Due #7 Overflow', status: 'PUBLISHED', createdAt: '2030-04-01T00:00:00Z', publishedAt: '2030-04-01T00:00:00Z', deadline: '2030-05-08T12:00:00Z', serverTime, studentStatus: 'NOT_SUBMITTED' },
      ]
    }
    return []
  })

  const studentView = buildHomeOverview(batches, 'STUDENT')
  assert.equal(studentView.deadlines.length, 6)
  assert.deepEqual(
    studentView.deadlines.map((d) => d.title),
    ['Due #1 Quiz', 'Due #2 InProgress', 'Due #3 Asg', 'Due #4 Asg', 'Due #5 Asg', 'Due #6 Asg'],
  )

  const teacherView = buildHomeOverview(batches, 'TEACHER')
  assert.equal(teacherView.deadlines.length, 6)
  assert.deepEqual(
    teacherView.deadlines.slice(0, 4).map((d) => d.title),
    ['Submitted Future Quiz', 'Submitted Asg', 'Graded Asg', 'Due #1 Quiz'],
  )
})

test('collectHomeSources bounds concurrency to <= 4, retries only failed tasks, and respects AbortController', async () => {
  let active = 0
  let peak = 0
  let calls = []
  const classes = [
    { id: 1, name: 'C1' },
    { id: 2, name: 'C2' },
    { id: 3, name: 'C3' },
  ]

  const first = await collectHomeSources(classes, async (classId, source) => {
    calls.push(`${classId}:${source}`)
    active += 1
    peak = Math.max(peak, active)
    await new Promise((resolve) => setTimeout(resolve, 4))
    active -= 1
    if (classId === 2 && source === 'documents') throw Object.assign(new Error('boom'), { status: 500 })
    return []
  })

  assert.equal(calls.length, 9)
  assert.equal(peak, 4)
  const overview1 = buildHomeOverview(first, 'TEACHER')
  assert.equal(overview1.failures.length, 1)
  assert.equal(overview1.failures[0].key, '2:documents')
  assert.equal(overview1.hasActivityFailure, true)
  assert.equal(overview1.hasDeadlineFailure, false)

  // Retry must only re-call 2:documents
  const retryCalls = []
  const second = await collectHomeSources(
    classes,
    async (classId, source) => {
      retryCalls.push(`${classId}:${source}`)
      return [{ id: 50, classId, title: 'Recovered Doc', originalFileName: 'r.pdf', createdAt: '2026-12-27T11:00:00Z' }]
    },
    { previousBatches: first },
  )
  assert.deepEqual(retryCalls, ['2:documents'])
  const overview2 = buildHomeOverview(second, 'TEACHER')
  assert.equal(overview2.failures.length, 0)
  assert.equal(overview2.activity.length, 1)
  assert.equal(overview2.activity[0].title, 'Recovered Doc')

  // Zero classes / aborted signal -> zero calls
  let extra = 0
  assert.deepEqual(await collectHomeSources([], async () => { extra += 1; return [] }), [])
  const aborted = new AbortController()
  aborted.abort()
  assert.deepEqual(await collectHomeSources(classes, async () => { extra += 1; return [] }, { signal: aborted.signal }), [])
  assert.equal(extra, 0)
})

test('Home GMT+7 timestamps remain identical across UTC, Asia/Ho_Chi_Minh, and America/Los_Angeles', () => {
  const iso = '2026-12-27T17:45:00.000000Z'
  const expected = '28/12/2026 00:45'
  for (const tz of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
    const out = execFileSync(
      process.execPath,
      ['--input-type=module', '-e', `import { formatDateTimeGmt7 } from ${JSON.stringify(dateTimeModuleUrl)}; console.log(formatDateTimeGmt7(${JSON.stringify(iso)}));`],
      { cwd: testDir, env: { ...process.env, TZ: tz }, encoding: 'utf8' },
    ).trim()
    assert.equal(out, expected, `Expected ${expected} in TZ=${tz}, got ${out}`)
  }
})
