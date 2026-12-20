package com.learnclass.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Persisted notification event — maps to {@code notification_event} (STAB-06.02).
 */
@Entity
@Table(
        name = "notification_event",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_notification_event_source",
                columnNames = {"source_type", "source_id", "event_family", "source_version"}
        )
)
public class NotificationEvent {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 16)
    private NotificationSourceType sourceType;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_family", nullable = false, length = 16)
    private NotificationEventFamily eventFamily;

    @Column(name = "source_version", nullable = false)
    private Long sourceVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private NotificationType type;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 16)
    private NotificationTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "score_before", precision = 4, scale = 2)
    private BigDecimal scoreBefore;

    @Column(name = "score_after", precision = 4, scale = 2)
    private BigDecimal scoreAfter;

    protected NotificationEvent() {}

    public NotificationEvent(
            UUID id,
            NotificationSourceType sourceType,
            Long sourceId,
            NotificationEventFamily eventFamily,
            Long sourceVersion,
            NotificationType type,
            Long classId,
            Long actorId,
            NotificationTargetType targetType,
            Long targetId,
            String title,
            Instant occurredAt,
            BigDecimal scoreBefore,
            BigDecimal scoreAfter
    ) {
        this.id = id;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.eventFamily = eventFamily;
        this.sourceVersion = sourceVersion;
        this.type = type;
        this.classId = classId;
        this.actorId = actorId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.title = title;
        this.occurredAt = occurredAt;
        this.scoreBefore = scoreBefore;
        this.scoreAfter = scoreAfter;
    }

    public UUID getId() { return id; }
    public NotificationSourceType getSourceType() { return sourceType; }
    public Long getSourceId() { return sourceId; }
    public NotificationEventFamily getEventFamily() { return eventFamily; }
    public Long getSourceVersion() { return sourceVersion; }
    public NotificationType getType() { return type; }
    public Long getClassId() { return classId; }
    public Long getActorId() { return actorId; }
    public NotificationTargetType getTargetType() { return targetType; }
    public Long getTargetId() { return targetId; }
    public String getTitle() { return title; }
    public Instant getOccurredAt() { return occurredAt; }
    public BigDecimal getScoreBefore() { return scoreBefore; }
    public BigDecimal getScoreAfter() { return scoreAfter; }
}
