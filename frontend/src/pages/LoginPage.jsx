import { Link } from 'react-router-dom'

/**
 * Login page — Spec §9.1 group 1 (Public).
 * Placeholder for AU-02; full form in AU-01/AU-02.
 */
export default function LoginPage() {
  return (
    <div className="auth-page">
      <h1>LearnClass</h1>
      <p>Đăng nhập</p>
      <p>Chưa có tài khoản? <Link to="/register">Đăng ký</Link></p>
    </div>
  )
}
