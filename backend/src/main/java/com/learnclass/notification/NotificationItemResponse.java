package com.learnclass.notification;

import java.math.BigDecimal;
import java.time.Instant;

public record NotificationItemResponse(
        Long id,
        NotificationType type,
        Instant occurredAt,
        Instant readAt,
        boolean read,
        NotificationTargetState targetState,
        String title,
        String className,
        NotificationTargetResponse target,
        BigDecimal scoreBefore,
        BigDecimal scoreAfter
) {
}
