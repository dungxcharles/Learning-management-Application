import { Routes, Route, NavLink, useParams } from 'react-router-dom'

/**
 * Class detail page — Spec §9.1 class-scoped, 4 horizontal tabs:
 *   Documents | Quiz | Assignment | Members/Progress
 * Placeholder for DOC/QZ/AS/CL/LP modules.
 */
export default function ClassDetailPage() {
  const { id } = useParams()
  return (
    <div className="class-detail">
      <h2>Lớp #{id}</h2>
      <nav className="class-tabs">
        <NavLink to={`/classes/${id}/documents`}>Tài liệu</NavLink>
        <NavLink to={`/classes/${id}/quiz`}>Quiz</NavLink>
        <NavLink to={`/classes/${id}/assignment`}>Assignment</NavLink>
        <NavLink to={`/classes/${id}/members`}>Thành viên / Tiến độ</NavLink>
      </nav>
      <div className="class-content">
        <Routes>
          <Route path="documents" element={<div>Tài liệu (DOC)</div>} />
          <Route path="quiz" element={<div>Quiz (QZ)</div>} />
          <Route path="assignment" element={<div>Assignment (AS)</div>} />
          <Route path="members" element={<div>Thành viên / Tiến độ (CL/LP)</div>} />
        </Routes>
      </div>
    </div>
  )
}
