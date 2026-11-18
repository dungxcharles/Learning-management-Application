import { mockDb } from '../mock/db.js'
import { authService } from './authService.js'

function delay(ms = 250) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

// In-memory read tracking per user
const readStatusByUser = {}

function getReadSet(username) {
  if (!username) return new Set()
  if (!readStatusByUser[username]) {
    readStatusByUser[username] = new Set()
  }
  return readStatusByUser[username]
}

/**
 * notificationService — FE-PL-10, FE-D-10
 * Derives notifications from existing mock entities for Teacher and Student.
 * Maintains in-memory read state with stable IDs.
 */
export const notificationService = {
  /**
   * Returns up to 30 newest notifications for current user with isRead status.
   */
  async getNotifications() {
    await delay()
    const currentUser = authService.getCurrentUser()
    if (!currentUser) return []

    const db = mockDb.get()
    const readSet = getReadSet(currentUser.username)
    const notifications = []

    if (currentUser.role === 'STUDENT') {
      const userClasses = (db.classes || []).filter((c) =>
        (c.members || []).some((m) => m.username === currentUser.username)
      )

      userClasses.forEach((cls) => {
        const member = (cls.members || []).find((m) => m.username === currentUser.username)
        const joinedAt = member ? new Date(member.joinedAt) : new Date(0)

        // 1. Documents in enrolled class
        ;(db.documents || []).forEach((d) => {
          if (d.classId === cls.id && new Date(d.uploadedAt) >= joinedAt) {
            notifications.push({
              id: `doc:${d.id}`,
              message: `New document in ${cls.name}: ${d.originalFilename || d.title}`,
              timestamp: d.uploadedAt,
              targetPath: `/classes/${cls.id}/documents`,
            })
          }
        })

        // 2. Published Quizzes in enrolled class
        ;(db.quizzes || []).forEach((q) => {
          const publishedTime = q.publishedAt || q.deadline
          if (q.classId === cls.id && q.status === 'PUBLISHED' && new Date(publishedTime) >= joinedAt) {
            notifications.push({
              id: `quiz:${q.id}`,
              message: `New quiz in ${cls.name}: ${q.title}`,
              timestamp: publishedTime,
              targetPath: `/classes/${cls.id}/quizzes`,
            })
          }
        })

        // 3. Published Assignments in enrolled class
        ;(db.assignments || []).forEach((a) => {
          const publishedTime = a.publishedAt || a.deadline
          if (a.classId === cls.id && a.status === 'PUBLISHED' && new Date(publishedTime) >= joinedAt) {
            notifications.push({
              id: `assignment:${a.id}`,
              message: `New assignment in ${cls.name}: ${a.title}`,
              timestamp: publishedTime,
              targetPath: `/classes/${cls.id}/assignments`,
            })
          }
        })

        // 4. Student's own graded assignments
        ;(db.assignmentSubmissions || []).forEach((sub) => {
          if (sub.username === currentUser.username && sub.grade !== null && sub.grade !== undefined) {
            const asg = (db.assignments || []).find((a) => a.id === sub.assignmentId)
            if (asg && asg.classId === cls.id) {
              const time = sub.gradedAt || sub.submittedAt
              if (time && new Date(time) >= joinedAt) {
                notifications.push({
                  id: `graded:${sub.id}`,
                  message: `Your assignment was graded in ${cls.name}: ${asg.title}`,
                  timestamp: time,
                  targetPath: `/classes/${cls.id}/assignments`,
                })
              }
            }
          }
        })
      })
    } else if (currentUser.role === 'TEACHER') {
      const teacherClasses = (db.classes || []).filter(
        (c) => c.teacherId === currentUser.username
      )

      teacherClasses.forEach((cls) => {
        // 1. Student submissions in teacher's classes
        ;(db.assignments || [])
          .filter((a) => a.classId === cls.id)
          .forEach((asg) => {
            ;(db.assignmentSubmissions || [])
              .filter((s) => s.assignmentId === asg.id && s.submittedAt)
              .forEach((sub) => {
                const student =
                  (db.users || []).find((u) => u.username === sub.username) ||
                  (cls.members || []).find((m) => m.username === sub.username)
                const studentName = student?.displayName || sub.username
                notifications.push({
                  id: `sub:${sub.id}`,
                  message: `${studentName} submitted ${asg.title} in ${cls.name}`,
                  timestamp: sub.submittedAt,
                  targetPath: `/classes/${cls.id}/assignments`,
                })
              })
          })

        // 2. Student joined class
        ;(cls.members || []).forEach((member) => {
          const studentName = member.displayName || member.username
          notifications.push({
            id: `joined:${cls.id}:${member.username}`,
            message: `${studentName} joined ${cls.name}`,
            timestamp: member.joinedAt,
            targetPath: `/classes/${cls.id}/members`,
          })
        })
      })
    }

    // Sort descending by timestamp: newest first
    notifications.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
    const top30 = notifications.slice(0, 30)

    return top30.map((n) => ({
      ...n,
      isRead: readSet.has(n.id),
    }))
  },

  /**
   * Marks a specific notification as read.
   */
  async markAsRead(id) {
    const currentUser = authService.getCurrentUser()
    if (!currentUser) return
    const readSet = getReadSet(currentUser.username)
    readSet.add(id)
  },

  /**
   * Marks all current notifications as read.
   */
  async markAllAsRead() {
    const currentUser = authService.getCurrentUser()
    if (!currentUser) return
    const notifs = await this.getNotifications()
    const readSet = getReadSet(currentUser.username)
    notifs.forEach((n) => readSet.add(n.id))
  },

  /**
   * Returns count of unread notifications.
   */
  async getUnreadCount() {
    const notifs = await this.getNotifications()
    return notifs.filter((n) => !n.isRead).length
  },
}
