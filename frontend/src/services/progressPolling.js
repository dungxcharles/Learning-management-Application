/**
 * KT-012: xử lý lỗi khi tải tiến độ.
 * - 'keep': đã có số liệu và lỗi chỉ là tạm thời (mất mạng, 5xx) → giữ số liệu, cảnh báo có thể đã cũ.
 * - 'ignore': 401 → interceptor của api/axios.js đưa về trang đăng nhập.
 * - 'clear': không còn quyền, mục đã mất, hoặc chưa có số liệu nào → xóa và hiện lỗi.
 */
export function resolveProgressFailure({ status, hasData = false } = {}) {
  if (status === 401) return 'ignore'
  const temporary = !status || status >= 500
  return hasData && temporary ? 'keep' : 'clear'
}
