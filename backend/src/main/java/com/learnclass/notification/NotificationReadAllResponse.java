package com.learnclass.notification;

import java.time.Instant;

/**
 * PB-05.03 (AC-PB-NOTI-02) response for {@code PATCH /api/v1/notifications/read-all}.
 */
public record NotificationReadAllResponse(
        int updatedCount,
        long unreadCount,
        Instant serverTime
) {}
