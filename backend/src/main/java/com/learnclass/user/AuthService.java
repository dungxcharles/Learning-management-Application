package com.learnclass.user;

import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.config.JwtService;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.RegisterRequest;
import com.learnclass.user.dto.UserResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Auth service — AU-01 register.
 *
 * Validation per Spec §5.1:
 *  - username: required, 4–30 chars, regex ^[a-zA-Z0-9_]+$, lowercased before save/check
 *  - password: required, 6–72 chars and at most 72 UTF-8 bytes, no leading/trailing spaces
 *  - displayName: required, 2–100 chars, trimmed
 *  - role: TEACHER | STUDENT
 *  - confirmPassword must match password
 *
 * Errors → 400 with fieldErrors map (Spec §10.2).
 * Duplicate username (incl. case-insensitive & concurrent) → 400 via unique constraint.
 * Password hashed with BCrypt (NFR-01); response never contains hash.
 */
@Service
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        Map<String, String> errors = validate(req);
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        String username = req.username().trim().toLowerCase(Locale.ROOT);

        // Pre-check (fast path); race condition handled by unique constraint → DataIntegrityViolationException
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Tên đăng nhập đã tồn tại",
                    Map.of("username", "Tên đăng nhập đã tồn tại"));
        }

        Role role = Role.valueOf(req.role());
        String hash = passwordEncoder.encode(req.password());

        User user = new User(username, hash, req.displayName().trim(), role);
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Concurrent registration with same username → unique constraint catches it
            throw new BusinessException(400, "VALIDATION_ERROR", "Tên đăng nhập đã tồn tại",
                    Map.of("username", "Tên đăng nhập đã tồn tại"));
        }
        return UserResponse.from(user);
    }

    /**
     * AU-02 login (AC-AU-02).
     *
     * AU-02.01: username normalized exactly like register (trim + lowercase).
     * AU-02.02: BCrypt matches; wrong credentials AND unknown user return the SAME
     *           401 AUTH_INVALID message — never reveal whether the account exists.
     * AU-02.03: JWT HS256 with claims userId/username/role/tokenVersion read from the
     *           current DB row; response never contains password/hash.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (req.username() == null || req.username().isBlank()) {
            errors.put("username", "Tên đăng nhập không được để trống");
        }
        if (req.password() == null || req.password().isEmpty()) {
            errors.put("password", "Mật khẩu không được để trống");
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        String username = req.username().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException(401, "AUTH_INVALID", "Tên đăng nhập hoặc mật khẩu không đúng");
        }

        String token = jwtService.issueToken(user);
        return new LoginResponse(token, UserResponse.from(user));
    }

    /**
     * AU-03.03 — logout: bump tokenVersion của user hiện tại. Mọi JWT đã phát hành
     * trước đó tự vô hiệu vì JwtAuthFilter so claim tokenVersion lệch → 401 (U-12).
     */
    @Transactional
    public void logout() {
        User principal = CurrentUser.get();
        User user = userRepository.lockById(principal.getId())
                .orElseThrow(CurrentUser::invalidSession);
        // QA-01 / SUP-02: phiên đã bị thu hồi trước đó (vd. đổi mật khẩu) không được bump thêm lần nữa
        if (!user.getTokenVersion().equals(principal.getTokenVersion())) {
            throw CurrentUser.invalidSession();
        }
        user.bumpTokenVersion();
    }

    private Map<String, String> validate(RegisterRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();

        // username
        if (req.username() == null || req.username().isBlank()) {
            errors.put("username", "Tên đăng nhập không được để trống");
        } else {
            String u = req.username().trim();
            if (u.length() < 4 || u.length() > 30) {
                errors.put("username", "Tên đăng nhập phải từ 4 đến 30 ký tự");
            } else if (!USERNAME_PATTERN.matcher(u).matches()) {
                errors.put("username", "Tên đăng nhập chỉ chứa chữ cái, số và dấu gạch dưới");
            }
        }

        // password
        if (req.password() == null || req.password().isEmpty()) {
            errors.put("password", "Mật khẩu không được để trống");
        } else {
            String violation = PasswordPolicy.violation(req.password());
            if (violation != null) {
                errors.put("password", violation);
            }
        }

        // confirmPassword
        if (req.confirmPassword() == null || !req.confirmPassword().equals(req.password())) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp");
        }

        // displayName
        if (req.displayName() == null || req.displayName().isBlank()) {
            errors.put("displayName", "Tên hiển thị không được để trống");
        } else {
            String d = req.displayName().trim();
            if (d.length() < 2 || d.length() > 100) {
                errors.put("displayName", "Tên hiển thị phải từ 2 đến 100 ký tự");
            }
        }

        // role
        if (req.role() == null) {
            errors.put("role", "Vai trò không được để trống");
        } else {
            try {
                Role.valueOf(req.role());
            } catch (IllegalArgumentException e) {
                errors.put("role", "Vai trò phải là TEACHER hoặc STUDENT");
            }
        }

        return errors;
    }
}
