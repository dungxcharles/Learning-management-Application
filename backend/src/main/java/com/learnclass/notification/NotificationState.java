package com.learnclass.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Singleton feature activation state — maps to {@code notification_state} (STAB-06.02).
 * Row id=1 is created by schema/migration with {@code activated_at = NULL}; DB trigger
 * prevents deletion and enforces write-once semantics once activated.
 */
@Entity
@Table(name = "notification_state")
public class NotificationState {

    public static final short SINGLETON_ID = 1;

    @Id
    @Column(name = "id", nullable = false)
    private Short id;

    @Column(name = "activated_at")
    private Instant activatedAt;

    protected NotificationState() {}

    public Short getId() {
        return id;
    }

    public Instant getActivatedAt() {
        return activatedAt;
    }
}
