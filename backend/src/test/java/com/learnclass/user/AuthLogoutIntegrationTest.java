package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.config.JwtService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AU-03 backend tests — AC-AU-03 phần server (logout bump tokenVersion,
 * JWT cũ bị từ chối 401 ngay), TC-AU-03-01. Server thật RANDOM_PORT, không mock filter.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthLogoutIntegrationTest {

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
        // Dùng java.net.http.HttpClient: không tự retry POST khi server trả 401
        // (SimpleClientHttpRequestFactory/JDK bị lỗi "cannot retry ... streaming mode")
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    private String seedAndLogin() {
        authService.register(new RegisterRequest("logoutuser", "secret123", "secret123", "Logout User", "STUDENT"));
        return authService.login(new LoginRequest("logoutuser", "secret123")).accessToken();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        return h;
    }

    private ResponseEntity<String> postLogout(String token) {
        return rest.exchange(base() + "/auth/logout", HttpMethod.POST,
                new HttpEntity<>(bearer(token)), String.class);
    }

    @Test
    void logoutReturns200AndBumpsTokenVersionInDb() {
        String token = seedAndLogin();
        ResponseEntity<String> res = postLogout(token);
        assertEquals(200, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().contains("Đã đăng xuất"), res.getBody());
        User u = userRepository.findByUsername("logoutuser").orElseThrow();
        assertEquals(2, u.getTokenVersion(), "token_version phải tăng 1 → 2 sau logout");
    }

    @Test
    void oldTokenRejected401ImmediatelyAfterLogout() {
        String token = seedAndLogin();
        postLogout(token);
        // JWT cũ gọi route riêng tư → 401 ngay (filter bắt tokenVersion lệch)
        ResponseEntity<String> res = rest.exchange(base() + "/users/me", HttpMethod.GET,
                new HttpEntity<>(bearer(token)), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    void loginAfterLogoutSucceedsAndNewTokenCarriesBumpedVersion() {
        String oldToken = seedAndLogin();
        postLogout(oldToken);
        // Đăng nhập lại bằng mật khẩu cũ vẫn được (logout không đổi mật khẩu)
        ResponseEntity<LoginResponse> login = rest.postForEntity(base() + "/auth/login",
                new LoginRequest("logoutuser", "secret123"), LoginResponse.class);
        assertEquals(200, login.getStatusCode().value());
        String newToken = login.getBody().accessToken();
        Claims claims = jwtService.parse(newToken);
        assertEquals(2, ((Number) claims.get("tokenVersion")).intValue());
        // Token mới qua được filter: GET /users/me → 200
        ResponseEntity<String> me = rest.exchange(base() + "/users/me", HttpMethod.GET,
                new HttpEntity<>(bearer(newToken)), String.class);
        assertEquals(200, me.getStatusCode().value());
    }

    @Test
    void logoutWithoutTokenReturns401() {
        ResponseEntity<String> res = rest.exchange(base() + "/auth/logout", HttpMethod.POST,
                new HttpEntity<>(new HttpHeaders()), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }
}
