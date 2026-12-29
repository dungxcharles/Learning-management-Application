import { useEffect, useState } from 'react'

import AppRoutes from './routes.jsx'

import Loading from './components/Loading.jsx'

import { STRINGS } from './constants/strings.js'

import { ToastProvider } from './context/ToastContext.jsx'

import { authService } from './services/authService.js'

/**
 * LearnClass app shell — UI-01 (Spec §9.1–9.5).
 *
 * Route map in ./routes.jsx. Shared components in ./components/.
 * Toast notifications via ToastProvider (Spec §9.2).
 *
 * FE-API-01 / AU-03.01: khi app khởi động mà có jwt trong localStorage thì gọi
 * GET /users/me để kiểm lại phiên (F5 giữ phiên). 401 thì interceptor tự dọn về /login (AU-03.02).
 * Chỉ chặn render khi chưa có user trong cache, để route guard không đá về /login oan.
 */
export default function App() {
  const [sessionReady, setSessionReady] = useState(false)

  useEffect(() => {
    authService.initSession().finally(() => setSessionReady(true))
  }, [])

  return (
    <ToastProvider>
      {sessionReady ? (
        <AppRoutes />
      ) : (
        <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <Loading label={STRINGS.common.loading} size={28} />
        </div>
      )}
    </ToastProvider>
  )
}
