package com.learnclass.user.dto;

import com.learnclass.user.Role;
import com.learnclass.user.User;

import java.time.Instant;

/**
 * Safe user representation — NEVER includes password or passwordHash (NFR-01, AC-AU-01).
 */
public record UserResponse(
        Long id,
        String username,
        String displayName,
        Role role,
        Integer tokenVersion,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole(),
                user.getTokenVersion(),
                user.getCreatedAt()
        );
    }
}
