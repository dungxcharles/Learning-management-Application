import test from 'node:test'
import assert from 'node:assert/strict'
import { buildClassBreadcrumbTrail, getTabLabel } from '../src/components/breadcrumbTrail.js'

test('getTabLabel maps known class tabs and falls back to Stream', () => {
  assert.equal(getTabLabel('stream'), 'Stream')
  assert.equal(getTabLabel('documents'), 'Documents')
  assert.equal(getTabLabel('quizzes'), 'Quizzes')
  assert.equal(getTabLabel('assignments'), 'Assignments')
  assert.equal(getTabLabel('members'), 'Members')
  assert.equal(getTabLabel('progress'), 'Progress')
  assert.equal(getTabLabel('unknown'), 'Stream')
  assert.equal(getTabLabel(null), 'Stream')
})

test('buildClassBreadcrumbTrail builds two-level trail for class tabs', () => {
  const items = buildClassBreadcrumbTrail({
    classId: 42,
    className: 'Applied Algorithms',
    activeTab: 'assignments',
  })

  assert.deepEqual(items, [
    { label: 'Classes', to: '/classes', title: 'Classes' },
    { label: 'Applied Algorithms', to: null, title: 'Applied Algorithms' },
  ])
})

test('buildClassBreadcrumbTrail builds four-level trail for sub-views', () => {
  const items = buildClassBreadcrumbTrail({
    classId: '7',
    className: 'Applied Algorithms',
    activeTab: 'assignments',
    subLabel: 'Homework 1: Graph Lab',
  })

  assert.deepEqual(items, [
    { label: 'Classes', to: '/classes', title: 'Classes' },
    { label: 'Applied Algorithms', to: '/classes/7/stream', title: 'Applied Algorithms' },
    { label: 'Assignments', to: '/classes/7/assignments', title: 'Assignments' },
    { label: 'Homework 1: Graph Lab', to: null, title: 'Homework 1: Graph Lab' },
  ])
})

test('buildClassBreadcrumbTrail handles null, empty, and very long class names safely', () => {
  const fallback = buildClassBreadcrumbTrail({ classId: 1, className: '   ' })
  assert.equal(fallback[1].label, 'Class')
  assert.equal(fallback[1].title, 'Class')

  const longName = 'A'.repeat(150)
  const longTrail = buildClassBreadcrumbTrail({
    classId: 9,
    className: longName,
    activeTab: 'quizzes',
    subLabel: 'Midterm Quiz Results',
  })
  assert.equal(longTrail.length, 4)
  assert.equal(longTrail[1].label, longName)
  assert.equal(longTrail[1].title, longName)
  assert.equal(longTrail[2].to, '/classes/9/quizzes')
  assert.equal(longTrail[3].to, null)
})
