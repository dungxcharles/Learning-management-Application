package com.learnclass.classes.dto;

import com.learnclass.classes.ClassMember;
import com.learnclass.user.User;

import java.time.Instant;

/**
 * CL-02.02 — item trong GET /classes/{id}/members (CHỈ Teacher chủ lớp, U-14):
 * {id, username, displayName, joinedAt} của từng học sinh, sắp xếp theo joinedAt.
 */
public record MemberResponse(
        Long id,
        String username,
        String displayName,
        Instant joinedAt
) {
    public static MemberResponse of(User u, ClassMember m) {
        return new MemberResponse(u.getId(), u.getUsername(), u.getDisplayName(), m.getJoinedAt());
    }
}
