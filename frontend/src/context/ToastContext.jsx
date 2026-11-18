import { createContext, useContext, useState, useCallback } from 'react'
import Toast from '../components/Toast.jsx'

const ToastContext = createContext(null)

/**
 * Toast provider — wraps the app so any component can call `useToast()`.
 * Usage: const { showToast } = useToast(); showToast({ type: 'success', message: 'Saved' })
 */
export function ToastProvider({ children }) {
  const [toast, setToast] = useState(null)

  const showToast = useCallback((type, message, duration) => {
    setToast({ type, message, duration })
  }, [])

  const close = useCallback(() => setToast(null), [])

  return (
    <ToastContext.Provider value={{ showToast }}>
      {children}
      <Toast toast={toast} onClose={close} />
    </ToastContext.Provider>
  )
}

export function useToast() {
  const ctx = useContext(ToastContext)
  if (!ctx) throw new Error('useToast must be used inside <ToastProvider>')
  return ctx
}
