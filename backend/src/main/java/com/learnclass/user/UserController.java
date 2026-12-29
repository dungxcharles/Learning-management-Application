package com.learnclass.user;

import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.config.JwtService;
import com.learnclass.user.dto.ChangePasswordRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.UpdateProfileRequest;
import com.learnclass.user.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Profile endpoints — /api/v1/users/** (authenticated, JwtAuthFilter + AU-04).
 *
 * AU-05.01: GET  /users/me → hồ sơ của CHÍNH người gọi (principal từ SecurityContext,
 *           không nhận id từ URL).
 * AU-05.02/03: PUT /users/me → chỉ cập nhật displayName (validate §5.1, trim);
 *           username/role trong payload bị bỏ qua, không bao giờ đổi (AC-AU-05).
 * AU-06: PUT /users/me/password → đổi mật khẩu + bump tokenVersion + cấp JWT mới (U-20).
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserController(UserRepository userRepository,
                          BCryptPasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(UserResponse.from(CurrentUser.get()));
    }

    @PutMapping("/me")
    @Transactional
    public ResponseEntity<UserResponse> updateMe(@RequestBody UpdateProfileRequest request) {
        String displayName = request.displayName();
        if (displayName == null || displayName.isBlank()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("displayName", "Tên hiển thị không được để trống"));
        }
        String trimmed = displayName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("displayName", "Tên hiển thị phải từ 2 đến 100 ký tự"));
        }
        User principal = CurrentUser.get();
        User user = userRepository.lockById(principal.getId()).orElseThrow(CurrentUser::invalidSession);
        // QA-01 / SUP-02: phiên bị thu hồi (logout / đổi mật khẩu) trong lúc chờ khóa → từ chối 401
        if (!user.getTokenVersion().equals(principal.getTokenVersion())) {
            throw CurrentUser.invalidSession();
        }
        user.setDisplayName(trimmed);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    /**
     * AU-06.01–06.03 — PUT /users/me/password (U-20, AC-AU-06).
     *
     * Validate theo thứ tự, sai ở đâu dừng ở đó — KHÔNG đụng DB (TC-AU-06-02):
     *  1. currentPassword sai → 400 fieldErrors.currentPassword
     *  2. newPassword sai §5.1 (bắt buộc, 6–72 ký tự và tối đa 72 byte UTF-8, không space đầu/cuối) → 400 fieldErrors.newPassword
     *  3. confirmPassword không khớp → 400 fieldErrors.confirmPassword
     *
     * Hợp lệ: hash mới + bumpTokenVersion trên dòng `users` đã khóa, trong CÙNG @Transactional (AU-06.02),
     * rồi cấp JWT mới với tokenVersion mới (AU-06.03) → 200 LoginResponse như login.
     */
    @PutMapping("/me/password")
    @Transactional
    public ResponseEntity<LoginResponse> changePassword(@RequestBody ChangePasswordRequest request) {
        User principal = CurrentUser.get();
        User user = userRepository.lockById(principal.getId()).orElseThrow(CurrentUser::invalidSession);

        // Phiên bị thu hồi (logout / đổi mật khẩu khác) trong lúc chờ khóa → không cấp JWT mới cho phiên đó
        if (!user.getTokenVersion().equals(principal.getTokenVersion())) {
            throw CurrentUser.invalidSession();
        }

        // 1. Mật khẩu hiện tại phải đúng
        if (request.currentPassword() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("currentPassword", "Mật khẩu hiện tại không đúng"));
        }

        // 2. Mật khẩu mới theo §5.1
        String newPassword = request.newPassword();
        if (newPassword == null || newPassword.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("newPassword", "Mật khẩu mới không được để trống"));
        }
        String violation = PasswordPolicy.violation(newPassword);
        if (violation != null) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("newPassword", violation));
        }

        // 3. Xác nhận khớp
        if (!newPassword.equals(request.confirmPassword())) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("confirmPassword", "Mật khẩu xác nhận không khớp"));
        }

        // AU-06.02: hash mới + bump tokenVersion cùng giao dịch
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.bumpTokenVersion();

        // AU-06.03: cấp JWT mới (claims tự mang tokenVersion mới)
        String token = jwtService.issueToken(user);
        return ResponseEntity.ok(new LoginResponse(token, UserResponse.from(user)));
    }
}
