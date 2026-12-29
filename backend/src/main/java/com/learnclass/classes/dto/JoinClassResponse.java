package com.learnclass.classes.dto;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.Clazz;

import java.time.Instant;

/**
 * CL-03 join response (200): thông tin lớp + joinedAt của membership.
 * Join lặp lại trả đúng joinedAt GỐC (idempotent — không tạo bản ghi trùng).
 * alreadyJoined (SUP-09): true khi membership đã có từ trước request này.
 * hidden (QA-10): trạng thái ẩn hiện tại của lớp đối với chính Student gọi API.
 */
public record JoinClassResponse(
        Long id,
        String name,
        String description,
        String joinCode,
        Long teacherId,
        Instant createdAt,
        Instant joinedAt,
        boolean alreadyJoined,
        boolean hidden
) {
    public static JoinClassResponse of(Clazz c, ClassMember m, boolean alreadyJoined, boolean hidden) {
        return new JoinClassResponse(
                c.getId(), c.getName(), c.getDescription(),
                c.getJoinCode(), c.getTeacherId(), c.getCreatedAt(), m.getJoinedAt(), alreadyJoined, hidden);
    }
}
