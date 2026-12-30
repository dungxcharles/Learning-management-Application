/** KT-010: true chỉ khi trình duyệt xác nhận đã ghi vào clipboard; không bao giờ ném lỗi. */
export async function copyText(text, clipboard = globalThis.navigator?.clipboard) {
  try {
    if (!text || typeof clipboard?.writeText !== 'function') return false
    await clipboard.writeText(text)
    return true
  } catch {
    return false
  }
}
