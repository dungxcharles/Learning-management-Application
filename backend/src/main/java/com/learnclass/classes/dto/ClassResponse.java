package com.learnclass.classes.dto;

import com.learnclass.classes.Clazz;

import java.time.Instant;

/**
 * Class response — metadata của lớp kèm joinCode (CL-01.01).
 */
public record ClassResponse(
        Long id,
        String name,
        String description,
        String joinCode,
        Long teacherId,
        Instant createdAt,
        boolean hidden
) {
    public static ClassResponse from(Clazz c) {
        return from(c, false);
    }

    public static ClassResponse from(Clazz c, boolean hidden) {
        return new ClassResponse(
                c.getId(), c.getName(), c.getDescription(),
                c.getJoinCode(), c.getTeacherId(), c.getCreatedAt(), hidden);
    }
}
