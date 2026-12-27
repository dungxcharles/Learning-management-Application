package com.learnclass.notification;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * STAB-10 Notification REST API (base path {@code /api/v1}).
 *
 * <ul>
 *   <li>{@code GET /api/v1/notifications?limit=20&cursor=...}</li>
 *   <li>{@code PATCH /api/v1/notifications/{id}/read}</li>
 *   <li>{@code GET /api/v1/notifications/{id}/target}</li>
 * </ul>
 *
 * <p>Client-supplied {@code recipientId} or {@code readAt} parameters/bodies are never bound or accepted.</p>
 */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationListResponse list(
            @RequestParam(name = "limit", required = false) Integer limit,
            @RequestParam(name = "cursor", required = false) String cursor
    ) {
        return notificationService.list(limit, cursor);
    }

    @PatchMapping("/read-all")
    public NotificationReadAllResponse markAllRead() {
        return notificationService.markAllRead();
    }

    @PatchMapping("/{id}/read")
    public NotificationReadResponse markRead(@PathVariable("id") Long id) {
        return notificationService.markRead(id);
    }

    @GetMapping("/{id}/target")
    public NotificationTargetResponse resolveTarget(@PathVariable("id") Long id) {
        return notificationService.resolveTarget(id);
    }
}
