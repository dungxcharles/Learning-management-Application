package com.learnclass.notification;

import java.time.Instant;
import java.util.List;

public record NotificationListResponse(
        List<NotificationItemResponse> items,
        long unreadCount,
        String nextCursor,
        Instant serverTime
) {
}
