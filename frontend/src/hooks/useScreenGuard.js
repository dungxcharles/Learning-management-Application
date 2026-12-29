import { useEffect, useRef } from 'react'

/**
 * KT-003: cho biết người dùng còn ở màn hình đã bấm gửi hay không.
 * const isHere = watchScreen() trước khi chờ API; isHere() là false sau khi rời trang hoặc `key` đổi.
 */
export function useScreenGuard(key) {
  const visit = useRef(0)
  useEffect(() => () => { visit.current += 1 }, [key])
  return () => {
    const started = visit.current
    return () => visit.current === started
  }
}
