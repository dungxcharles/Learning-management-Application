package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.config.JwtService;
import com.learnclass.user.dto.ChangePasswordRequest;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.RegisterRequest;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AU-06 backend tests — AC-AU-06, TC-AU-06-01/02, U-20. Server thật RANDOM_PORT.
 * Đổi mật khẩu: hash mới + tokenVersion tăng cùng lúc; JWT cũ 401, JWT mới dùng được;
 * request sai (sai mật khẩu hiện tại / confirm không khớp / newPassword sai §5.1) không đổi gì trong DB.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChangePasswordIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JwtService jwtService;

    @Autowired
    JdbcTemplate jdbc;

    String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    private String seedAndLogin() {
        authService.register(new RegisterRequest("pwuser", "oldpass123", "oldpass123", "Pw User", "STUDENT"));
        return authService.login(new LoginRequest("pwuser", "oldpass123")).accessToken();
    }

    private HttpHeaders bearerJson(String token) {
        HttpHeaders h = new HttpHeaders();
        if (token != null) h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    private ResponseEntity<Map> changePassword(String token, String current, String newPw, String confirm) {
        return rest.exchange(base() + "/users/me/password", HttpMethod.PUT,
                new HttpEntity<>(new ChangePasswordRequest(current, newPw, confirm), bearerJson(token)),
                Map.class);
    }

    private ResponseEntity<String> getMe(String token) {
        return rest.exchange(base() + "/users/me", HttpMethod.GET,
                new HttpEntity<>(bearerJson(token)), String.class);
    }

    private ResponseEntity<String> loginRaw(String password) {
        return rest.postForEntity(base() + "/auth/login",
                new LoginRequest("pwuser", password), String.class);
    }

    /** SUP-21 */
    @Test
    void newPasswordOver72Utf8Bytes_400_andNothingChanges() {
        String token = seedAndLogin();
        String bytes75 = "ậ".repeat(25);
        ResponseEntity<Map> res = changePassword(token, "oldpass123", bytes75, bytes75);
        assertEquals(400, res.getStatusCode().value());
        assertTrue(((Map<?, ?>) res.getBody().get("fieldErrors")).containsKey("newPassword"));
        assertEquals(200, loginRaw("oldpass123").getStatusCode().value());
    }

    @Test
    @SuppressWarnings("unchecked")
    void changePasswordSuccessReturnsNewTokenAndDbUpdated() {
        String oldToken = seedAndLogin();
        String oldHash = userRepository.findByUsername("pwuser").orElseThrow().getPasswordHash();

        ResponseEntity<Map> res = changePassword(oldToken, "oldpass123", "newpass456", "newpass456");
        assertEquals(200, res.getStatusCode().value());
        Map<String, Object> body = res.getBody();
        assertNotNull(body);
        assertNotNull(body.get("accessToken"), "phải trả JWT mới như login");
        assertNotNull(body.get("user"));

        User u = userRepository.findByUsername("pwuser").orElseThrow();
        assertTrue(u.getPasswordHash().startsWith("$2a"), "hash mới phải là BCrypt");
        assertNotEquals(oldHash, u.getPasswordHash());
        assertEquals(2, u.getTokenVersion(), "token_version phải tăng 1");

        // JWT mới mang tokenVersion mới
        Claims c = jwtService.parse((String) body.get("accessToken"));
        assertEquals(2, ((Number) c.get("tokenVersion")).intValue());
    }

    @Test
    void oldPasswordStopsWorking_newPasswordWorks() {
        String oldToken = seedAndLogin();
        changePassword(oldToken, "oldpass123", "newpass456", "newpass456");

        ResponseEntity<String> oldLogin = loginRaw("oldpass123");
        assertEquals(401, oldLogin.getStatusCode().value(), "mật khẩu cũ phải bị từ chối");
        assertTrue(oldLogin.getBody().contains("AUTH_INVALID"));

        ResponseEntity<LoginResponse> newLogin = rest.postForEntity(base() + "/auth/login",
                new LoginRequest("pwuser", "newpass456"), LoginResponse.class);
        assertEquals(200, newLogin.getStatusCode().value(), "mật khẩu mới phải login được");
    }

    @Test
    void oldJwtRejected401_newJwtWorksImmediately() {
        String oldToken = seedAndLogin();
        ResponseEntity<Map> changed = changePassword(oldToken, "oldpass123", "newpass456", "newpass456");
        String newToken = (String) changed.getBody().get("accessToken");

        // JWT cũ (phát hành trước khi đổi) → 401
        ResponseEntity<String> oldRes = getMe(oldToken);
        assertEquals(401, oldRes.getStatusCode().value());
        assertTrue(oldRes.getBody().contains("UNAUTHORIZED"));

        // JWT mới → 200 ngay (phiên hiện tại dùng được — điều kiện hoàn tất AU-06)
        ResponseEntity<String> newRes = getMe(newToken);
        assertEquals(200, newRes.getStatusCode().value());
    }

    @Test
    void wrongCurrentPasswordReturns400AndDbUnchanged() {
        String token = seedAndLogin();
        User before = userRepository.findByUsername("pwuser").orElseThrow();
        String hashBefore = before.getPasswordHash();
        int versionBefore = before.getTokenVersion();

        ResponseEntity<String> res = rest.exchange(base() + "/users/me/password", HttpMethod.PUT,
                new HttpEntity<>(new ChangePasswordRequest("wrongpass", "newpass456", "newpass456"),
                        bearerJson(token)), String.class);
        assertEquals(400, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"currentPassword\""), res.getBody());
        assertTrue(res.getBody().contains("Mật khẩu hiện tại không đúng"), res.getBody());

        // TC-AU-06-02: không đổi gì trong DB
        User after = userRepository.findByUsername("pwuser").orElseThrow();
        assertEquals(hashBefore, after.getPasswordHash());
        assertEquals(versionBefore, after.getTokenVersion());
    }

    @Test
    void confirmMismatchReturns400AndDbUnchanged() {
        String token = seedAndLogin();
        User before = userRepository.findByUsername("pwuser").orElseThrow();

        ResponseEntity<String> res = rest.exchange(base() + "/users/me/password", HttpMethod.PUT,
                new HttpEntity<>(new ChangePasswordRequest("oldpass123", "newpass456", "different"),
                        bearerJson(token)), String.class);
        assertEquals(400, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"confirmPassword\""), res.getBody());

        User after = userRepository.findByUsername("pwuser").orElseThrow();
        assertEquals(before.getPasswordHash(), after.getPasswordHash());
        assertEquals(before.getTokenVersion(), after.getTokenVersion());
    }

    @Test
    void invalidNewPasswordReturns400FieldErrors() {
        String token = seedAndLogin();
        // 5 ký tự
        assertNewPassword400(token, "12345", "12345");
        // có space đầu
        assertNewPassword400(token, " pass123", " pass123");
        // rỗng
        assertNewPassword400(token, "", "");
    }

    private void assertNewPassword400(String token, String newPw, String confirm) {
        ResponseEntity<String> res = rest.exchange(base() + "/users/me/password", HttpMethod.PUT,
                new HttpEntity<>(new ChangePasswordRequest("oldpass123", newPw, confirm),
                        bearerJson(token)), String.class);
        assertEquals(400, res.getStatusCode().value(), "newPassword=" + newPw);
        assertTrue(res.getBody().contains("\"newPassword\""), res.getBody());
    }

    @Test
    void changePasswordWithoutTokenReturns401() {
        ResponseEntity<String> res = rest.exchange(base() + "/users/me/password", HttpMethod.PUT,
                new HttpEntity<>(new ChangePasswordRequest("a", "b", "c"), bearerJson(null)), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }
}
