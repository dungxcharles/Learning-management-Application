import api from '../api/axios.js'

import { authService } from './authService.js'

// FE-API-01 — classService nối API thật (CL-01/02/03/04/05 backend).
// Backend trả joinCode / teacherId (Long) / joinedAt; các trang vẫn đọc shape cũ
// (code, isTeacher) nên ở đây adapt đúng một chỗ:
//   list item  → { ...item, code: item.joinCode ?? null }
//   detail     → { ...item, code: item.joinCode ?? null, isTeacher }
// Student không nhận được joinCode từ API (U-14) nên code = null ở phía student.

function adaptClass(c, currentUser) {
  const isTeacher = currentUser?.role === 'TEACHER' && c.teacherId === currentUser.id
  return { ...c, code: c.joinCode ?? null, isTeacher }
}

export const classService = {
  // CL-02.01 — GET /classes (Teacher: lớp sở hữu kèm joinCode / Student: lớp đã join, không joinCode)
  async getClasses() {
    const res = await api.get('/classes')
    const currentUser = authService.getCurrentUser()
    return res.data.map((c) => adaptClass(c, currentUser))
  },

  // CL-02.02 — GET /classes/{id} (owner đủ joinCode; student member không có joinCode)
  async getClassById(classId) {
    const res = await api.get(`/classes/${classId}`)
    return adaptClass(res.data, authService.getCurrentUser())
  },

  // CL-01.04 — POST /classes {name, description} → 201 kèm joinCode
  async createClass({ name, description }) {
    const res = await api.post('/classes', {
      name: (name || '').trim(),
      description: (description || '').trim(),
    })
    return adaptClass(res.data, authService.getCurrentUser())
  },

  // CL-02.03 — PUT /classes/{id} {name, description} → 200 ClassResponse mới
  async updateClass(classId, { name, description }) {
    const res = await api.put(`/classes/${classId}`, {
      name: (name || '').trim(),
      description: (description || '').trim(),
    })
    return adaptClass(res.data, authService.getCurrentUser())
  },

  // CL-03.04 — POST /classes/join {joinCode}; mã tự trim + uppercase trước khi gửi
  async joinClass(rawCode) {
    const joinCode = (rawCode || '').trim().toUpperCase()
    const res = await api.post('/classes/join', { joinCode })
    return adaptClass(res.data, authService.getCurrentUser())
  },

  // CL-05.03 — DELETE /classes/{id}; 409 CLASS_NOT_EMPTY nếu còn dữ liệu (message backend liệt kê lý do)
  async deleteClass(classId) {
    await api.delete(`/classes/${classId}`)
    return { success: true }
  },

  // CL-02.02 — GET /classes/{id}/members (chỉ Teacher chủ lớp) → [{id, username, displayName, joinedAt}]
  async getMembers(classId) {
    const res = await api.get(`/classes/${classId}/members`)
    return res.data
  },

  // CL-04.04 — DELETE /classes/{id}/members/{studentId}; 409 MEMBER_HAS_ACTIVITY nếu đã có hoạt động
  async removeMember(classId, studentId) {
    await api.delete(`/classes/${classId}/members/${studentId}`)
    return { success: true }
  },

  // CL-04.04 — POST /classes/{id}/leave (Student tự rời); cùng rule 409
  async leaveClass(classId) {
    await api.post(`/classes/${classId}/leave`)
    return { success: true }
  },
}
