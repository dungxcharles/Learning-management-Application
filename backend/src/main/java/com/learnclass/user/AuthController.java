package com.learnclass.user;

import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.LogoutResponse;
import com.learnclass.user.dto.RegisterRequest;
import com.learnclass.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Auth endpoints — /api/v1/auth/** (public, no JWT required per docs/api.md).
 *
 * POST /auth/register — AU-01. Returns 201 + UserResponse (no password/hash).
 * POST /auth/login    — AU-02. Returns 200 + { accessToken, user } (AC-AU-02).
 * POST /auth/logout   — AU-03. Route CÓ JWT (không nằm trong permitAll); bump tokenVersion.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout() {
        authService.logout();
        return ResponseEntity.ok(new LogoutResponse("Đã đăng xuất"));
    }
}
