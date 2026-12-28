package com.learnclass.config;

import com.learnclass.TestDbCleaner;
import com.learnclass.user.AuthService;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AU-04 integration tests — AC-AU-04 cơ chế, NFR-02, Spec §10.2.
 *
 * Dùng server thật (RANDOM_PORT) để có đủ context-path /api/v1 + filter chain thật.
 * KHÔNG phụ thuộc backend đang chạy ở port 8080.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class JwtAuthFilterIntegrationTest {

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

    @Value("${app.jwt.secret}")
    String jwtSecret;

    String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void cleanUp() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    private User seed() {
        authService.register(new RegisterRequest("filteruser", "secret123", "secret123", "Filter User", "STUDENT"));
        return userRepository.findByUsername("filteruser").orElseThrow();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        return h;
    }

    private ResponseEntity<String> getProtected(String token) {
        HttpHeaders h = token == null ? new HttpHeaders() : bearer(token);
        // Dùng route không tồn tại thật: /users/me đã có từ AU-05 nên không còn 404 nữa
        return rest.exchange(base() + "/nonexistent", HttpMethod.GET, new HttpEntity<>(h), String.class);
    }

    @Test
    void protectedRouteWithoutTokenReturns401Json() {
        ResponseEntity<String> res = getProtected(null);
        assertEquals(401, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().contains("\"errorCode\":\"UNAUTHORIZED\""), res.getBody());
        assertTrue(res.getBody().contains("\"status\":401"), res.getBody());
    }

    @Test
    void garbageTokenReturns401() {
        ResponseEntity<String> res = getProtected("abc.def");
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    void tokenSignedWithWrongSecretReturns401() {
        User u = seed();
        JwtService wrongKey = new JwtService("wrong-secret-0123456789abcdef0123456789abcdef0123456789", 3600000);
        String token = wrongKey.issueToken(u);
        ResponseEntity<String> res = getProtected(token);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    void expiredTokenReturns401() {
        User u = seed();
        JwtService expiredIssuer = new JwtService(jwtSecret, -10000); // exp ở quá khứ
        String token = expiredIssuer.issueToken(u);
        ResponseEntity<String> res = getProtected(token);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    void validTokenPassesFilter_not401() {
        User u = seed();
        String token = jwtService.issueToken(u);
        ResponseEntity<String> res = getProtected(token);
        // Route không tồn tại (/nonexistent) → 404 chứng minh request đã đi qua filter.
        // (Lúc AU-04 test này dùng /users/me; từ AU-05 route đó trả 200 nên đổi sang /nonexistent.)
        assertEquals(404, res.getStatusCode().value(), "Expected 404 (route không tồn tại), got: " + res.getStatusCode());
    }

    @Test
    void validTokenButTokenVersionBumpedInDbReturns401() {
        User u = seed();
        String token = jwtService.issueToken(u); // claim tokenVersion = 1
        u.bumpTokenVersion();                     // DB tăng lên 2 (giả lập logout/đổi mật khẩu)
        userRepository.save(u);
        ResponseEntity<String> res = getProtected(token);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    void publicAuthRoutesNotBlockedByFilter() {
        // POST /auth/register không token → 201
        ResponseEntity<String> reg = rest.postForEntity(base() + "/auth/register",
                new RegisterRequest("publicuser", "secret123", "secret123", "Public User", "TEACHER"),
                String.class);
        assertEquals(201, reg.getStatusCode().value());

        // (Login sai password → 401 AUTH_INVALID đã cover ở AuthServiceLoginTest;
        //  TestRestTemplate không đọc được body 401 của POST do JDK auth-retry, nên không assert ở đây.)

        // POST /auth/login đúng → 200 + accessToken
        ResponseEntity<LoginResponse> ok = rest.postForEntity(base() + "/auth/login",
                new LoginRequest("publicuser", "secret123"), LoginResponse.class);
        assertEquals(200, ok.getStatusCode().value());
        assertNotNull(ok.getBody());
        assertNotNull(ok.getBody().accessToken());
    }
}
