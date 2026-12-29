package com.learnclass.common;

import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * AU-04.04 — helper dùng chung lấy user hiện tại từ SecurityContext.
 *
 * JwtAuthFilter set principal = User entity sau khi verify chữ ký JWT + tokenVersion,
 * nên mọi controller/service của CL/DOC/QZ/AS chỉ cần gọi CurrentUser.get().
 *
 * Điểm gắn kiểm quyền theo tài nguyên ("chủ lớp / thành viên lớp / chủ bài nộp",
 * ma trận §4.2, §11.10–11.11) sẽ nằm ở service của từng case khi route đó được thêm —
 * AU-04 chỉ dựng cơ chế xác thực + ROLE_ authority dùng chung.
 */
public final class CurrentUser {

    private CurrentUser() {}

    public static User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw invalidSession();
        }
        return user;
    }

    public static BusinessException invalidSession() {
        return new BusinessException(401, "UNAUTHORIZED", "Phiên không hợp lệ hoặc đã hết hạn");
    }

    public static Long id() {
        return get().getId();
    }

    public static Role role() {
        return get().getRole();
    }
}
