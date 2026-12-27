package com.learnclass.notification;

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
 * PB-05.03 (GATE-PB-05-03, AC-PB-NOTI-02, TC-PB-14 API layer):
 * Production PostgreSQL integration tests for PATCH /api/v1/notifications/read-all:
 * - 401 when unauthenticated or logged out
 * - Updates ONLY unread notifications of currentUser (Student & Teacher)
 * - Preserves existing read_at timestamp to microsecond precision
 * - Ignores forged recipientId / readAt in request body
 * - Leaves other accounts untouched; new notifications emitted after read-all stay unread
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NotificationMarkAllReadIntegrationTest {

    private static final String SCHEMA = "pb05_03_ra_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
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

    private Actor register(String prefix, Role role, String displayName) {
        String uname = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        auth.register(new RegisterRequest(uname, "ReadAllPass123", "ReadAllPass123", displayName, role.name()));
        String token = auth.login(new LoginRequest(uname, "ReadAllPass123")).accessToken();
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

    private ByteArrayResource filePart(String filename, byte[] bytes) {
        return new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> listPayload(String token) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.GET, "/notifications?limit=100", token, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        return resp.getBody();
    }

    private Instant dbInstant(String sql, Object... args) {
        OffsetDateTime odt = jdbc.queryForObject(sql, (rs, rowNum) -> rs.getObject(1, OffsetDateTime.class), args);
        return odt == null ? null : odt.toInstant().truncatedTo(ChronoUnit.MICROS);
    }

    private Map<String, Object> createClass(String teacherToken, String name) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.POST, "/classes", teacherToken, Map.of("name", name));
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        long cid = ((Number) resp.getBody().get("id")).longValue();
        createdClassIds.add(cid);
        return resp.getBody();
    }

    private void uploadDoc(long classId, String teacherToken, String title, String filename) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", title);
        body.add("file", filePart(filename, ("content-" + title).getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, body).getStatusCode());
    }

    @Test
    void unauthenticatedAndLoggedOutToken_return401() {
        assertEquals(HttpStatus.UNAUTHORIZED, jsonReq(HttpMethod.PATCH, "/notifications/read-all", null, null).getStatusCode());

        Actor student = register("ra1s", Role.STUDENT, "Logged Out Student");
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/auth/logout", student.token(), null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, jsonReq(HttpMethod.PATCH, "/notifications/read-all", student.token(), null).getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void studentMarkAllRead_preservesOldReadAt_isolatesS2_ignoresForgedBody_andKeepsNewUnread() throws Exception {
        Actor teacher = register("ra2t", Role.TEACHER, "Teacher ReadAll");
        Actor s1 = register("ra2s1", Role.STUDENT, "Student One");
        Actor s2 = register("ra2s2", Role.STUDENT, "Student Two");

        Map<String, Object> cls = createClass(teacher.token(), "ReadAll Class");
        long classId = ((Number) cls.get("id")).longValue();
        String joinCode = (String) cls.get("joinCode");

        // S1 joins first and gets Doc 1 & Doc 2; then S2 joins and both S1 & S2 get Doc 3 & Doc 4
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        uploadDoc(classId, teacher.token(), "Doc 1", "d1.txt");
        uploadDoc(classId, teacher.token(), "Doc 2", "d2.txt");

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", joinCode)).getStatusCode());
        uploadDoc(classId, teacher.token(), "Doc 3", "d3.txt");
        uploadDoc(classId, teacher.token(), "Doc 4", "d4.txt");

        List<Map<String, Object>> s1Before = (List<Map<String, Object>>) listPayload(s1.token()).get("items");
        assertEquals(4, s1Before.size());
        long alreadyReadId = ((Number) s1Before.get(3).get("id")).longValue();

        // Mark 1 item read first -> capture exact microsecond read_at = T0
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + alreadyReadId + "/read", s1.token(), null).getStatusCode());
        Instant originalReadAtT0 = dbInstant("SELECT read_at FROM notification WHERE id = ?", alreadyReadId);
        assertNotNull(originalReadAtT0);
        assertEquals(3, ((Number) listPayload(s1.token()).get("unreadCount")).intValue());
        assertEquals(2, ((Number) listPayload(s2.token()).get("unreadCount")).intValue());

        Thread.sleep(30);

        // S1 calls PATCH /notifications/read-all with forged recipientId=s2 & forged readAt=2020
        ResponseEntity<Map> readAllResp = jsonReq(
                HttpMethod.PATCH,
                "/notifications/read-all",
                s1.token(),
                Map.of("recipientId", s2.id(), "readAt", "2020-01-01T00:00:00Z")
        );
        assertEquals(HttpStatus.OK, readAllResp.getStatusCode());
        assertEquals(3, ((Number) readAllResp.getBody().get("updatedCount")).intValue());
        assertEquals(0, ((Number) readAllResp.getBody().get("unreadCount")).intValue());
        Instant serverTime = Instant.parse((String) readAllResp.getBody().get("serverTime"));
        assertTrue(serverTime.isAfter(originalReadAtT0));

        // Previously read notification keeps exact T0 to microsecond; other 3 got fresh server read_at > T0
        assertEquals(originalReadAtT0, dbInstant("SELECT read_at FROM notification WHERE id = ?", alreadyReadId));
        for (int i = 0; i < 3; i++) {
            long newlyReadId = ((Number) s1Before.get(i).get("id")).longValue();
            Instant newReadAt = dbInstant("SELECT read_at FROM notification WHERE id = ?", newlyReadId);
            assertNotNull(newReadAt);
            assertTrue(newReadAt.isAfter(originalReadAtT0), "Newly marked items must use current PostgreSQL clock_timestamp()");
        }
        assertEquals(0, ((Number) listPayload(s1.token()).get("unreadCount")).intValue());

        // S2's 2 notifications remain completely untouched (read_at IS NULL)
        assertEquals(2, ((Number) listPayload(s2.token()).get("unreadCount")).intValue());
        assertEquals(2, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification WHERE recipient_id = ? AND read_at IS NULL",
                Integer.class, s2.id()));

        // Idempotent second call returns updatedCount=0, unreadCount=0
        ResponseEntity<Map> repeatResp = jsonReq(HttpMethod.PATCH, "/notifications/read-all", s1.token(), null);
        assertEquals(HttpStatus.OK, repeatResp.getStatusCode());
        assertEquals(0, ((Number) repeatResp.getBody().get("updatedCount")).intValue());
        assertEquals(0, ((Number) repeatResp.getBody().get("unreadCount")).intValue());

        // A new notification emitted AFTER read-all must start unread
        uploadDoc(classId, teacher.token(), "Doc 5 After ReadAll", "d5.txt");
        Map<String, Object> s1AfterNew = listPayload(s1.token());
        assertEquals(1, ((Number) s1AfterNew.get("unreadCount")).intValue());
        List<Map<String, Object>> s1AfterItems = (List<Map<String, Object>>) s1AfterNew.get("items");
        assertEquals("Doc 5 After ReadAll", s1AfterItems.get(0).get("title"));
        assertEquals(Boolean.FALSE, s1AfterItems.get(0).get("read"));
        assertNull(s1AfterItems.get(0).get("readAt"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void teacherMarkAllRead_updatesOnlyOwnTeacherNotificationsAndPreservesOldReadAt() throws Exception {
        Actor teacherA = register("ra3ta", Role.TEACHER, "Teacher A");
        Actor teacherB = register("ra3tb", Role.TEACHER, "Teacher B");
        Actor s1 = register("ra3s1", Role.STUDENT, "Student A1");
        Actor s2 = register("ra3s2", Role.STUDENT, "Student A2");
        Actor s3 = register("ra3s3", Role.STUDENT, "Student B1");

        Map<String, Object> clsA = createClass(teacherA.token(), "Class A");
        long classAId = ((Number) clsA.get("id")).longValue();
        String codeA = (String) clsA.get("joinCode");

        Map<String, Object> clsB = createClass(teacherB.token(), "Class B");
        String codeB = (String) clsB.get("joinCode");

        // Publish Assignment in Class A, then S1 & S2 join and S1 submits -> Teacher A gets 3 notifications; S3 joins Class B -> Teacher B gets 1
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", codeA)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", codeA)).getStatusCode());

        MultiValueMap<String, Object> asgBody = new LinkedMultiValueMap<>();
        asgBody.add("title", "HW Teacher ReadAll");
        asgBody.add("instructions", "Submit PDF");
        asgBody.add("deadline", Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS).toString());
        long asgId = ((Number) multipartReq(HttpMethod.POST, "/classes/" + classAId + "/assignments", teacherA.token(), asgBody)
                .getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherA.token(), null).getStatusCode());

        MultiValueMap<String, Object> subBody = new LinkedMultiValueMap<>();
        subBody.add("file", filePart("s1.pdf", MINIMAL_PDF));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1.token(), subBody).getStatusCode());

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s3.token(), Map.of("joinCode", codeB)).getStatusCode());

        List<Map<String, Object>> taBefore = (List<Map<String, Object>>) listPayload(teacherA.token()).get("items");
        assertEquals(3, taBefore.size());
        long firstTeacherNotiId = ((Number) taBefore.get(2).get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PATCH, "/notifications/" + firstTeacherNotiId + "/read", teacherA.token(), null).getStatusCode());
        Instant teacherT0 = dbInstant("SELECT read_at FROM notification WHERE id = ?", firstTeacherNotiId);
        assertNotNull(teacherT0);

        Thread.sleep(30);

        ResponseEntity<Map> taReadAll = jsonReq(
                HttpMethod.PATCH,
                "/notifications/read-all",
                teacherA.token(),
                Map.of("recipientId", teacherB.id(), "readAt", "2020-01-01T00:00:00Z")
        );
        assertEquals(HttpStatus.OK, taReadAll.getStatusCode());
        assertEquals(2, ((Number) taReadAll.getBody().get("updatedCount")).intValue());
        assertEquals(0, ((Number) taReadAll.getBody().get("unreadCount")).intValue());
        assertEquals(teacherT0, dbInstant("SELECT read_at FROM notification WHERE id = ?", firstTeacherNotiId));

        // Teacher B & Student S1 notifications are completely untouched
        assertEquals(1, ((Number) listPayload(teacherB.token()).get("unreadCount")).intValue());
        assertEquals(1, ((Number) listPayload(s1.token()).get("unreadCount")).intValue());
    }
}
