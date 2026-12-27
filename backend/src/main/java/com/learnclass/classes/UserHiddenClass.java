package com.learnclass.classes;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Per-user class visibility preference — maps to 15th table `user_hidden_class` (V002 / PB-04).
 */
@Entity
@Table(name = "user_hidden_class")
public class UserHiddenClass {

    @EmbeddedId
    private UserHiddenClassId id;

    @Column(name = "hidden_at", nullable = false, updatable = false)
    private Instant hiddenAt;

    protected UserHiddenClass() {
    }

    public UserHiddenClass(Long userId, Long classId, Instant hiddenAt) {
        this.id = new UserHiddenClassId(userId, classId);
        this.hiddenAt = hiddenAt;
    }

    public UserHiddenClassId getId() {
        return id;
    }

    public Long getUserId() {
        return id == null ? null : id.getUserId();
    }

    public Long getClassId() {
        return id == null ? null : id.getClassId();
    }

    public Instant getHiddenAt() {
        return hiddenAt;
    }
}
