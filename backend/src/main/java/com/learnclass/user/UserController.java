package com.learnclass.user;

import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.user.dto.UpdateProfileRequest;
import com.learnclass.user.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Profile endpoints — /api/v1/users/** (authenticated, JwtAuthFilter + AU-04).
 *
 * AU-05.01: GET  /users/me → hồ sơ của CHÍNH người gọi (principal từ SecurityContext,
 *           không nhận id từ URL).
 * AU-05.02/03: PUT /users/me → chỉ cập nhật displayName (validate §5.1, trim);
 *           username/role trong payload bị bỏ qua, không bao giờ đổi (AC-AU-05).
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(UserResponse.from(CurrentUser.get()));
    }

    @PutMapping("/me")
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
        User user = CurrentUser.get();
        user.setDisplayName(trimmed);
        user = userRepository.save(user);
        return ResponseEntity.ok(UserResponse.from(user));
    }
}
