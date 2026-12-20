package com.learnclass.notification;

import java.time.Instant;

public record NotificationReadResponse(
        Long id,
        Instant readAt,
        boolean read
) {
}
