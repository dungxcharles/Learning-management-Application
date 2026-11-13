import { Link } from 'react-router-dom'

/**
 * Register page — Spec §9.1 group 1 (Public).
 * Placeholder for AU-01.
 */
export default function RegisterPage() {
  return (
    <div className="auth-page">
      <h1>LearnClass</h1>
      <p>Đăng ký tài khoản</p>
      <p>Đã có tài khoản? <Link to="/login">Đăng nhập</Link></p>
    </div>
  )
}
