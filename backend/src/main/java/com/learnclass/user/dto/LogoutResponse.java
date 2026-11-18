package com.learnclass.user.dto;

/**
 * AU-03 logout response (200): { "message": "Đã đăng xuất" }.
 * Hợp đồng docs/api.md chỉ yêu cầu bump token_version — client xóa JWT ở trình duyệt.
 */
public record LogoutResponse(String message) {
}
