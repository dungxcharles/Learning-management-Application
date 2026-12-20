package com.learnclass.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Per-recipient notification row — maps to {@code notification} (STAB-06.02).
 */
@Entity
@Table(
        name = "notification",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_notification_event_recipient",
                columnNames = {"event_id", "recipient_id"}
        )
)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private NotificationEvent event;

    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Notification() {}

    public Notification(NotificationEvent event, Long recipientId, Instant createdAt) {
        this.event = event;
        this.recipientId = recipientId;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public NotificationEvent getEvent() { return event; }
    public Long getRecipientId() { return recipientId; }
    public Instant getReadAt() { return readAt; }
    public Instant getCreatedAt() { return createdAt; }
}
