/** KT-012 / KT-003: quy tắc của Modal.jsx dưới dạng hàm thuần, không đụng DOM. */

/** Đang gửi thì không cách nào đóng được; Escape để hủy bộ gõ (IME) cũng không tính là đóng. */
export function canDismissModal({ busy = false, isComposing = false } = {}) {
  return !busy && !isComposing
}

/**
 * Vị trí cần đưa focus tới khi bấm Tab, hoặc null để trình duyệt tự xử lý.
 * `preceding`: số phần tử focus được đứng trước phần tử đang focus khi nó không nằm trong danh sách.
 */
export function getTabTarget({ count, index = -1, preceding = 0, inside = true, backward = false }) {
  if (count === 0) return -1
  const edge = backward ? count - 1 : 0
  if (!inside) return edge
  const leaving = index >= 0
    ? index === (backward ? 0 : count - 1)
    : preceding === (backward ? 0 : count)
  return leaving ? edge : null
}

/**
 * Nơi đặt focus sau mỗi lần modal render: 'keep', 'dialog' (đang gửi, mọi nút bị khóa),
 * 'previous' (nút vừa bấm, dùng lại được) hoặc 'first'.
 */
export function getFocusRecovery({ busy = false, focusUsable, parked = false, previousUsable = false }) {
  if (focusUsable && !(parked && !busy)) return 'keep'
  if (busy) return 'dialog'
  return previousUsable ? 'previous' : 'first'
}
