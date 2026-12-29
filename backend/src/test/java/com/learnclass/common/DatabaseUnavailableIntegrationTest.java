package com.learnclass.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.TestDbCleaner;
import com.learnclass.classes.ClassRepository;
import com.learnclass.user.AuthService;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;

import javax.sql.DataSource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * SUP-23: DB không phục vụ được là 503, không phải 401 (401 làm frontend xóa phiên và bản nháp quiz).
 * Lỗi DB được tạo thật: pool chỉ có 1 kết nối và test đang giữ kết nối đó.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.datasource.hikari.connection-timeout=300"})
@ExtendWith(OutputCaptureExtension.class)
class DatabaseUnavailableIntegrationTest {

    private static final String LOGIN_JSON = "{\"username\":\"sup23_teacher\",\"password\":\"Pass123!\"}";

    @LocalServerPort
    int port;
    @Autowired
    AuthService authService;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    DataSource dataSource;
    @Autowired
    ObjectMapper json;
    @SpyBean
    ClassRepository classRepository;

    final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    String token;

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);
        authService.register(new RegisterRequest("sup23_teacher", "Pass123!", "Pass123!", "Teacher", "TEACHER"));
        token = authService.login(new LoginRequest("sup23_teacher", "Pass123!")).accessToken();
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @Test
    void validJwt_databaseDown_503_andSessionWorksAgainAfterRecovery(CapturedOutput output) throws Exception {
        try (Connection held = dataSource.getConnection()) {
            assertApiError(get("/users/me", token), 503, "SERVICE_UNAVAILABLE");
        }
        assertTrue(output.getAll().contains(" ERROR "), "Lỗi hạ tầng phải có log ERROR");
        assertFalse(output.getAll().contains(token), "Không được ghi JWT vào log");
        assertEquals(200, get("/users/me", token).statusCode());
    }

    @Test
    void forgedOrGarbageJwt_databaseDown_still401() throws Exception {
        String wrongSignature = token.substring(0, token.lastIndexOf('.') + 1) + "A".repeat(43);
        try (Connection held = dataSource.getConnection()) {
            assertApiError(get("/users/me", wrongSignature), 401, "UNAUTHORIZED");
            assertApiError(get("/users/me", "garbage"), 401, "UNAUTHORIZED");
            assertApiError(get("/users/me", null), 401, "UNAUTHORIZED");
        }
    }

    @Test
    void login_databaseDown_503() throws Exception {
        try (Connection held = dataSource.getConnection()) {
            HttpResponse<String> res = http.send(request("/auth/login").header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(LOGIN_JSON)).build(), HttpResponse.BodyHandlers.ofString());
            assertApiError(res, 503, "SERVICE_UNAVAILABLE");
        }
    }

    @Test
    void serviceEndpoint_databaseFailsAfterAuthentication_503() throws Exception {
        doThrow(new DataAccessResourceFailureException("connection lost"))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
        doThrow(new CannotCreateTransactionException("connection lost"))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
        doThrow(new QueryTimeoutException("query timed out"))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
        doThrow(new TransactionSystemException("tx commit failed", new SQLTransientConnectionException("pool closed")))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
        doThrow(new JpaSystemException(new RuntimeException("conn terminated",
                new SQLException("FATAL: terminating connection", "08006"))))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
    }

    @Test
    void nonTransientProgrammingDataErrors_return500Not503_QA06() throws Exception {
        doThrow(new BadSqlGrammarException("query", "SELECT broken", new SQLException("syntax error", "42601")))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 500, "INTERNAL_ERROR");

        doThrow(new InvalidDataAccessApiUsageException("invalid query parameter"))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 500, "INTERNAL_ERROR");

        doThrow(new IncorrectResultSizeDataAccessException(1, 2))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 500, "INTERNAL_ERROR");

        doThrow(new TransactionSystemException("non-connection rollback", new IllegalStateException("bug")))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 500, "INTERNAL_ERROR");
    }

    /** KT-001: xung đột ghi không phải DB ngừng phục vụ. Lỗi khóa tạm thời vẫn là 503 (SUP-23). */
    @Test
    void optimisticConflict_409WithoutDatabaseUnavailableLog_lockFailureStill503(CapturedOutput output) throws Exception {
        for (RuntimeException conflict : new RuntimeException[]{
                new ObjectOptimisticLockingFailureException("Clazz", 1L),
                new OptimisticLockingFailureException("row was updated or deleted"),
                new TransactionSystemException("commit failed", new OptimisticLockingFailureException("stale row"))}) {
            doThrow(conflict).when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
            assertApiError(get("/classes", token), 409, "CONFLICT");
        }
        assertFalse(output.getAll().contains("Database unavailable"), "Xung đột ghi không được báo là DB ngừng");
        assertFalse(output.getAll().contains(" ERROR "), "Xung đột ghi không phải lỗi máy chủ");

        doThrow(new CannotAcquireLockException("lock timeout"))
                .when(classRepository).findByTeacherIdOrderByCreatedAtDesc(any());
        assertApiError(get("/classes", token), 503, "SERVICE_UNAVAILABLE");
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1" + path));
    }

    private HttpResponse<String> get(String path, String jwt) throws Exception {
        HttpRequest.Builder request = request(path).GET();
        if (jwt != null) request.header("Authorization", "Bearer " + jwt);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void assertApiError(HttpResponse<String> res, int status, String errorCode) throws Exception {
        assertEquals(status, res.statusCode(), res.body());
        String contentType = res.headers().firstValue("Content-Type").orElse("");
        assertTrue(contentType.startsWith("application/json"), contentType);
        JsonNode body = json.readTree(res.body());
        assertEquals(status, body.get("status").asInt());
        assertEquals(errorCode, body.get("errorCode").asText());
        assertFalse(body.get("message").asText().isBlank());
        assertTrue(body.hasNonNull("timestamp"));
    }
}
