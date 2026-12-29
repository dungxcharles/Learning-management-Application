/**
 * PM-05: a toast sits at the bottom left. When action buttons are already there (long message, narrow screen),
 * return how many pixels to raise it so that it ends just above them; 0 when there is no free place below `minTop`.
 * Boxes are { left, top, right, bottom } in viewport pixels.
 */
export function getToastLift(toast, obstacles, { gap = 8, minTop = 0 } = {}) {
  const height = toast.bottom - toast.top
  let bottom = toast.bottom
  for (;;) {
    const hit = obstacles.filter((box) => box.left < toast.right && box.right > toast.left
      && box.top < bottom && box.bottom > bottom - height)
    if (hit.length === 0) return toast.bottom - bottom
    bottom = Math.min(...hit.map((box) => box.top)) - gap
    if (bottom - height < minTop) return 0
  }
}

const PAGE_ACTIONS = '.app-main-content .btn, .mascot'
const DIALOG_ACTIONS = '[role="dialog"] button'

/** Reads the buttons now on screen: those of the open dialog, or else those of the page and the mascot. */
export function measureToastLift(element) {
  const dialogOpen = Boolean(document.querySelector('[role="dialog"]'))
  const obstacles = [...document.querySelectorAll(dialogOpen ? DIALOG_ACTIONS : PAGE_ACTIONS)]
    .map((node) => node.getBoundingClientRect())
    .filter((box) => box.width > 0 && box.height > 0)
  // offset* ignores the entrance transform of the toast.
  const { offsetLeft: left, offsetTop: top, offsetWidth, offsetHeight } = element
  return getToastLift(
    { left, top, right: left + offsetWidth, bottom: top + offsetHeight },
    obstacles,
    { minTop: window.innerHeight / 4 },
  )
}
