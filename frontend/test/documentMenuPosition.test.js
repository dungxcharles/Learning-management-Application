import test from 'node:test'
import assert from 'node:assert/strict'
import { getDocumentMenuPosition } from '../src/components/documentMenuPosition.js'

const menu = { width: 140, height: 151 }

test('one-row menu can extend below the table while remaining inside the viewport', () => {
  const anchor = { top: 375, bottom: 403, right: 1052 }
  const placed = getDocumentMenuPosition(anchor, menu, { width: 1105, height: 720 })
  assert.ok(placed.top > anchor.bottom)
  assert.ok(placed.top + menu.height > 435, 'table bottom must not constrain the overlay')
  assert.ok(placed.top + menu.height <= 712)
  assert.equal(placed.left + menu.width, anchor.right)
})

test('bottom-edge trigger opens the menu above itself', () => {
  const anchor = { top: 371, bottom: 399, right: 1037 }
  const placed = getDocumentMenuPosition(anchor, menu, { width: 1105, height: 480 })
  assert.ok(placed.top + menu.height < anchor.top)
  assert.ok(placed.top >= 8)
})

test('top-edge trigger opens below itself', () => {
  const anchor = { top: 92, bottom: 120, right: 1037 }
  const placed = getDocumentMenuPosition(anchor, menu, { width: 1105, height: 480 })
  assert.ok(placed.top > anchor.bottom)
  assert.ok(placed.top + menu.height <= 472)
})

test('menus stay within all viewport edges at narrow and desktop sizes', () => {
  for (const width of [768, 1105, 1920]) {
    for (const height of [240, 480, 720]) {
      for (const top of [0, 16, height / 2, height - 28]) {
        for (const right of [12, width / 2, width - 4]) {
          const placed = getDocumentMenuPosition({ top, bottom: top + 28, right }, menu, { width, height })
          assert.ok(placed.top >= 8)
          assert.ok(placed.left >= 8)
          assert.ok(placed.top + menu.height <= height - 8)
          assert.ok(placed.left + menu.width <= width - 8)
        }
      }
    }
  }
})

test('oversized overlays receive viewport limits and can scroll within those limits', () => {
  const viewport = { width: 320, height: 200 }
  const placed = getDocumentMenuPosition({ top: 50, bottom: 78, right: 315 }, { width: 800, height: 900 }, viewport)
  assert.ok(placed.maxHeight < 900)
  assert.ok(placed.maxWidth < 800)
  assert.ok(placed.top + placed.maxHeight <= viewport.height - 8)
  assert.ok(placed.left + placed.maxWidth <= viewport.width - 8)
})
