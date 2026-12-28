package com.learnclass.classes.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.learnclass.classes.Clazz;
import com.learnclass.classes.ClassMember;

import java.time.Instant;

/**
 * CL-02.01 — item trong GET /classes, khác nhau theo vai trò:
 * - Teacher (chủ lớp): đủ joinCode, không có joinedAt.
 * - Student (thành viên): có joinedAt của mình, KHÔNG có joinCode (U-14).
 * NON_NULL để field không áp dụng thì không xuất hiện trong JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClassListItemResponse(
        Long id,
        String name,
        String description,
        String joinCode,
        Instant createdAt,
        Instant joinedAt,
        boolean hidden
) {
    public static ClassListItemResponse forOwner(Clazz c) {
        return forOwner(c, false);
    }

    public static ClassListItemResponse forOwner(Clazz c, boolean hidden) {
        return new ClassListItemResponse(
                c.getId(), c.getName(), c.getDescription(), c.getJoinCode(), c.getCreatedAt(), null, hidden);
    }

    public static ClassListItemResponse forMember(Clazz c, ClassMember m) {
        return forMember(c, m, false);
    }

    public static ClassListItemResponse forMember(Clazz c, ClassMember m, boolean hidden) {
        return new ClassListItemResponse(
                c.getId(), c.getName(), c.getDescription(), null, c.getCreatedAt(), m.getJoinedAt(), hidden);
    }
}
