package com.learnclass.classes;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key (user_id, class_id) for `user_hidden_class` (PB-04 / G08).
 */
@Embeddable
public class UserHiddenClassId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    protected UserHiddenClassId() {
    }

    public UserHiddenClassId(Long userId, Long classId) {
        this.userId = userId;
        this.classId = classId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getClassId() {
        return classId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserHiddenClassId that)) return false;
        return Objects.equals(userId, that.userId) && Objects.equals(classId, that.classId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, classId);
    }
}
