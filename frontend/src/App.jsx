import AppRoutes from './routes.jsx'
import { ToastProvider } from './context/ToastContext.jsx'

/**
 * LearnClass app shell — UI-01 (Spec §9.1–9.5).
 *
 * Route map in ./routes.jsx. Shared components in ./components/.
 * Toast notifications via ToastProvider (Spec §9.2).
 */
export default function App() {
  return (
    <ToastProvider>
      <AppRoutes />
    </ToastProvider>
  )
}
