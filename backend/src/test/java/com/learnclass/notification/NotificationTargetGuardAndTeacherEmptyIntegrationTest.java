package com.learnclass.notification;

import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * STAB-10.04 (GATE-STAB-10-05): production PostgreSQL integration tests for
 * TC-STAB-NOTI-11 (Teacher empty & 403 guards) and TC-STAB-NOTI-10 (GET /notifications/{id}/target
 * auth, available 200, deleted 404 generic, lost membership 403 generic without resource oracle,
 * EligibilityPolicy 403, deleted class 404, cross-account 403, direct download/detail guard,
 * and preserved read_at across target errors).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NotificationTargetGuardAndTeacherEmptyIntegrationTest {

    private static final String SCHEMA = "stab10_04_tg_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    private static final byte[] MINIMAL_PDF = "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

    private static String jdbcBaseUrl() {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "5432");
        String db = System.getenv().getOrDefault("TEST_DB_NAME", "learnclass_test");
        return "jdbc:postgresql://" + host + ":" + port + "/" + db;
    }

    private static String dbUser() {
        return System.getenv().getOrDefault("DB_USER", "learnclass");
    }

    private static String dbPassword() {
        return System.getenv().getOrDefault("DB_PASSWORD", "learnclass");
    }

    @DynamicPropertySource
    static void registerIsolatedSchema(DynamicPropertyRegistry registry) {
        try (Connection c = DriverManager.getConnection(jdbcBaseUrl(), dbUser(), dbPassword());
             Statement st = c.createStatement()) {
            st.execute("CREATE SCHEMA " + SCHEMA);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create isolated schema " + SCHEMA, e);
        }
        registry.add("spring.datasource.url", () -> jdbcBaseUrl() + "?currentSchema=" + SCHEMA);
    }

    @AfterAll
    static void dropIsolatedSchema() {
        try (Connection c = DriverManager.getConnection(jdbcBaseUrl(), dbUser(), dbPassword());
             Statement st = c.createStatement()) {
            st.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to drop isolated schema " + SCHEMA, e);
        }
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassMemberRepository members;
    @Autowired FileStorageService storage;
    @Autowired JdbcTemplate jdbc;

    private final List<Long> createdClassIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    @BeforeEach
    void setup() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");
    }

    @AfterEach
    void cleanup() {
        List<String> files = new ArrayList<>();
        for (Long cid : createdClassIds) {
            files.addAll(jdbc.queryForList("SELECT stored_file_path FROM document WHERE class_id = ?", String.class, cid));
            files.addAll(jdbc.queryForList(
                    "SELECT stored_file_path FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id = ?)",
                    String.class, cid));
        }
        if (!createdUserIds.isEmpty()) {
            String ph = String.join(",", createdUserIds.stream().map(id -> "?").toList());
            Object[] uids = createdUserIds.toArray();
            jdbc.update("DELETE FROM notification WHERE recipient_id IN (" + ph + ")", uids);
            jdbc.update("DELETE FROM notification_event WHERE actor_id IN (" + ph + ")", uids);
        }
        for (Long cid : createdClassIds) {
            jdbc.update("DELETE FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id = ?)", cid);
            jdbc.update("DELETE FROM question_option WHERE question_id IN (SELECT id FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id = ?))", cid);
            jdbc.update("DELETE FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id = ?)", cid);
            jdbc.update("DELETE FROM quiz WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM assignment WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM document WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM class_member WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM classes WHERE id = ?", cid);
        }
        for (Long uid : createdUserIds) {
            jdbc.update("DELETE FROM users WHERE id = ?", uid);
        }
        createdClassIds.clear();
        createdUserIds.clear();
        files.forEach(storage::delete);
    }

    private record Actor(Long id, String username, String token) {}

    private Actor register(String prefix, Role role) {
        String uname = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        auth.register(new RegisterRequest(uname, "GuardPass123", "GuardPass123", "User " + uname, role.name()));
        String token = auth.login(new LoginRequest(uname, "GuardPass123")).accessToken();
        Long id = users.findByUsername(uname).orElseThrow().getId();
        createdUserIds.add(id);
        return new Actor(id, uname, token);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> jsonReq(HttpMethod method, String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> multipartReq(HttpMethod method, String path, String token, MultiValueMap<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    private ResponseEntity<byte[]> binaryGet(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
    }

    private ByteArrayResource filePart(String filename, byte[] bytes) {
        return new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> listItems(String token) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.GET, "/notifications?limit=100", token, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        return (List<Map<String, Object>>) resp.getBody().get("items");
    }

    private Instant dbInstant(String sql, Object... args) {
        OffsetDateTime odt = jdbc.queryForObject(sql, (rs, rowNum) -> rs.getObject(1, OffsetDateTime.class), args);
        return odt == null ? null : odt.toInstant().truncatedTo(ChronoUnit.MICROS);
    }

    private long createAndPublishQuiz(long classId, String teacherToken, String title, Instant deadline) {
        ResponseEntity<Map> draft = jsonReq(HttpMethod.POST, "/classes/" + classId + "/quizzes", teacherToken, Map.of(
                "title", title,
                "deadline", deadline.truncatedTo(ChronoUnit.MICROS).toString(),
                "timeLimit", 30,
                "shuffleQuestions", false,
                "shuffleOptions", false
        ));
        assertEquals(HttpStatus.CREATED, draft.getStatusCode());
        long quizId = ((Number) draft.getBody().get("id")).longValue();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<List> putQ = rest.exchange(
                "http://localhost:" + port + "/api/v1/quizzes/" + quizId + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(Map.of(
                        "content", "Q1?",
                        "options", List.of(
                                Map.of("content", "A", "isCorrect", true),
                                Map.of("content", "B", "isCorrect", false),
                                Map.of("content", "C", "isCorrect", false),
                                Map.of("content", "D", "isCorrect", false)
                        )
                ))), headers),
                List.class
        );
        assertEquals(HttpStatus.OK, putQ.getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        return quizId;
    }

    private long createAndPublishAssignment(long classId, String teacherToken, String title, Instant deadline) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", title);
        body.add("instructions", "Instructions for " + title);
        body.add("deadline", deadline.truncatedTo(ChronoUnit.MICROS).toString());
        ResponseEntity<Map> draft = multipartReq(HttpMethod.POST, "/classes/" + classId + "/assignments", teacherToken, body);
        assertEquals(HttpStatus.CREATED, draft.getStatusCode());
        long asgId = ((Number) draft.getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());
        return asgId;
    }

    private long uploadDocument(long classId, String teacherToken, String title, String filename) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", title);
        body.add("file", filePart(filename, ("content-" + title).getBytes(StandardCharsets.UTF_8)));
        ResponseEntity<Map> resp = multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, body);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        return ((Number) resp.getBody().get("id")).longValue();
    }

    private void assertNoForbiddenMetadata(Map<?, ?> body, String... forbiddenTokens) {
        Map<Object, Object> inspectable = new java.util.LinkedHashMap<>(body);
        Object ts = inspectable.remove("timestamp");
        if (ts != null) {
            assertDoesNotThrow(() -> Instant.parse(String.valueOf(ts)), "timestamp must be ISO-8601 instant");
        }
        String raw = String.valueOf(inspectable);
        for (String token : forbiddenTokens) {
            assertFalse(raw.contains(token), "Response leaked forbidden metadata [" + token + "]: " + raw);
        }
    }

    // ==================== 1. PB-05.02 (updated from TC-STAB-NOTI-11): Teacher Events, Target Guard, Masking & Isolation ====================

    @Test
    @SuppressWarnings("unchecked")
    void tcNoti11TeacherReceivesOnlyStudentJoinAndFirstSubmitWithTargetGuardMaskingAndZeroSelfNotify() {
        Actor teacher = register("t11t", Role.TEACHER);
        Actor otherTeacher = register("t11tb", Role.TEACHER);
        Actor s1 = register("t11s", Role.STUDENT);

        ResponseEntity<Map> cls = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Teacher Notification Class"));
        assertEquals(HttpStatus.CREATED, cls.getStatusCode());
        long classId = ((Number) cls.getBody().get("id")).longValue();
        String joinCode = (String) cls.getBody().get("joinCode");
        createdClassIds.add(classId);

        // Student joins, Teacher uploads/publishes, Student submits & replaces, Teacher grades & regrades
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        uploadDocument(classId, teacher.token(), "Teacher Self Doc", "self.txt");
        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        createAndPublishQuiz(classId, teacher.token(), "Teacher Self Quiz", futureDl);
        long asgId = createAndPublishAssignment(classId, teacher.token(), "Teacher Self Asg", futureDl);

        MultiValueMap<String, Object> sub1 = new LinkedMultiValueMap<>();
        sub1.add("file", filePart("v1.pdf", MINIMAL_PDF));
        ResponseEntity<Map> subResp = multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1.token(), sub1);
        assertEquals(HttpStatus.CREATED, subResp.getStatusCode());
        long subId = ((Number) subResp.getBody().get("id")).longValue();

        MultiValueMap<String, Object> sub2 = new LinkedMultiValueMap<>();
        sub2.add("file", filePart("v2.pdf", MINIMAL_PDF));
        assertEquals(HttpStatus.OK, multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1.token(), sub2).getStatusCode());

        ResponseEntity<byte[]> dl = binaryGet("/submissions/" + subId + "/download", teacher.token());
        assertEquals(HttpStatus.OK, dl.getStatusCode());
        String fv = dl.getHeaders().getFirst("X-Submission-File-Version");
        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", asgId);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacher.token(),
                Map.of("fileVersion", fv, "score", 6, "feedback", "g1")).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacher.token(),
                Map.of("fileVersion", fv, "score", 9, "feedback", "g2")).getStatusCode());

        // PB-05 (PB-D-04): Teacher receives exact 2 events (1 ASSIGNMENT_SUBMITTED + 1 CLASS_MEMBER_JOINED),
        // 0 events for file replace and 0 self-notifications for Teacher's own Upload/Publish/Grade/Regrade.
        ResponseEntity<Map> teacherList = jsonReq(HttpMethod.GET, "/notifications?limit=20", teacher.token(), null);
        assertEquals(HttpStatus.OK, teacherList.getStatusCode());
        List<Map<String, Object>> tItems = (List<Map<String, Object>>) teacherList.getBody().get("items");
        assertEquals(2, tItems.size());
        assertEquals(2, ((Number) teacherList.getBody().get("unreadCount")).intValue());
        assertNull(teacherList.getBody().get("nextCursor"));
        assertNotNull(teacherList.getBody().get("serverTime"));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacher.id()));

        Map<String, Object> subItem = tItems.stream()
                .filter(i -> "ASSIGNMENT_SUBMITTED".equals(i.get("type"))).findFirst().orElseThrow();
        Map<String, Object> joinItem = tItems.stream()
                .filter(i -> "CLASS_MEMBER_JOINED".equals(i.get("type"))).findFirst().orElseThrow();
        long subNotiId = ((Number) subItem.get("id")).longValue();
        long joinNotiId = ((Number) joinItem.get("id")).longValue();

        // Teacher can mark-read and resolve both own targets (ASSIGNMENT & CLASS)
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + subNotiId + "/read", teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + joinNotiId + "/read", teacher.token(), null).getStatusCode());
        ResponseEntity<Map> subTarget = jsonReq(HttpMethod.GET, "/notifications/" + subNotiId + "/target", teacher.token(), null);
        assertEquals(HttpStatus.OK, subTarget.getStatusCode());
        assertEquals("ASSIGNMENT", subTarget.getBody().get("kind"));
        assertEquals(classId, ((Number) subTarget.getBody().get("classId")).longValue());
        assertEquals(asgId, ((Number) subTarget.getBody().get("resourceId")).longValue());

        ResponseEntity<Map> joinTarget = jsonReq(HttpMethod.GET, "/notifications/" + joinNotiId + "/target", teacher.token(), null);
        assertEquals(HttpStatus.OK, joinTarget.getStatusCode());
        assertEquals("CLASS", joinTarget.getBody().get("kind"));
        assertEquals(classId, ((Number) joinTarget.getBody().get("classId")).longValue());
        assertEquals(classId, ((Number) joinTarget.getBody().get("resourceId")).longValue());

        // Cross-account guards PRESERVED 100%:
        // - Teacher A cannot read/resolve S1's notifications (403); non-existing ID returns 404 generic
        // - Outsider Teacher B sees 0 notifications and gets 403 on Teacher A's notification IDs
        long s1NotiId = ((Number) listItems(s1.token()).get(0).get("id")).longValue();
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/notifications/" + s1NotiId + "/target", teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, jsonReq(HttpMethod.GET, "/notifications/999999999/target", teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.PATCH, "/notifications/" + s1NotiId + "/read", teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, jsonReq(HttpMethod.PATCH, "/notifications/999999999/read", teacher.token(), null).getStatusCode());

        assertEquals(0, listItems(otherTeacher.token()).size());
        ResponseEntity<Map> tbTarget = jsonReq(HttpMethod.GET, "/notifications/" + subNotiId + "/target", otherTeacher.token(), null);
        assertEquals(HttpStatus.FORBIDDEN, tbTarget.getStatusCode());
        assertNoForbiddenMetadata(tbTarget.getBody(), "Teacher Self Asg", "Teacher Notification Class");
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.PATCH, "/notifications/" + subNotiId + "/read", otherTeacher.token(), null).getStatusCode());

        // Deleted class masking for Teacher CLASS_MEMBER_JOINED notification: UNAVAILABLE + 404 generic + read_at preserved
        ResponseEntity<Map> clsDel = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Ephemeral Teacher Class"));
        long delClassId = ((Number) clsDel.getBody().get("id")).longValue();
        String delJoinCode = (String) clsDel.getBody().get("joinCode");
        createdClassIds.add(delClassId);
        Actor sTemp = register("t11st", Role.STUDENT);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", sTemp.token(), Map.of("joinCode", delJoinCode)).getStatusCode());
        long delJoinNotiId = ((Number) listItems(teacher.token()).stream()
                .filter(i -> "CLASS_MEMBER_JOINED".equals(i.get("type"))
                        && "Ephemeral Teacher Class".equals(i.get("className")))
                .findFirst().orElseThrow().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + delJoinNotiId + "/read", teacher.token(), null).getStatusCode());
        Instant delJoinReadAt = dbInstant("SELECT read_at FROM notification WHERE id = ?", delJoinNotiId);
        assertNotNull(delJoinReadAt);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/" + delClassId + "/leave", sTemp.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/classes/" + delClassId, teacher.token(), null).getStatusCode());

        Map<String, Object> maskedJoin = listItems(teacher.token()).stream()
                .filter(i -> ((Number) i.get("id")).longValue() == delJoinNotiId).findFirst().orElseThrow();
        assertEquals("UNAVAILABLE", maskedJoin.get("targetState"));
        assertEquals("Content unavailable", maskedJoin.get("title"));
        assertNull(maskedJoin.get("className"));
        assertNull(maskedJoin.get("target"));
        assertNoForbiddenMetadata(maskedJoin, "Ephemeral Teacher Class", sTemp.username());

        ResponseEntity<Map> delJoinTarget = jsonReq(HttpMethod.GET, "/notifications/" + delJoinNotiId + "/target", teacher.token(), null);
        assertEquals(HttpStatus.NOT_FOUND, delJoinTarget.getStatusCode());
        assertEquals(NotificationService.GENERIC_NOT_FOUND_MESSAGE, delJoinTarget.getBody().get("message"));
        assertEquals(delJoinReadAt, dbInstant("SELECT read_at FROM notification WHERE id = ?", delJoinNotiId));
    }

    // ==================== 2. TC-STAB-NOTI-10 (API): Target Resolution, Auth, Deleted, Lost Membership & No Oracle ====================

    @Test
    @SuppressWarnings("unchecked")
    void tcNoti10TargetResolutionAuthAvailableDeletedAndLostMembershipNoOracleOrDownloadBypass() {
        Actor teacher = register("t10t", Role.TEACHER);
        Actor s1 = register("t10s1", Role.STUDENT);
        Actor s2 = register("t10s2", Role.STUDENT);
        Actor s3 = register("t10s3", Role.STUDENT);

        ResponseEntity<Map> cls = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Secret Class Alpha"));
        assertEquals(HttpStatus.CREATED, cls.getStatusCode());
        long classId = ((Number) cls.getBody().get("id")).longValue();
        String joinCode = (String) cls.getBody().get("joinCode");
        createdClassIds.add(classId);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s3.token(), Map.of("joinCode", joinCode)).getStatusCode());

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long doc1Id = uploadDocument(classId, teacher.token(), "Secret Doc Alpha", "alpha.txt");
        long quiz1Id = createAndPublishQuiz(classId, teacher.token(), "Secret Quiz Alpha", futureDl);
        long asg1Id = createAndPublishAssignment(classId, teacher.token(), "Secret Asg Alpha", futureDl);
        long gradedAsgId = createAndPublishAssignment(classId, teacher.token(), "Secret Graded HW", futureDl);

        MultiValueMap<String, Object> subBody = new LinkedMultiValueMap<>();
        subBody.add("file", filePart("s1-graded.pdf", MINIMAL_PDF));
        long subId = ((Number) multipartReq(HttpMethod.POST, "/assignments/" + gradedAsgId + "/submission", s1.token(), subBody)
                .getBody().get("id")).longValue();
        String fv = binaryGet("/submissions/" + subId + "/download", teacher.token()).getHeaders().getFirst("X-Submission-File-Version");
        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", gradedAsgId);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacher.token(),
                Map.of("fileVersion", fv, "score", 7.5, "feedback", "Nice")).getStatusCode());

        List<Map<String, Object>> s1Items = listItems(s1.token());
        assertEquals(5, s1Items.size());
        long s1GradeNotiId = ((Number) s1Items.stream().filter(i -> "ASSIGNMENT_GRADED".equals(i.get("type"))).findFirst().orElseThrow().get("id")).longValue();
        long s1Doc1NotiId = ((Number) s1Items.stream().filter(i -> "DOCUMENT_UPLOADED".equals(i.get("type"))).findFirst().orElseThrow().get("id")).longValue();
        long s1Quiz1NotiId = ((Number) s1Items.stream().filter(i -> "QUIZ_PUBLISHED".equals(i.get("type"))).findFirst().orElseThrow().get("id")).longValue();
        long s1Asg1NotiId = ((Number) s1Items.stream().filter(i -> "Secret Asg Alpha".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();

        // A. Unauthenticated & logged-out token -> 401; <=0 and non-existing ID -> 404 generic; cross-account S2 -> 403 generic
        assertEquals(HttpStatus.UNAUTHORIZED, jsonReq(HttpMethod.GET, "/notifications/" + s1Doc1NotiId + "/target", null, null).getStatusCode());
        Actor loggedOut = register("t10lo", Role.STUDENT);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/auth/logout", loggedOut.token(), null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, jsonReq(HttpMethod.GET, "/notifications/" + s1Doc1NotiId + "/target", loggedOut.token(), null).getStatusCode());

        assertEquals(HttpStatus.NOT_FOUND, jsonReq(HttpMethod.GET, "/notifications/0/target", s1.token(), null).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, jsonReq(HttpMethod.GET, "/notifications/-3/target", s1.token(), null).getStatusCode());
        ResponseEntity<Map> missingResp = jsonReq(HttpMethod.GET, "/notifications/999999999/target", s1.token(), null);
        assertEquals(HttpStatus.NOT_FOUND, missingResp.getStatusCode());
        assertEquals(NotificationService.GENERIC_NOT_FOUND_MESSAGE, missingResp.getBody().get("message"));

        ResponseEntity<Map> crossResp = jsonReq(HttpMethod.GET, "/notifications/" + s1GradeNotiId + "/target", s2.token(), null);
        assertEquals(HttpStatus.FORBIDDEN, crossResp.getStatusCode());
        assertEquals(NotificationService.GENERIC_FORBIDDEN_MESSAGE, crossResp.getBody().get("message"));
        assertNoForbiddenMetadata(crossResp.getBody(), "Secret Graded HW", "Secret Class Alpha", "7.5");

        // B. Available targets -> 200 {kind, classId, resourceId} + direct endpoints succeed
        ResponseEntity<Map> docTarget = jsonReq(HttpMethod.GET, "/notifications/" + s1Doc1NotiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.OK, docTarget.getStatusCode());
        assertEquals("DOCUMENT", docTarget.getBody().get("kind"));
        assertEquals(classId, ((Number) docTarget.getBody().get("classId")).longValue());
        assertEquals(doc1Id, ((Number) docTarget.getBody().get("resourceId")).longValue());
        assertEquals(HttpStatus.OK, binaryGet("/documents/" + doc1Id + "/download", s1.token()).getStatusCode());

        ResponseEntity<Map> quizTarget = jsonReq(HttpMethod.GET, "/notifications/" + s1Quiz1NotiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.OK, quizTarget.getStatusCode());
        assertEquals("QUIZ", quizTarget.getBody().get("kind"));
        assertEquals(quiz1Id, ((Number) quizTarget.getBody().get("resourceId")).longValue());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.GET, "/quizzes/" + quiz1Id, s1.token(), null).getStatusCode());

        ResponseEntity<Map> asgTarget = jsonReq(HttpMethod.GET, "/notifications/" + s1Asg1NotiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.OK, asgTarget.getStatusCode());
        assertEquals("ASSIGNMENT", asgTarget.getBody().get("kind"));
        assertEquals(asg1Id, ((Number) asgTarget.getBody().get("resourceId")).longValue());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.GET, "/assignments/" + asg1Id, s1.token(), null).getStatusCode());

        ResponseEntity<Map> gradeTarget = jsonReq(HttpMethod.GET, "/notifications/" + s1GradeNotiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.OK, gradeTarget.getStatusCode());
        assertEquals("ASSIGNMENT", gradeTarget.getBody().get("kind"));
        assertEquals(gradedAsgId, ((Number) gradeTarget.getBody().get("resourceId")).longValue());

        // C. Deleted resources (Document, Quiz, Assignment) -> list UNAVAILABLE, /target 404 generic, download 404, PATCH /read still 200
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/documents/" + doc1Id, teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, jsonReq(HttpMethod.DELETE, "/quizzes/" + quiz1Id, teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, jsonReq(HttpMethod.DELETE, "/assignments/" + asg1Id, teacher.token(), null).getStatusCode());

        List<Map<String, Object>> s1AfterDel = listItems(s1.token());
        for (long delNotiId : List.of(s1Doc1NotiId, s1Quiz1NotiId, s1Asg1NotiId)) {
            Map<String, Object> item = s1AfterDel.stream().filter(i -> ((Number) i.get("id")).longValue() == delNotiId).findFirst().orElseThrow();
            assertEquals("UNAVAILABLE", item.get("targetState"));
            assertEquals("Content unavailable", item.get("title"));
            assertNull(item.get("className"));
            assertNull(item.get("target"));
            assertNull(item.get("scoreBefore"));
            assertNull(item.get("scoreAfter"));
            assertNoForbiddenMetadata(item, "Secret Doc Alpha", "Secret Quiz Alpha", "Secret Asg Alpha", "Secret Class Alpha");

            ResponseEntity<Map> delTargetResp = jsonReq(HttpMethod.GET, "/notifications/" + delNotiId + "/target", s1.token(), null);
            assertEquals(HttpStatus.NOT_FOUND, delTargetResp.getStatusCode());
            assertEquals(NotificationService.GENERIC_NOT_FOUND_MESSAGE, delTargetResp.getBody().get("message"));
            assertNoForbiddenMetadata(delTargetResp.getBody(), "Secret Doc Alpha", "Secret Quiz Alpha", "Secret Asg Alpha", "Secret Class Alpha");
        }
        assertEquals(HttpStatus.NOT_FOUND, binaryGet("/documents/" + doc1Id + "/download", s1.token()).getStatusCode());

        // Marking a deleted-target notification read succeeds and persists across subsequent 404 /target call
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + s1Doc1NotiId + "/read", s1.token(), null).getStatusCode());
        Instant s1DocReadAt = dbInstant("SELECT read_at FROM notification WHERE id = ?", s1Doc1NotiId);
        assertNotNull(s1DocReadAt);
        assertEquals(HttpStatus.NOT_FOUND, jsonReq(HttpMethod.GET, "/notifications/" + s1Doc1NotiId + "/target", s1.token(), null).getStatusCode());
        assertEquals(s1DocReadAt, dbInstant("SELECT read_at FROM notification WHERE id = ?", s1Doc1NotiId));

        // D. Lost membership (S2 self-leaves; S3 removed by Teacher) -> list UNAVAILABLE, /target 403 generic (NO oracle even after doc deletion!), direct download/quiz 403, read_at preserved
        long doc2Id = uploadDocument(classId, teacher.token(), "Secret Doc Beta", "beta.txt");
        long quiz2Id = createAndPublishQuiz(classId, teacher.token(), "Secret Quiz Beta", futureDl);

        List<Map<String, Object>> s2BeforeLeave = listItems(s2.token());
        long s2Doc2NotiId = ((Number) s2BeforeLeave.stream().filter(i -> "Secret Doc Beta".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();
        long s2Quiz2NotiId = ((Number) s2BeforeLeave.stream().filter(i -> "Secret Quiz Beta".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + s2Doc2NotiId + "/read", s2.token(), null).getStatusCode());
        Instant s2Doc2ReadAt = dbInstant("SELECT read_at FROM notification WHERE id = ?", s2Doc2NotiId);
        assertNotNull(s2Doc2ReadAt);

        List<Map<String, Object>> s3BeforeRemove = listItems(s3.token());
        long s3Doc2NotiId = ((Number) s3BeforeRemove.stream().filter(i -> "Secret Doc Beta".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/" + classId + "/leave", s2.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/classes/" + classId + "/members/" + s3.id(), teacher.token(), null).getStatusCode());

        for (Actor removed : List.of(s2, s3)) {
            for (Map<String, Object> item : listItems(removed.token())) {
                assertEquals("UNAVAILABLE", item.get("targetState"));
                assertEquals("Content unavailable", item.get("title"));
                assertNull(item.get("className"));
                assertNull(item.get("target"));
                assertNoForbiddenMetadata(item, "Secret Doc Beta", "Secret Quiz Beta", "Secret Class Alpha");
            }
        }
        // S2 & S3 both get 403 generic on /target and 403 on direct download/detail (no bypass)
        ResponseEntity<Map> s2DocTarget = jsonReq(HttpMethod.GET, "/notifications/" + s2Doc2NotiId + "/target", s2.token(), null);
        assertEquals(HttpStatus.FORBIDDEN, s2DocTarget.getStatusCode());
        assertEquals(NotificationService.GENERIC_FORBIDDEN_MESSAGE, s2DocTarget.getBody().get("message"));
        assertNoForbiddenMetadata(s2DocTarget.getBody(), "Secret Doc Beta", "Secret Class Alpha");

        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/notifications/" + s2Quiz2NotiId + "/target", s2.token(), null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/notifications/" + s3Doc2NotiId + "/target", s3.token(), null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, binaryGet("/documents/" + doc2Id + "/download", s2.token()).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, binaryGet("/documents/" + doc2Id + "/download", s3.token()).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/quizzes/" + quiz2Id, s2.token(), null).getStatusCode());

        // NO RESOURCE-EXISTENCE ORACLE: delete doc2 while S2 & S3 are non-members -> /target MUST STILL return 403 (not 404)!
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/documents/" + doc2Id, teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/notifications/" + s2Doc2NotiId + "/target", s2.token(), null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.GET, "/notifications/" + s3Doc2NotiId + "/target", s3.token(), null).getStatusCode());

        // read_at on s2Doc2NotiId was never rolled back; S2 can still mark s2Quiz2NotiId read
        assertEquals(s2Doc2ReadAt, dbInstant("SELECT read_at FROM notification WHERE id = ?", s2Doc2NotiId));
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + s2Quiz2NotiId + "/read", s2.token(), null).getStatusCode());

        // E. Quiz EligibilityPolicy violation -> list UNAVAILABLE & /target 403 generic
        long s1Quiz2NotiId = ((Number) listItems(s1.token()).stream()
                .filter(i -> "Secret Quiz Beta".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();
        // Move quiz2 deadline earlier than s1's joined_at in isolated test schema to verify live EligibilityPolicy guard
        jdbc.update("UPDATE quiz SET deadline = (SELECT joined_at - interval '10 seconds' FROM class_member WHERE class_id = ? AND student_id = ?) WHERE id = ?",
                classId, s1.id(), quiz2Id);
        Map<String, Object> ineligItem = listItems(s1.token()).stream()
                .filter(i -> ((Number) i.get("id")).longValue() == s1Quiz2NotiId).findFirst().orElseThrow();
        assertEquals("UNAVAILABLE", ineligItem.get("targetState"));
        assertEquals("Content unavailable", ineligItem.get("title"));
        ResponseEntity<Map> ineligTarget = jsonReq(HttpMethod.GET, "/notifications/" + s1Quiz2NotiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.FORBIDDEN, ineligTarget.getStatusCode());
        assertEquals(NotificationService.GENERIC_FORBIDDEN_MESSAGE, ineligTarget.getBody().get("message"));

        // F. Deleted class (ON DELETE SET NULL sets notification_event.class_id = NULL) -> list UNAVAILABLE & /target 404 generic
        ResponseEntity<Map> clsB = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Ephemeral Class B"));
        assertEquals(HttpStatus.CREATED, clsB.getStatusCode());
        long classBId = ((Number) clsB.getBody().get("id")).longValue();
        String codeB = (String) clsB.getBody().get("joinCode");
        createdClassIds.add(classBId);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", codeB)).getStatusCode());
        long docBId = uploadDocument(classBId, teacher.token(), "Ephemeral Doc B", "eph.txt");
        long s2DocBNotiId = ((Number) listItems(s2.token()).stream()
                .filter(i -> "Ephemeral Doc B".equals(i.get("title"))).findFirst().orElseThrow().get("id")).longValue();

        // Remove docB, S2 leaves classB, Teacher deletes now-empty classB -> notification_event.class_id becomes NULL
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/documents/" + docBId, teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/" + classBId + "/leave", s2.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.DELETE, "/classes/" + classBId, teacher.token(), null).getStatusCode());

        assertNull(jdbc.queryForObject(
                "SELECT e.class_id FROM notification_event e JOIN notification n ON n.event_id = e.id WHERE n.id = ?",
                Long.class, s2DocBNotiId));
        ResponseEntity<Map> deletedClassTarget = jsonReq(HttpMethod.GET, "/notifications/" + s2DocBNotiId + "/target", s2.token(), null);
        assertEquals(HttpStatus.NOT_FOUND, deletedClassTarget.getStatusCode());
        assertEquals(NotificationService.GENERIC_NOT_FOUND_MESSAGE, deletedClassTarget.getBody().get("message"));
    }
}
