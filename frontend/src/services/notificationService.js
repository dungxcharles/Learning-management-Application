import api from '../api/axios.js'
import {
  buildNotificationTargetPath,
  normalizeNotificationListResponse,
  normalizeNotificationReadAllResponse,
} from './notificationData.js'

function requirePositiveId(id) {
  const normalized = String(id ?? '').trim()
  if (!/^[1-9]\d*$/.test(normalized)) {
    throw new Error('Invalid notification id')
  }
  return normalized
}

/**
 * Real Notifications API service (STAB-06.02 / STAB-10 / STAB-11).
 * Recipient identity is always derived by the backend from the active JWT session.
 */
export const notificationService = {
  /**
   * GET /api/v1/notifications?limit=20&cursor=...
   */
  async listNotifications({ limit = 20, cursor, signal } = {}) {
    const params = { limit }
    if (cursor) {
      params.cursor = cursor
    }
    const { data } = await api.get('/notifications', { params, signal })
    return normalizeNotificationListResponse(data)
  },

  /**
   * PATCH /api/v1/notifications/{id}/read
   * Sends no recipientId or readAt in body; backend sets server clock_timestamp() idempotently.
   */
  async markAsRead(id, { signal } = {}) {
    const validId = requirePositiveId(id)
    const { data } = await api.patch(`/notifications/${validId}/read`, undefined, { signal })
    const readAt = typeof data?.readAt === 'string' && data.readAt ? data.readAt : null
    return {
      id: Number(data?.id ?? validId),
      readAt,
      read: Boolean(data?.read === true || readAt !== null),
    }
  },

  /**
   * PATCH /api/v1/notifications/read-all
   * Sends no body; backend marks all unread notifications for the active JWT user.
   */
  async markAllAsRead({ signal } = {}) {
    const { data } = await api.patch('/notifications/read-all', undefined, { signal })
    return normalizeNotificationReadAllResponse(data)
  },

  /**
   * GET /api/v1/notifications/{id}/target
   */
  async resolveTarget(id, { signal } = {}) {
    const validId = requirePositiveId(id)
    const { data } = await api.get(`/notifications/${validId}/target`, { signal })
    const targetPath = buildNotificationTargetPath(data)
    if (!targetPath) {
      throw new Error('Invalid notification target payload')
    }
    return {
      kind: data.kind,
      classId: Number(data.classId),
      resourceId: Number(data.resourceId),
      targetPath,
    }
  },
}
