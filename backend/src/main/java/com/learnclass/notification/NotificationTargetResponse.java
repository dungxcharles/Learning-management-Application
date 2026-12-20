package com.learnclass.notification;

public record NotificationTargetResponse(
        NotificationTargetType kind,
        Long classId,
        Long resourceId
) {
}
