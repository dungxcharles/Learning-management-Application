package com.learnclass.notification;

import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.SubmissionRepository;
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
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataAccessResourceFailureException;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;

/**
 * PB-05.01 (GATE-PB-05-01, AC-PB-NOTI-01, TC-PB-13 producer layer):
 * Production PostgreSQL integration tests for Teacher notification producers:
 * - Pre-cutoff silence & zero backfill upon activation
 * - CLASS_MEMBER_JOINED on first join (0 on idempotent re-join; 2 students -> 2 distinct events)
 * - ASSIGNMENT_SUBMITTED on first submission (0 on file replace; 2 students -> 2 distinct events)
 * - Zero self-notifications for Teacher actions & isolation from outsider Teacher B
 * - Fault-injection atomic rollback for both join and submit (0 orphan rows / files)
 * - Concurrent join + submit + upload + publish deadlock-free lock order
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TeacherNotificationIntegrationTest {

    private static final String SCHEMA = "pb05_01_tn_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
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
    @Autowired AssignmentRepository assignments;
    @Autowired SubmissionRepository submissions;
    @Autowired FileStorageService storage;
    @Autowired JdbcTemplate jdbc;
    @SpyBean NotificationEventStore eventStore;

    private final List<Long> createdClassIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    @BeforeEach
    void setup() {
        reset(eventStore);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void cleanup() {
        reset(eventStore);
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

    private record Actor(Long id, String username, String displayName, String token) {}

    private Actor register(String prefix, Role role, String displayName) {
        String uname = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        auth.register(new RegisterRequest(uname, "NotiPass123", "NotiPass123", displayName, role.name()));
        String token = auth.login(new LoginRequest(uname, "NotiPass123")).accessToken();
        Long id = users.findByUsername(uname).orElseThrow().getId();
        createdUserIds.add(id);
        return new Actor(id, uname, displayName, token);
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

    private Map<String, Object> createClass(String teacherToken, String name) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.POST, "/classes", teacherToken, Map.of("name", name, "description", "PB-05 test class"));
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        long cid = ((Number) resp.getBody().get("id")).longValue();
        createdClassIds.add(cid);
        return resp.getBody();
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

    private ResponseEntity<Map> submitPdf(long asgId, String studentToken, String filename) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", filePart(filename, MINIMAL_PDF));
        return multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", studentToken, body);
    }

    // ==================== 1. Pre-cutoff silence & zero backfill ====================

    @Test
    @Order(1)
    void preCutoffJoinAndSubmitEmitZeroAndActivatingCutoffNeverBackfills() {
        // Order(1) guarantees notification_state.activated_at IS NULL in this isolated schema
        assertNull(jdbc.queryForObject("SELECT activated_at FROM notification_state WHERE id = 1", Object.class));

        Actor teacherA = register("tn1t", Role.TEACHER, "Teacher A");
        Actor s1 = register("tn1s1", Role.STUDENT, "Student One");
        Actor s2 = register("tn1s2", Role.STUDENT, "Student Two");

        Map<String, Object> cls = createClass(teacherA.token(), "Pre-Cutoff Class");
        long classId = ((Number) cls.get("id")).longValue();
        String joinCode = (String) cls.get("joinCode");

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long asgId = createAndPublishAssignment(classId, teacherA.token(), "Pre-Cutoff HW", futureDl);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.CREATED, submitPdf(asgId, s2.token(), "pre.pdf").getStatusCode());

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification", Integer.class));

        // Activate cutoff once -> MUST NOT backfill pre-cutoff join/submit events
        assertEquals(1, jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL"));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));
    }

    // ==================== 2. Post-cutoff exact events, dedup, distinct students & zero self-notify ====================

    @Test
    @Order(2)
    void postCutoffJoinAndFirstSubmitEmitExactEvents_repeatAndReplaceAndTeacherActionsEmitZero() {
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        Actor teacherA = register("tn2ta", Role.TEACHER, "Teacher Alpha");
        Actor teacherB = register("tn2tb", Role.TEACHER, "Teacher Beta");
        Actor s1 = register("tn2s1", Role.STUDENT, "Alice Student");
        Actor s2 = register("tn2s2", Role.STUDENT, "Bob Student");
        Actor s3 = register("tn2s3", Role.STUDENT, "Charlie Student");

        Map<String, Object> cls = createClass(teacherA.token(), "PB05 Class A");
        long classId = ((Number) cls.get("id")).longValue();
        String joinCode = (String) cls.get("joinCode");

        // S1 joins once -> 1 CLASS_MEMBER_JOINED; S1 re-joins idempotently -> still 1
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        // S2 and S3 join -> distinct ClassMember IDs -> 3 total CLASS_MEMBER_JOINED for teacherA
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s3.token(), Map.of("joinCode", joinCode)).getStatusCode());

        assertEquals(3, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event e JOIN notification n ON n.event_id = e.id "
                        + "WHERE n.recipient_id = ? AND e.type = 'CLASS_MEMBER_JOINED'",
                Integer.class, teacherA.id()));

        // Verify exact contract fields on S1's join event
        Long s1MemberId = members.findByClassIdAndStudentId(classId, s1.id()).orElseThrow().getId();
        Map<String, Object> joinRow = jdbc.queryForMap(
                "SELECT source_type, source_id, event_family, source_version, type, class_id, actor_id, "
                        + "target_type, target_id, title, score_before, score_after "
                        + "FROM notification_event WHERE source_type = 'CLASS_MEMBER' AND source_id = ?",
                s1MemberId);
        assertEquals("CLASS_MEMBER", joinRow.get("source_type"));
        assertEquals(s1MemberId, ((Number) joinRow.get("source_id")).longValue());
        assertEquals("JOINED", joinRow.get("event_family"));
        assertEquals(1L, ((Number) joinRow.get("source_version")).longValue());
        assertEquals("CLASS_MEMBER_JOINED", joinRow.get("type"));
        assertEquals(classId, ((Number) joinRow.get("class_id")).longValue());
        assertEquals(s1.id(), ((Number) joinRow.get("actor_id")).longValue());
        assertEquals("CLASS", joinRow.get("target_type"));
        assertEquals(classId, ((Number) joinRow.get("target_id")).longValue());
        assertEquals("Alice Student", joinRow.get("title"));
        assertNull(joinRow.get("score_before"));
        assertNull(joinRow.get("score_after"));

        // Teacher A uploads a Document and publishes an Assignment -> 0 self-notifications for Teacher A
        MultiValueMap<String, Object> docBody = new LinkedMultiValueMap<>();
        docBody.add("title", "Teacher Syllabus");
        docBody.add("file", filePart("syllabus.txt", "syllabus".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherA.token(), docBody).getStatusCode());

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long asgId = createAndPublishAssignment(classId, teacherA.token(), "Lab Report 1", futureDl);
        assertEquals(3, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));

        // S2 submits first time (201) -> 1 ASSIGNMENT_SUBMITTED; replaces file (200) -> still 1
        ResponseEntity<Map> subS2First = submitPdf(asgId, s2.token(), "bob-v1.pdf");
        assertEquals(HttpStatus.CREATED, subS2First.getStatusCode());
        long subS2Id = ((Number) subS2First.getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, submitPdf(asgId, s2.token(), "bob-v2.pdf").getStatusCode());

        // S1 submits first time (201) -> 2nd distinct ASSIGNMENT_SUBMITTED (different submission.id)
        ResponseEntity<Map> subS1First = submitPdf(asgId, s1.token(), "alice-v1.pdf");
        assertEquals(HttpStatus.CREATED, subS1First.getStatusCode());

        assertEquals(2, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event e JOIN notification n ON n.event_id = e.id "
                        + "WHERE n.recipient_id = ? AND e.type = 'ASSIGNMENT_SUBMITTED'",
                Integer.class, teacherA.id()));

        // Verify exact contract fields on S2's submit event
        Map<String, Object> subRow = jdbc.queryForMap(
                "SELECT source_type, source_id, event_family, source_version, type, class_id, actor_id, "
                        + "target_type, target_id, title, score_before, score_after "
                        + "FROM notification_event WHERE source_type = 'SUBMISSION' AND source_id = ? AND event_family = 'SUBMITTED'",
                subS2Id);
        assertEquals("SUBMISSION", subRow.get("source_type"));
        assertEquals(subS2Id, ((Number) subRow.get("source_id")).longValue());
        assertEquals("SUBMITTED", subRow.get("event_family"));
        assertEquals(1L, ((Number) subRow.get("source_version")).longValue());
        assertEquals("ASSIGNMENT_SUBMITTED", subRow.get("type"));
        assertEquals(classId, ((Number) subRow.get("class_id")).longValue());
        assertEquals(s2.id(), ((Number) subRow.get("actor_id")).longValue());
        assertEquals("ASSIGNMENT", subRow.get("target_type"));
        assertEquals(asgId, ((Number) subRow.get("target_id")).longValue());
        assertEquals("Lab Report 1", subRow.get("title"));
        assertNull(subRow.get("score_before"));
        assertNull(subRow.get("score_after"));

        // Teacher A grades S2 -> 0 extra notifications for Teacher A; Teacher B has 0 notifications total
        HttpHeaders dlHeaders = new HttpHeaders();
        dlHeaders.setBearerAuth(teacherA.token());
        ResponseEntity<byte[]> dl = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + subS2Id + "/download",
                HttpMethod.GET, new HttpEntity<>(dlHeaders), byte[].class);
        String fv = dl.getHeaders().getFirst("X-Submission-File-Version");
        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", asgId);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subS2Id + "/grade", teacherA.token(),
                Map.of("fileVersion", fv, "score", 8.5, "feedback", "Well done")).getStatusCode());

        assertEquals(5, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherB.id()));
    }

    // ==================== 3. Fault-injection atomic rollback for join & submit ====================

    @Test
    @Order(3)
    void faultInjectionRollbackOnJoinAndSubmitLeavesZeroOrphanRowsAndAllowsCleanRetry() {
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        Actor teacherA = register("tn3ta", Role.TEACHER, "Teacher Rollback");
        Actor sJoin = register("tn3sj", Role.STUDENT, "Student Join Fault");
        Actor sSub = register("tn3ss", Role.STUDENT, "Student Submit Fault");

        Map<String, Object> cls = createClass(teacherA.token(), "Rollback Class");
        long classId = ((Number) cls.get("id")).longValue();
        String joinCode = (String) cls.get("joinCode");

        // Pre-enroll sSub cleanly before injecting fault
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", sSub.token(), Map.of("joinCode", joinCode)).getStatusCode());
        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long asgId = createAndPublishAssignment(classId, teacherA.token(), "Rollback Assignment", futureDl);

        int teacherNotiBefore = jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id());
        assertEquals(1, teacherNotiBefore); // sSub join

        // 3a. Fault late inside join transaction -> ClassMember + event + notification ALL roll back
        doAnswer(inv -> {
            inv.callRealMethod();
            throw new DataAccessResourceFailureException("PB-05 join rollback fault");
        }).when(eventStore).insertRecipientsIfAbsent(any(), any(), any());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                jsonReq(HttpMethod.POST, "/classes/join", sJoin.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertFalse(members.existsByClassIdAndStudentId(classId, sJoin.id()), "Join membership must roll back");
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE actor_id = ? AND type = 'CLASS_MEMBER_JOINED'",
                Integer.class, sJoin.id()));
        assertEquals(teacherNotiBefore,
                jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));

        // 3b. Fault late inside submit transaction -> Submission + event + notification ALL roll back
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, submitPdf(asgId, sSub.token(), "rolled-back.pdf").getStatusCode());
        assertTrue(submissions.findByAssignmentIdAndStudentId(asgId, sSub.id()).isEmpty(), "Submission must roll back");
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE actor_id = ? AND type = 'ASSIGNMENT_SUBMITTED'",
                Integer.class, sSub.id()));
        assertEquals(teacherNotiBefore,
                jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));

        // 3c. Clear fault -> both retry cleanly and emit exact 1 event each
        reset(eventStore);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", sJoin.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.CREATED, submitPdf(asgId, sSub.token(), "retry-ok.pdf").getStatusCode());
        assertEquals(teacherNotiBefore + 2,
                jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherA.id()));
    }

    // ==================== 4. Lock-order concurrency (join + submit + upload + publish) ====================

    @Test
    @Order(4)
    void concurrentJoinSubmitUploadAndPublishAreDeadlockFree() throws Exception {
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        Actor teacherA = register("tn4ta", Role.TEACHER, "Teacher Concurrent");
        Map<String, Object> cls = createClass(teacherA.token(), "Concurrent Class");
        long classId = ((Number) cls.get("id")).longValue();
        String joinCode = (String) cls.get("joinCode");

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long mainAsgId = createAndPublishAssignment(classId, teacherA.token(), "Main Concurrent HW", futureDl);

        int rounds = 4;
        List<Actor> submitters = new ArrayList<>();
        for (int i = 0; i < rounds; i++) {
            Actor subStu = register("tn4sub" + i, Role.STUDENT, "Submitter " + i);
            assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", subStu.token(), Map.of("joinCode", joinCode)).getStatusCode());
            submitters.add(subStu);
        }

        for (int r = 0; r < rounds; r++) {
            Actor joiner = register("tn4jn" + r, Role.STUDENT, "Joiner " + r);
            Actor submitter = submitters.get(r);
            int roundNum = r;

            // Draft another assignment to publish concurrently with join + submit + doc upload
            MultiValueMap<String, Object> draftBody = new LinkedMultiValueMap<>();
            draftBody.add("title", "Race Publish HW " + roundNum);
            draftBody.add("instructions", "Instructions");
            draftBody.add("deadline", futureDl.toString());
            long draftAsgId = ((Number) multipartReq(HttpMethod.POST, "/classes/" + classId + "/assignments", teacherA.token(), draftBody)
                    .getBody().get("id")).longValue();

            ExecutorService pool = Executors.newFixedThreadPool(4);
            CountDownLatch ready = new CountDownLatch(4);
            CountDownLatch go = new CountDownLatch(1);
            try {
                List<Callable<Integer>> tasks = List.of(
                        () -> {
                            ready.countDown();
                            assertTrue(go.await(10, TimeUnit.SECONDS));
                            return jsonReq(HttpMethod.POST, "/classes/join", joiner.token(), Map.of("joinCode", joinCode))
                                    .getStatusCode().value();
                        },
                        () -> {
                            ready.countDown();
                            assertTrue(go.await(10, TimeUnit.SECONDS));
                            return submitPdf(mainAsgId, submitter.token(), "concurrent-" + roundNum + ".pdf")
                                    .getStatusCode().value();
                        },
                        () -> {
                            ready.countDown();
                            assertTrue(go.await(10, TimeUnit.SECONDS));
                            MultiValueMap<String, Object> doc = new LinkedMultiValueMap<>();
                            doc.add("title", "Concurrent Doc " + roundNum);
                            doc.add("file", filePart("doc-" + roundNum + ".txt", ("doc" + roundNum).getBytes(StandardCharsets.UTF_8)));
                            return multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherA.token(), doc)
                                    .getStatusCode().value();
                        },
                        () -> {
                            ready.countDown();
                            assertTrue(go.await(10, TimeUnit.SECONDS));
                            return jsonReq(HttpMethod.POST, "/assignments/" + draftAsgId + "/publish", teacherA.token(), null)
                                    .getStatusCode().value();
                        }
                );
                List<Future<Integer>> futures = tasks.stream().map(pool::submit).toList();
                assertTrue(ready.await(10, TimeUnit.SECONDS));
                go.countDown();

                assertEquals(200, futures.get(0).get(20, TimeUnit.SECONDS), "Join must succeed without deadlock");
                assertEquals(201, futures.get(1).get(20, TimeUnit.SECONDS), "Submit must succeed without deadlock");
                assertEquals(201, futures.get(2).get(20, TimeUnit.SECONDS), "Upload must succeed without deadlock");
                assertEquals(200, futures.get(3).get(20, TimeUnit.SECONDS), "Publish must succeed without deadlock");
            } finally {
                pool.shutdownNow();
            }
        }

        // Exact counts: 4 initial submitters + 4 concurrent joiners = 8 CLASS_MEMBER_JOINED; 4 ASSIGNMENT_SUBMITTED
        assertEquals(rounds * 2, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event e JOIN notification n ON n.event_id = e.id "
                        + "WHERE n.recipient_id = ? AND e.type = 'CLASS_MEMBER_JOINED'",
                Integer.class, teacherA.id()));
        assertEquals(rounds, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event e JOIN notification n ON n.event_id = e.id "
                        + "WHERE n.recipient_id = ? AND e.type = 'ASSIGNMENT_SUBMITTED'",
                Integer.class, teacherA.id()));
    }
}
