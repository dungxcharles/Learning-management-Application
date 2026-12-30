package com.learnclass.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.TestDbCleaner;
import com.learnclass.user.AuthService;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** KT-007 (ký tự NUL, năm ngoài 1–9999), KT-014 (locale máy chủ), KT-015 (JSON sai kiểu): dữ liệu client sai phải là 400. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class InputBoundaryIntegrationTest {

    private static final String BOUNDARY = "kt008-boundary";
    /** Chuỗi escape của JSON; trong multipart dùng ký tự thật. */
    private static final String JSON_NUL = "ab\\u0000cd";
    private static final String RAW_NUL = "ab\u0000cd";
    private static final String OPTIONS = "[{\"content\":\"A\",\"isCorrect\":true},{\"content\":\"%s\",\"isCorrect\":false},"
            + "{\"content\":\"C\",\"isCorrect\":false},{\"content\":\"D\",\"isCorrect\":false}]";

    @LocalServerPort
    int port;
    @Autowired
    AuthService authService;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    ObjectMapper json;

    final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    String teacher;
    String student;
    JsonNode clazz;

    @BeforeEach
    void setUp() throws Exception {
        TestDbCleaner.cleanAll(jdbc);
        teacher = register("kt008_teacher", "TEACHER");
        student = register("kt008_student", "STUDENT");
        clazz = ok(send("POST", "/classes", teacher, "{\"name\":\"KT-007 Class\"}"), 201);
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @Test
    void nulInJsonText_400WithFieldName(CapturedOutput output) throws Exception {
        String quizzes = "/classes/" + clazz.get("id") + "/quizzes";
        long quizId = ok(send("POST", quizzes, teacher, "{\"title\":\"Quiz\"}"), 201).get("id").asLong();
        String register = "{\"username\":\"%s\",\"password\":\"%s\",\"confirmPassword\":\"Pass123!\",\"displayName\":\"%s\",\"role\":\"STUDENT\"}";

        assertField("name", send("POST", "/classes", teacher, "{\"name\":\"" + JSON_NUL + "\"}"));
        assertField("name", send("PUT", "/classes/" + clazz.get("id"), teacher, "{\"name\":\"" + JSON_NUL + "\"}"));
        assertField("description", send("POST", "/classes", teacher, "{\"name\":\"Class\",\"description\":\"" + JSON_NUL + "\"}"));
        assertField("displayName", send("POST", "/auth/register", null, register.formatted("kt008_new", "Pass123!", JSON_NUL)));
        assertField("username", send("POST", "/auth/register", null, register.formatted(JSON_NUL, "Pass123!", "Name")));
        assertField("password", send("POST", "/auth/register", null, register.formatted("kt008_new", JSON_NUL, "Name")));
        assertField("username", send("POST", "/auth/login", null, "{\"username\":\"" + JSON_NUL + "\",\"password\":\"x\"}"));
        assertField("displayName", send("PUT", "/users/me", student, "{\"displayName\":\"" + JSON_NUL + "\"}"));
        // String.trim() bỏ NUL ở hai đầu, nên phải chặn trước khi trim
        assertField("joinCode", send("POST", "/classes/join", student,
                "{\"joinCode\":\"" + clazz.get("joinCode").asText() + "\\u0000\"}"));
        assertField("title", send("POST", quizzes, teacher, "{\"title\":\"" + JSON_NUL + "\"}"));
        assertField("description", send("PUT", "/quizzes/" + quizId, teacher,
                "{\"title\":\"Quiz\",\"description\":\"" + JSON_NUL + "\"}"));
        assertField("questions[0].content", send("PUT", "/quizzes/" + quizId + "/questions", teacher,
                "{\"questions\":[{\"content\":\"" + JSON_NUL + "\",\"options\":" + OPTIONS.formatted("B") + "}]}"));
        assertField("questions[0].options[1].content", send("PUT", "/quizzes/" + quizId + "/questions", teacher,
                "{\"questions\":[{\"content\":\"Q\",\"options\":" + OPTIONS.formatted(JSON_NUL) + "}]}"));
        assertField("feedback", send("PUT", "/submissions/1/grade", teacher,
                "{\"fileVersion\":\"" + "a".repeat(64) + "\",\"score\":8,\"feedback\":\"" + JSON_NUL + "\"}"));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM class_member", Integer.class));
        assertNoErrorLog(output);
    }

    @Test
    void nulInMultipartText_400WithFieldName(CapturedOutput output) throws Exception {
        String base = "/classes/" + clazz.get("id");
        long documentId = ok(sendForm("POST", base + "/documents", Map.of("title", "Doc"), true), 201).get("id").asLong();
        long assignmentId = ok(sendForm("POST", base + "/assignments", Map.of("title", "Work"), false), 201).get("id").asLong();

        assertField("title", sendForm("POST", base + "/documents", Map.of("title", RAW_NUL), true));
        assertField("description", sendForm("POST", base + "/documents", Map.of("title", "Doc", "description", RAW_NUL), true));
        assertField("title", sendForm("PUT", "/documents/" + documentId, Map.of("title", RAW_NUL), false));
        assertField("title", sendForm("POST", base + "/assignments", Map.of("title", RAW_NUL), false));
        assertField("instructions", sendForm("PUT", "/assignments/" + assignmentId, Map.of("title", "Work", "instructions", RAW_NUL), false));
        assertNoErrorLog(output);
    }

    @Test
    void lineBreaksAndTabsAreKept() throws Exception {
        String text = "Line 1\n\tLine 2\r\nLine 3";
        String escaped = json.writeValueAsString(text);
        assertEquals(text, ok(send("POST", "/classes", teacher, "{\"name\":\"Class\",\"description\":" + escaped + "}"), 201)
                .get("description").asText());
        assertEquals(text, ok(sendForm("POST", "/classes/" + clazz.get("id") + "/assignments",
                Map.of("title", "Work", "instructions", text), false), 201).get("instructions").asText());
    }

    @Test
    void deadlineOutsideYears1To9999_400(CapturedOutput output) throws Exception {
        String quizzes = "/classes/" + clazz.get("id") + "/quizzes";
        String assignments = "/classes/" + clazz.get("id") + "/assignments";
        long quizId = ok(send("POST", quizzes, teacher, "{\"title\":\"Quiz\"}"), 201).get("id").asLong();
        long assignmentId = ok(sendForm("POST", assignments, Map.of("title", "Work"), false), 201).get("id").asLong();
        for (String deadline : new String[]{"+10000-01-01T00:00:00Z", "+999999-01-01T00:00:00Z", "0000-12-31T23:59:59Z", "-999999-01-01T00:00:00Z"}) {
            String body = "{\"title\":\"Quiz\",\"deadline\":\"" + deadline + "\"}";
            assertField("deadline", send("POST", quizzes, teacher, body));
            assertField("deadline", send("PUT", "/quizzes/" + quizId, teacher, body));
            assertField("deadline", sendForm("POST", assignments, Map.of("title", "Work", "deadline", deadline), false));
            assertField("deadline", sendForm("PUT", "/assignments/" + assignmentId, Map.of("title", "Work", "deadline", deadline), false));
        }
        ok(send("POST", quizzes, teacher, "{\"title\":\"Quiz\",\"deadline\":\"9999-12-31T23:59:59.999999Z\"}"), 201);
        assertNoErrorLog(output);
    }

    @Test
    void wrongJsonTypes_400() throws Exception {
        String quizzes = "/classes/" + clazz.get("id") + "/quizzes";
        String[] wrongQuizFields = {"\"timeLimit\":\"30\"", "\"timeLimit\":\"\"", "\"timeLimit\":true", "\"timeLimit\":30.0",
                "\"deadline\":1893456000", "\"deadline\":1893456000.5", "\"deadline\":\"1893456000\"",
                "\"shuffleQuestions\":\"true\"", "\"shuffleOptions\":1"};
        for (String field : wrongQuizFields) {
            assertEquals(400, send("POST", quizzes, teacher, "{\"title\":\"Quiz\"," + field + "}").statusCode(), field);
        }
        for (String name : new String[]{"true", "123456", "1.5555", "[\"abc\"]", "{}"}) {
            assertEquals(400, send("POST", "/classes", teacher, "{\"name\":" + name + "}").statusCode(), name);
        }
        for (String grade : new String[]{"\"score\":\"7.5\"", "\"score\":7.5,\"feedback\":5"}) {
            HttpResponse<String> res = send("PUT", "/submissions/1/grade", teacher,
                    "{\"fileVersion\":\"" + "a".repeat(64) + "\"," + grade + "}");
            assertEquals(400, res.statusCode(), grade);
        }
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM quiz", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM classes", Integer.class));
    }

    /** Các payload frontend đang gửi (quizService.js, classService.js) vẫn được nhận. */
    @Test
    void payloadsSentByFrontend_areStillAccepted() throws Exception {
        String quizzes = "/classes/" + clazz.get("id") + "/quizzes";
        ok(send("POST", quizzes, teacher, "{\"title\":\"Quiz\",\"description\":null,\"deadline\":null,\"timeLimit\":null,"
                + "\"shuffleQuestions\":false,\"shuffleOptions\":false}"), 201);
        JsonNode quiz = ok(send("POST", quizzes, teacher, "{\"title\":\"Quiz\",\"description\":\"d\",\"deadline\":\"2030-01-01T10:00:00.000Z\","
                + "\"timeLimit\":30,\"shuffleQuestions\":true,\"shuffleOptions\":false}"), 201);
        assertEquals("2030-01-01T10:00:00Z", quiz.get("deadline").asText());
        ok(send("PUT", "/quizzes/" + quiz.get("id") + "/questions", teacher,
                "{\"questions\":[{\"content\":\"Q\",\"options\":" + OPTIONS.formatted("B") + "}]}"), 200);
        ok(send("POST", "/classes", teacher, "{\"name\":\"123456\",\"description\":\"\"}"), 201);
    }

    /** KT-014: `I` và `i` đổi khác nhau trong locale Thổ Nhĩ Kỳ. */
    @Test
    void usernameAndJoinCode_doNotDependOnServerLocale() throws Exception {
        jdbc.update("UPDATE classes SET join_code = 'IIII11' WHERE id = ?", clazz.get("id").asLong());
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            String body = "{\"username\":\"KT_ISTANBUL\",\"password\":\"Pass123!\",\"confirmPassword\":\"Pass123!\","
                    + "\"displayName\":\"Name\",\"role\":\"STUDENT\"}";
            assertEquals("kt_istanbul", ok(send("POST", "/auth/register", null, body), 201).get("username").asText());
            ok(send("POST", "/auth/login", null, "{\"username\":\"KT_ISTANBUL\",\"password\":\"Pass123!\"}"), 200);
            ok(send("POST", "/classes/join", student, "{\"joinCode\":\"iiii11\"}"), 200);
            assertTrue(com.learnclass.storage.AllowedType.DOC.allows("PDF"));
        } finally {
            Locale.setDefault(original);
        }
    }

    private String register(String username, String role) {
        authService.register(new RegisterRequest(username, "Pass123!", "Pass123!", username, role));
        return authService.login(new LoginRequest(username, "Pass123!")).accessToken();
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        return send(method, path, token, "application/json", body);
    }

    private HttpResponse<String> sendForm(String method, String path, Map<String, String> fields, boolean withFile) throws Exception {
        StringBuilder body = new StringBuilder();
        new LinkedHashMap<>(fields).forEach((name, value) -> body.append("--" + BOUNDARY
                + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n"));
        if (withFile) {
            body.append("--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"a.pdf\"\r\n"
                    + "Content-Type: application/pdf\r\n\r\n%PDF-1.4\r\n");
        }
        body.append("--" + BOUNDARY + "--\r\n");
        return send(method, path, teacher, "multipart/form-data; boundary=" + BOUNDARY, body.toString());
    }

    private HttpResponse<String> send(String method, String path, String token, String contentType, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1" + path))
                .header("Content-Type", contentType)
                .method(method, HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        if (token != null) request.header("Authorization", "Bearer " + token);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode ok(HttpResponse<String> res, int status) throws Exception {
        assertEquals(status, res.statusCode(), res.body());
        return json.readTree(res.body());
    }

    private void assertField(String field, HttpResponse<String> res) throws Exception {
        JsonNode body = ok(res, 400);
        assertEquals("VALIDATION_ERROR", body.get("errorCode").asText(), res.body());
        assertTrue(body.get("fieldErrors").hasNonNull(field), field + " <- " + res.body());
        assertEquals(1, body.get("fieldErrors").size(), res.body());
    }

    private static void assertNoErrorLog(CapturedOutput output) {
        assertFalse(output.getAll().contains(" ERROR "), "Dữ liệu client sai không được ghi log ERROR");
    }
}
