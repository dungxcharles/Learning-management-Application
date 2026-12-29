package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SUP-02 (AU-03, AU-05, AU-06): các thao tác ghi song song trên cùng một dòng `users` không được ghi đè nhau.
 *
 * Test giữ khóa dòng `users`, chờ tới khi CẢ HAI request đã qua JwtAuthFilter (cùng đọc bản cũ) và đang chờ khóa,
 * rồi mới nhả. Nhờ vậy cuộc đua xảy ra ở mọi lần chạy, theo cả hai thứ tự.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserConcurrentUpdateIntegrationTest {

    private static final String OLD_PASSWORD = "oldpass123";
    private static final String NEW_PASSWORD = "newpass456";

    @LocalServerPort
    int port;
    @Autowired
    TestRestTemplate rest;
    @Autowired
    AuthService authService;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    DataSource dataSource;

    String oldToken;

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        authService.register(new RegisterRequest("sup02_user", OLD_PASSWORD, OLD_PASSWORD, "Old Name", "STUDENT"));
        oldToken = authService.login(new LoginRequest("sup02_user", OLD_PASSWORD)).accessToken();
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @ParameterizedTest(name = "profile update queued first = {0}")
    @ValueSource(booleans = {true, false})
    void profileUpdateRacingLogout_neverRevivesTheOldToken(boolean profileFirst) throws Exception {
        List<ResponseEntity<Map>> res = race(profileFirst, this::updateProfile, this::logout);

        assertEquals(200, res.get(1).getStatusCode().value());
        assertEquals(2, column("token_version"));
        assertEquals(401, me(oldToken));
        if (profileFirst) {
            assertEquals(200, res.get(0).getStatusCode().value());
            assertEquals("New Name", column("display_name"));
        } else {
            // QA-01: logout giành khóa trước → PUT /users/me của phiên cũ phải bị từ chối 401 và không đổi tên
            assertEquals(401, res.get(0).getStatusCode().value());
            assertEquals("Old Name", column("display_name"));
        }
    }

    @ParameterizedTest(name = "profile update queued first = {0}")
    @ValueSource(booleans = {true, false})
    void profileUpdateRacingPasswordChange_neverRevivesOldPasswordOrToken(boolean profileFirst) throws Exception {
        List<ResponseEntity<Map>> res = race(profileFirst, this::updateProfile, this::changePassword);

        assertEquals(200, res.get(1).getStatusCode().value());
        assertEquals(2, column("token_version"));
        assertEquals(401, me(oldToken));
        assertEquals(200, me((String) res.get(1).getBody().get("accessToken")), "JWT mới phải mang tokenVersion mới");
        assertEquals(401, login(OLD_PASSWORD));
        assertEquals(200, login(NEW_PASSWORD));
        if (profileFirst) {
            assertEquals(200, res.get(0).getStatusCode().value());
            assertEquals("New Name", column("display_name"));
        } else {
            // QA-01: changePassword giành khóa trước → PUT /users/me của phiên cũ bị từ chối 401
            assertEquals(401, res.get(0).getStatusCode().value());
            assertEquals("Old Name", column("display_name"));
        }
    }

    @ParameterizedTest(name = "logout queued first = {0}")
    @ValueSource(booleans = {true, false})
    void logoutRacingPasswordChange_staleSessionCannotMutateAfterRevocation(boolean logoutFirst) throws Exception {
        List<ResponseEntity<Map>> res = race(logoutFirst, this::logout, this::changePassword);

        ResponseEntity<Map> logoutRes = res.get(0);
        ResponseEntity<Map> changeRes = res.get(1);
        assertEquals(401, me(oldToken));
        assertEquals(2, column("token_version"), "Không được bump token_version quá 1 lần bởi phiên cũ");
        if (logoutFirst) {
            // Logout giành khóa trước: phiên v1 bị thu hồi → changePassword nhận 401, mật khẩu giữ nguyên.
            assertEquals(200, logoutRes.getStatusCode().value());
            assertEquals(401, changeRes.getStatusCode().value());
            assertEquals(401, login(NEW_PASSWORD));
            assertEquals(200, login(OLD_PASSWORD));
        } else {
            // QA-01: changePassword giành khóa trước (v1 -> v2) → logout cũ (v1) nhận 401, JWT v2 vẫn dùng được.
            assertEquals(200, changeRes.getStatusCode().value());
            assertEquals(401, logoutRes.getStatusCode().value());
            assertEquals(200, me((String) changeRes.getBody().get("accessToken")),
                    "Logout cũ (v1) không được thu hồi JWT v2 mới cấp từ changePassword");
            assertEquals(200, login(NEW_PASSWORD));
            assertEquals(401, login(OLD_PASSWORD));
        }
    }

    /** Trả kết quả theo thứ tự tham số (a, b), bất kể request nào vào hàng đợi khóa trước. */
    private List<ResponseEntity<Map>> race(boolean aFirst, Callable<ResponseEntity<Map>> a,
                                           Callable<ResponseEntity<Map>> b) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try (Connection holder = dataSource.getConnection()) {
            holder.setAutoCommit(false);
            try (PreparedStatement ps = holder.prepareStatement(
                    "SELECT id FROM users WHERE username = 'sup02_user' FOR UPDATE")) {
                ps.executeQuery();
            }
            Future<ResponseEntity<Map>> first = pool.submit(aFirst ? a : b);
            awaitBlocked(1);
            Future<ResponseEntity<Map>> second = pool.submit(aFirst ? b : a);
            awaitBlocked(2);
            holder.rollback();
            holder.setAutoCommit(true);
            ResponseEntity<Map> r1 = first.get(20, TimeUnit.SECONDS);
            ResponseEntity<Map> r2 = second.get(20, TimeUnit.SECONDS);
            return aFirst ? List.of(r1, r2) : List.of(r2, r1);
        } finally {
            pool.shutdownNow();
        }
    }

    private void awaitBlocked(int expected) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            Integer waiting = jdbc.queryForObject("SELECT count(*) FROM pg_stat_activity "
                    + "WHERE datname = current_database() AND wait_event_type = 'Lock'", Integer.class);
            if (waiting != null && waiting >= expected) {
                return;
            }
            TimeUnit.MILLISECONDS.sleep(20);
        }
        fail("Chưa đủ " + expected + " request chờ khóa dòng users");
    }

    private ResponseEntity<Map> updateProfile() {
        return send(HttpMethod.PUT, "/users/me", Map.of("displayName", "New Name"), oldToken);
    }

    private ResponseEntity<Map> logout() {
        return send(HttpMethod.POST, "/auth/logout", null, oldToken);
    }

    private ResponseEntity<Map> changePassword() {
        return send(HttpMethod.PUT, "/users/me/password", Map.of("currentPassword", OLD_PASSWORD,
                "newPassword", NEW_PASSWORD, "confirmPassword", NEW_PASSWORD), oldToken);
    }

    private int me(String token) {
        return send(HttpMethod.GET, "/users/me", null, token).getStatusCode().value();
    }

    private int login(String password) {
        return send(HttpMethod.POST, "/auth/login", Map.of("username", "sup02_user", "password", password), null)
                .getStatusCode().value();
    }

    private Object column(String name) {
        return jdbc.queryForMap("SELECT * FROM users WHERE username = 'sup02_user'").get(name);
    }

    private ResponseEntity<Map> send(HttpMethod method, String path, Object body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method,
                new HttpEntity<>(body, headers), Map.class);
    }
}
