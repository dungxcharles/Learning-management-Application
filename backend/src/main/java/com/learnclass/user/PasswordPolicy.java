package com.learnclass.user;

import java.nio.charset.StandardCharsets;

/** Quy tắc mật khẩu mới (Spec §5.1), dùng chung cho đăng ký và đổi mật khẩu. */
final class PasswordPolicy {

    private static final int MIN_CHARS = 6;
    private static final int MAX_CHARS = 72;
    /** BCrypt chỉ dùng 72 byte đầu và bỏ âm thầm phần dư (SUP-21). */
    private static final int MAX_UTF8_BYTES = 72;

    private PasswordPolicy() {
    }

    /** Lỗi của mật khẩu khác rỗng, hoặc null khi hợp lệ. */
    static String violation(String password) {
        if (password.length() < MIN_CHARS || password.length() > MAX_CHARS) {
            return "Mật khẩu phải từ 6 đến 72 ký tự";
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES) {
            return "Mật khẩu có ký tự đặc biệt hoặc có dấu không được vượt quá 72 byte UTF-8";
        }
        if (!password.equals(password.trim())) {
            return "Mật khẩu không được có khoảng trắng ở đầu hoặc cuối";
        }
        return null;
    }
}
