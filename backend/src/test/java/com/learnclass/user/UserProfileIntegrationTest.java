package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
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
 * AU-05 backend tests — AC-AU-05, TC-AU-05-01/02. Server thật RANDOM_PORT.
 * GET/PUT /users/me chỉ đọc/ghi đúng người đang đăng nhập; chỉ displayName được đổi.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserProfileIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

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
        authService.register(new RegisterRequest("profileuser", "secret123", "secret123", "Profile User", "STUDENT"));
        return authService.login(new LoginRequest("profileuser", "secret123")).accessToken();
    }

    private HttpHeaders bearerJson(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    private ResponseEntity<Map> getMe(String token) {
        HttpHeaders h = token == null ? new HttpHeaders() : bearerJson(token);
        return rest.exchange(base() + "/users/me", HttpMethod.GET, new HttpEntity<>(h), Map.class);
    }

    @Test
    void getMeWithoutTokenReturns401() {
        ResponseEntity<String> res = rest.exchange(base() + "/users/me", HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMeReturnsCurrentUserWithoutHash() {
        String token = seedAndLogin();
        ResponseEntity<Map> res = getMe(token);
        assertEquals(200, res.getStatusCode().value());
        Map<String, Object> body = res.getBody();
        assertNotNull(body);
        User u = userRepository.findByUsername("profileuser").orElseThrow();
        assertEquals(u.getId(), ((Number) body.get("id")).longValue());
        assertEquals("profileuser", body.get("username"));
        assertEquals("Profile User", body.get("displayName"));
        assertEquals("STUDENT", body.get("role"));
        assertEquals(1, ((Number) body.get("tokenVersion")).intValue());
        assertNotNull(body.get("createdAt"));
        // Không lộ hash
        assertFalse(body.containsKey("passwordHash"));
        assertFalse(body.containsKey("password"));
    }

    @Test
    void putMeUpdatesDisplayNameTrimmed() {
        String token = seedAndLogin();
        ResponseEntity<Map> res = rest.exchange(base() + "/users/me", HttpMethod.PUT,
                new HttpEntity<>("{\"displayName\":\"  New Name  \"}", bearerJson(token)), Map.class);
        assertEquals(200, res.getStatusCode().value());
        assertEquals("New Name", res.getBody().get("displayName"), "phải trim trước khi lưu");
        User u = userRepository.findByUsername("profileuser").orElseThrow();
        assertEquals("New Name", u.getDisplayName());
    }

    @Test
    void putMeIgnoresUsernameAndRoleInPayload() {
        String token = seedAndLogin();
        // TC-AU-05-02: cố tình gửi username/role khác → bị bỏ qua, DB không đổi
        ResponseEntity<Map> res = rest.exchange(base() + "/users/me", HttpMethod.PUT,
                new HttpEntity<>("{\"displayName\":\"Renamed\",\"username\":\"hack\",\"role\":\"TEACHER\"}",
                        bearerJson(token)), Map.class);
        assertEquals(200, res.getStatusCode().value());
        assertEquals("Renamed", res.getBody().get("displayName"));
        User u = userRepository.findByUsername("profileuser").orElseThrow();
        assertEquals("profileuser", u.getUsername(), "username không được đổi qua API này");
        assertEquals(Role.STUDENT, u.getRole(), "role không được đổi qua API này");
        assertEquals("Renamed", u.getDisplayName());
    }

    @Test
    void putMeInvalidDisplayNameReturns400FieldErrors() {
        String token = seedAndLogin();
        assert400(token, null);          // thiếu trường
        assert400(token, "");            // rỗng
        assert400(token, "   ");         // chỉ khoảng trắng
        assert400(token, "A");           // 1 ký tự
        assert400(token, "x".repeat(101)); // 101 ký tự
    }

    @Test
    void deleteMeWithValidJwtReturns405MethodNotAllowed() {
        String token = seedAndLogin();
        ResponseEntity<Map> res = rest.exchange(base() + "/users/me", HttpMethod.DELETE,
                new HttpEntity<>(bearerJson(token)), Map.class);
        assertEquals(405, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertEquals(405, ((Number) res.getBody().get("status")).intValue());
        assertEquals("METHOD_NOT_ALLOWED", res.getBody().get("errorCode"));
        assertEquals("Phương thức HTTP không được hỗ trợ", res.getBody().get("message"));
    }

    private void assert400(String token, String displayName) {
        String body = displayName == null ? "{}" : "{\"displayName\":" + quote(displayName) + "}";
        ResponseEntity<String> res = rest.exchange(base() + "/users/me", HttpMethod.PUT,
                new HttpEntity<>(body, bearerJson(token)), String.class);
        assertEquals(400, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"fieldErrors\""), res.getBody());
        assertTrue(res.getBody().contains("\"displayName\""), res.getBody());
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
