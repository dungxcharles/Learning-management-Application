package com.learnclass.classes.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.learnclass.classes.Clazz;

import java.time.Instant;

/**
 * CL-02.02 — GET /classes/{id}, khác nhau theo vai trò:
 * - Teacher CHỦ lớp: đầy đủ id, name, description, joinCode, teacherId, teacherName, createdAt.
 * - Student THÀNH VIÊN: thông tin chung id, name, description, teacherName, createdAt —
 *   KHÔNG joinCode, KHÔNG teacherId, KHÔNG danh sách thành viên (U-14, AC-CL-02).
 * NON_NULL để field không áp dụng thì không xuất hiện trong JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClassDetailResponse(
        Long id,
        String name,
        String description,
        String joinCode,
        Long teacherId,
        String teacherName,
        Instant createdAt
) {
    public static ClassDetailResponse forOwner(Clazz c, String teacherName) {
        return new ClassDetailResponse(
                c.getId(), c.getName(), c.getDescription(), c.getJoinCode(),
                c.getTeacherId(), teacherName, c.getCreatedAt());
    }

    public static ClassDetailResponse forMember(Clazz c, String teacherName) {
        return new ClassDetailResponse(
                c.getId(), c.getName(), c.getDescription(), null,
                null, teacherName, c.getCreatedAt());
    }
}
