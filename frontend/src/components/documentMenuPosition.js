/** Place the row menu in viewport coordinates, independently of table clipping. */
export function getDocumentMenuPosition(anchor, menu, viewport) {
  const margin = 8
  const gap = 4
  const maxWidth = Math.max(0, viewport.width - margin * 2)
  const maxHeight = Math.max(0, viewport.height - margin * 2)
  const width = Math.min(menu.width, maxWidth)
  const height = Math.min(menu.height, maxHeight)
  const below = anchor.bottom + gap
  const above = anchor.top - gap - height
  const preferredTop = below + height <= viewport.height - margin ? below : above
  const clamp = (value, min, max) => Math.min(Math.max(value, min), Math.max(min, max))

  return {
    top: clamp(preferredTop, margin, viewport.height - margin - height),
    left: clamp(anchor.right - width, margin, viewport.width - margin - width),
    maxWidth,
    maxHeight,
  }
}
