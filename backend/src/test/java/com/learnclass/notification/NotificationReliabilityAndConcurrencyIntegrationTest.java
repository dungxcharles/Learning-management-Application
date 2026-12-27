package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.Submission;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.document.Document;
import com.learnclass.document.DocumentRepository;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizRepository;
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
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

/**
 * STAB-10.03 (GATE-STAB-10-03): production-path PostgreSQL integration tests covering
 * TC-STAB-NOTI-05 and TC-STAB-DATA-02:
 * <ul>
 *   <li>Atomic fault-injection rollback on Document upload (with disk cleanup), Quiz Publish,
 *       Assignment Publish, and Assignment Grading (failure on event write AND post-write pre-commit).</li>
 *   <li>Idempotent replay & concurrent calls on an already-committed business identity:
 *       single event, preserved occurred_at & read_at, and zero backfill of newly joined students.</li>
 *   <li>Concurrent Publish race returning 200/409 with a single event and exact published_at == occurred_at.</li>
 *   <li>Independent events never merged by identical filename, title, or repeated score (null->8->5->8).</li>
 *   <li>Real lock-order concurrency (class -> resource -> submission/membership) across
 *       join/leave vs upload/publish with zero deadlocks, zero 500s, and linearized snapshots.</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NotificationReliabilityAndConcurrencyIntegrationTest {

    private static final String SCHEMA = "stab10_03_it_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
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
    @Value("${app.storage.dir}") String storageDir;

    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired DocumentRepository documents;
    @Autowired QuizRepository quizzes;
    @Autowired AssignmentRepository assignments;
    @Autowired SubmissionRepository submissions;
    @Autowired FileStorageService storage;
    @Autowired NotificationProducer notificationProducer;
    @Autowired TransactionTemplate txTemplate;
    @Autowired JdbcTemplate jdbc;

    @SpyBean NotificationEventStore eventStore;

    private final List<Long> createdClassIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    private Long teacherId, s1Id, s2Id, classId;
    private String teacherToken, s1Token, s2Token, joinCode;

    @BeforeEach
    void setup() {
        reset(eventStore);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        teacherToken = register("p3t" + nonce, Role.TEACHER);
        s1Token = register("p3s1" + nonce, Role.STUDENT);
        s2Token = register("p3s2" + nonce, Role.STUDENT);

        teacherId = users.findByUsername("p3t" + nonce).orElseThrow().getId();
        s1Id = users.findByUsername("p3s1" + nonce).orElseThrow().getId();
        s2Id = users.findByUsername("p3s2" + nonce).orElseThrow().getId();
        createdUserIds.addAll(List.of(teacherId, s1Id, s2Id));

        joinCode = ("C" + nonce.substring(0, 5)).toUpperCase();
        classId = classes.saveAndFlush(new Clazz("Reliability Class", "STAB-10.03", joinCode, teacherId)).getId();
        createdClassIds.add(classId);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1Token, Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2Token, Map.of("joinCode", joinCode)).getStatusCode());
    }

    @AfterEach
    void cleanup() {
        reset(eventStore);
        List<String> filePaths = new ArrayList<>();
        for (Long cid : createdClassIds) {
            filePaths.addAll(jdbc.queryForList("SELECT stored_file_path FROM document WHERE class_id = ?", String.class, cid));
            filePaths.addAll(jdbc.queryForList(
                    "SELECT stored_file_path FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id = ?)",
                    String.class, cid));
        }
        if (!createdUserIds.isEmpty()) {
            String placeholders = String.join(",", createdUserIds.stream().map(id -> "?").toList());
            Object[] uids = createdUserIds.toArray();
            jdbc.update("DELETE FROM notification WHERE recipient_id IN (" + placeholders + ")", uids);
            jdbc.update("DELETE FROM notification_event WHERE actor_id IN (" + placeholders + ")", uids);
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
        filePaths.forEach(storage::delete);
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "RelPass123", "RelPass123", "User " + username, role.name()));
        return auth.login(new LoginRequest(username, "RelPass123")).accessToken();
    }

    private String registerTrackedStudent(String prefix) {
        String uname = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        String token = register(uname, Role.STUDENT);
        createdUserIds.add(users.findByUsername(uname).orElseThrow().getId());
        return token;
    }

    private Long findUserIdByTokenUsernamePrefix(String uname) {
        return users.findByUsername(uname).orElseThrow().getId();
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

    private String downloadFileVersion(long submissionId, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<byte[]> dl = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/download",
                HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
        assertEquals(HttpStatus.OK, dl.getStatusCode());
        return dl.getHeaders().getFirst("X-Submission-File-Version");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> listItems(String token) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.GET, "/notifications?limit=100", token, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        return (List<Map<String, Object>>) resp.getBody().get("items");
    }

    private Set<String> snapshotStorageFiles() throws Exception {
        Path root = Path.of(storageDir);
        if (!Files.exists(root)) {
            return Set.of();
        }
        try (Stream<Path> s = Files.walk(root)) {
            Set<String> files = new HashSet<>();
            s.filter(Files::isRegularFile).forEach(p -> files.add(root.relativize(p).toString()));
            return files;
        }
    }

    private Instant dbInstant(String sql, Object... args) {
        OffsetDateTime odt = jdbc.queryForObject(sql, (rs, rowNum) -> rs.getObject(1, OffsetDateTime.class), args);
        return odt == null ? null : odt.toInstant().truncatedTo(ChronoUnit.MICROS);
    }

    private long createReadyDraftQuiz(Long targetClassId, String title) {
        Instant deadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        ResponseEntity<Map> draft = jsonReq(HttpMethod.POST, "/classes/" + targetClassId + "/quizzes", teacherToken, Map.of(
                "title", title,
                "deadline", deadline.toString(),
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
                        "content", "Capital of Vietnam?",
                        "options", List.of(
                                Map.of("content", "Hanoi", "isCorrect", true),
                                Map.of("content", "Tokyo", "isCorrect", false),
                                Map.of("content", "Seoul", "isCorrect", false),
                                Map.of("content", "Paris", "isCorrect", false)
                        )
                ))), headers),
                List.class
        );
        assertEquals(HttpStatus.OK, putQ.getStatusCode());
        return quizId;
    }

    private long createReadyDraftAssignment(Long targetClassId, String title) {
        Instant deadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", title);
        body.add("instructions", "Complete and submit PDF");
        body.add("deadline", deadline.toString());
        ResponseEntity<Map> draft = multipartReq(HttpMethod.POST, "/classes/" + targetClassId + "/assignments", teacherToken, body);
        assertEquals(HttpStatus.CREATED, draft.getStatusCode());
        return ((Number) draft.getBody().get("id")).longValue();
    }

    // ==================== 1. Fault-injection rollback on Document upload ====================

    @Test
    void documentUploadRollbackCleansDbEventsAndPhysicalFile() throws Exception {
        Set<String> filesBefore = snapshotStorageFiles();

        // 1a. Failure during notification_event insert -> full rollback + physical file deleted
        doThrow(new DataAccessResourceFailureException("STAB-10.03 fault on insertEventIfAbsent"))
                .when(eventStore).insertEventIfAbsent(any());

        MultiValueMap<String, Object> upload1 = new LinkedMultiValueMap<>();
        upload1.add("title", "Rollback Doc EventFail");
        upload1.add("file", filePart("rb1.txt", "rollback payload 1".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, upload1).getStatusCode());

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM document WHERE class_id = ?", Integer.class, classId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event WHERE class_id = ? AND source_type = 'DOCUMENT'", Integer.class, classId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id IN (?, ?)", Integer.class, s1Id, s2Id));
        assertEquals(filesBefore, snapshotStorageFiles(), "Orphan physical file must be deleted on rollback");
        assertEquals(0, listItems(s1Token).size());

        // 1b. Failure AFTER both notification_event AND notification rows are inserted, right before commit
        reset(eventStore);
        doAnswer(inv -> {
            inv.callRealMethod();
            throw new DataAccessResourceFailureException("STAB-10.03 late pre-commit fault after recipients inserted");
        }).when(eventStore).insertRecipientsIfAbsent(any(), any(), any());

        MultiValueMap<String, Object> upload2 = new LinkedMultiValueMap<>();
        upload2.add("title", "Rollback Doc PostWriteFail");
        upload2.add("file", filePart("rb2.txt", "rollback payload 2".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, upload2).getStatusCode());

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM document WHERE class_id = ?", Integer.class, classId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event WHERE class_id = ? AND source_type = 'DOCUMENT'", Integer.class, classId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id IN (?, ?)", Integer.class, s1Id, s2Id));
        assertEquals(filesBefore, snapshotStorageFiles(), "Orphan physical file must be deleted on late pre-commit rollback");
        assertEquals(0, listItems(s1Token).size());
        assertEquals(0, listItems(s2Token).size());
    }

    // ==================== 2. Fault-injection rollback on Quiz & Assignment Publish ====================

    @Test
    void quizAndAssignmentPublishRollbackLeavesDraftNullPublishedAtAndZeroEvents() {
        long quizId = createReadyDraftQuiz(classId, "Rollback Quiz");
        long asgId = createReadyDraftAssignment(classId, "Rollback Assignment");

        // 2a. Event insert fault on Quiz Publish -> DRAFT, published_at NULL, 0 events
        doThrow(new DataAccessResourceFailureException("STAB-10.03 quiz event fault"))
                .when(eventStore).insertEventIfAbsent(any());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        assertEquals("DRAFT", jdbc.queryForObject("SELECT status FROM quiz WHERE id = ?", String.class, quizId));
        assertNull(dbInstant("SELECT published_at FROM quiz WHERE id = ?", quizId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event WHERE class_id = ? AND source_type IN ('QUIZ', 'ASSIGNMENT')", Integer.class, classId));

        // 2b. Late pre-commit fault (after event + notifications written) on Quiz & Assignment Publish
        reset(eventStore);
        doAnswer(inv -> {
            inv.callRealMethod();
            throw new DataAccessResourceFailureException("STAB-10.03 late pre-commit publish fault");
        }).when(eventStore).insertRecipientsIfAbsent(any(), any(), any());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        assertEquals("DRAFT", jdbc.queryForObject("SELECT status FROM quiz WHERE id = ?", String.class, quizId));
        assertNull(dbInstant("SELECT published_at FROM quiz WHERE id = ?", quizId));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());
        assertEquals("DRAFT", jdbc.queryForObject("SELECT status FROM assignment WHERE id = ?", String.class, asgId));
        assertNull(dbInstant("SELECT published_at FROM assignment WHERE id = ?", asgId));

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event WHERE class_id = ? AND source_type IN ('QUIZ', 'ASSIGNMENT')", Integer.class, classId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id IN (?, ?)", Integer.class, s1Id, s2Id));
        assertEquals(0, listItems(s1Token).size());

        // 2c. Once fault clears, real Publish succeeds with exact published_at == occurred_at
        reset(eventStore);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());

        assertEquals(
                dbInstant("SELECT published_at FROM quiz WHERE id = ?", quizId),
                dbInstant("SELECT occurred_at FROM notification_event WHERE source_type='QUIZ' AND source_id = ?", quizId)
        );
        assertEquals(
                dbInstant("SELECT published_at FROM assignment WHERE id = ?", asgId),
                dbInstant("SELECT occurred_at FROM notification_event WHERE source_type='ASSIGNMENT' AND source_id = ?", asgId)
        );
        assertEquals(2, listItems(s1Token).size());
        assertEquals(2, listItems(s2Token).size());
    }

    // ==================== 3. Fault-injection rollback on Assignment Grading ====================

    @Test
    void assignmentGradingRollbackPreservesScoreGradeRevisionAndZeroFakeEvents() {
        long asgId = createReadyDraftAssignment(classId, "Rollback Graded Assignment");
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());

        MultiValueMap<String, Object> sub = new LinkedMultiValueMap<>();
        sub.add("file", filePart("s1.pdf", MINIMAL_PDF));
        ResponseEntity<Map> subResp = multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1Token, sub);
        assertEquals(HttpStatus.CREATED, subResp.getStatusCode());
        long subId = ((Number) subResp.getBody().get("id")).longValue();
        String fileVersion = downloadFileVersion(subId, teacherToken);

        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", asgId);

        // 3a. Fault on initial grading null -> 8.00 (late pre-commit after event+notification inserted)
        doAnswer(inv -> {
            inv.callRealMethod();
            throw new DataAccessResourceFailureException("STAB-10.03 grading rollback fault");
        }).when(eventStore).insertRecipientsIfAbsent(any(), any(), any());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 8, "feedback", "Should roll back")).getStatusCode());

        Submission afterFail1 = submissions.findById(subId).orElseThrow();
        assertNull(afterFail1.getScore());
        assertNull(afterFail1.getFeedback());
        assertNull(afterFail1.getGradedAt());
        assertEquals(0L, afterFail1.getGradeRevision());
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='SUBMISSION' AND source_id = ? AND event_family = 'GRADE_CHANGED'",
                Integer.class, subId));

        // 3b. Real grading null -> 8.00 commits cleanly (rev=1)
        reset(eventStore);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 8, "feedback", "First valid grade")).getStatusCode());
        assertEquals(1L, submissions.findById(subId).orElseThrow().getGradeRevision());

        // 3c. Fault on update grading 8.00 -> 5.00 rolls back score & grade_revision back to 8.00 / rev=1
        doThrow(new DataAccessResourceFailureException("STAB-10.03 grade update fault"))
                .when(eventStore).insertEventIfAbsent(any());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 5, "feedback", "Should revert")).getStatusCode());

        Submission afterFail2 = submissions.findById(subId).orElseThrow();
        assertEquals(0, afterFail2.getScore().compareTo(new BigDecimal("8.00")));
        assertEquals("First valid grade", afterFail2.getFeedback());
        assertEquals(1L, afterFail2.getGradeRevision());
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='SUBMISSION' AND source_id = ? AND event_family = 'GRADE_CHANGED'",
                Integer.class, subId));
        // S1 sees only ASSIGNMENT_PUBLISHED + ASSIGNMENT_GRADED(8.00)
        assertEquals(2, listItems(s1Token).size());
    }

    // ==================== 4. Replay & Concurrent Same Committed Business Identity ====================

    @Test
    void replayAndConcurrentSameIdentityPreservesStateAndNeverBackfillsNewMember() throws Exception {
        // Upload real Document while only S1 and S2 are members
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", "Replay Target Doc");
        body.add("file", filePart("replay.txt", "original bytes".getBytes(StandardCharsets.UTF_8)));
        ResponseEntity<Map> uploaded = multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, body);
        assertEquals(HttpStatus.CREATED, uploaded.getStatusCode());
        long docId = ((Number) uploaded.getBody().get("id")).longValue();
        Document persistedDoc = documents.findById(docId).orElseThrow();

        UUID originalEventId = jdbc.queryForObject(
                "SELECT id FROM notification_event WHERE source_type='DOCUMENT' AND source_id=? AND event_family='CREATED' AND source_version=1",
                (rs, n) -> rs.getObject(1, UUID.class), docId);
        Instant originalOccurredAt = dbInstant(
                "SELECT occurred_at FROM notification_event WHERE id = ?", originalEventId);

        // S1 marks the notification read and records read_at
        long s1NotiId = ((Number) listItems(s1Token).get(0).get("id")).longValue();
        ResponseEntity<Map> readResp = jsonReq(HttpMethod.PATCH, "/notifications/" + s1NotiId + "/read", s1Token, null);
        assertEquals(HttpStatus.OK, readResp.getStatusCode());
        Instant originalS1ReadAt = dbInstant("SELECT read_at FROM notification WHERE id = ?", s1NotiId);
        assertNotNull(originalS1ReadAt);

        // New student Snew joins AFTER commit
        String snewToken = registerTrackedStudent("p3sn");
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", snewToken, Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(0, listItems(snewToken).size());

        // Single sequential replay + 6 concurrent replay threads for the exact same committed identity
        Optional<UUID> seqReplay = txTemplate.execute(st -> notificationProducer.onDocumentUploaded(persistedDoc, teacherId));
        assertEquals(Optional.of(originalEventId), seqReplay);

        int threads = 6;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Optional<UUID>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    assertTrue(go.await(10, TimeUnit.SECONDS));
                    return txTemplate.execute(st -> notificationProducer.onDocumentUploaded(persistedDoc, teacherId));
                }));
            }
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            go.countDown();
            for (Future<Optional<UUID>> f : futures) {
                assertEquals(Optional.of(originalEventId), f.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }

        // Verify strict invariants: 1 event, original occurred_at & read_at preserved, S2 still unread, Snew 0 rows!
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='DOCUMENT' AND source_id = ?", Integer.class, docId));
        assertEquals(originalOccurredAt, dbInstant("SELECT occurred_at FROM notification_event WHERE id = ?", originalEventId));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE event_id = ?", Integer.class, originalEventId));
        assertEquals(originalS1ReadAt, dbInstant("SELECT read_at FROM notification WHERE id = ?", s1NotiId));
        assertNull(dbInstant("SELECT read_at FROM notification WHERE event_id = ? AND recipient_id = ?", originalEventId, s2Id));
        assertEquals(0, listItems(snewToken).size(), "Replay MUST NOT backfill newly joined student Snew");
    }

    // ==================== 5. Concurrent Publish Race (200 / 409 + Single Event) ====================

    @Test
    void concurrentQuizAndAssignmentPublishProducesOne200One409AndSingleEvent() throws Exception {
        long quizId = createReadyDraftQuiz(classId, "Race Quiz");
        long asgId = createReadyDraftAssignment(classId, "Race Assignment");

        List<Integer> quizStatuses = runPairConcurrently(
                () -> jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode().value(),
                () -> jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode().value()
        ).stream().sorted().toList();
        assertEquals(List.of(200, 409), quizStatuses);
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='QUIZ' AND source_id = ?", Integer.class, quizId));
        assertEquals(
                dbInstant("SELECT published_at FROM quiz WHERE id = ?", quizId),
                dbInstant("SELECT occurred_at FROM notification_event WHERE source_type='QUIZ' AND source_id = ?", quizId)
        );

        List<Integer> asgStatuses = runPairConcurrently(
                () -> jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode().value(),
                () -> jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode().value()
        ).stream().sorted().toList();
        assertEquals(List.of(200, 409), asgStatuses);
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='ASSIGNMENT' AND source_id = ?", Integer.class, asgId));
        assertEquals(
                dbInstant("SELECT published_at FROM assignment WHERE id = ?", asgId),
                dbInstant("SELECT occurred_at FROM notification_event WHERE source_type='ASSIGNMENT' AND source_id = ?", asgId)
        );

        // Each student received exactly 1 QUIZ_PUBLISHED and 1 ASSIGNMENT_PUBLISHED
        assertEquals(2, listItems(s1Token).size());
        assertEquals(2, listItems(s2Token).size());
    }

    // ==================== 6. Independent Resources Never Merged (Same Filename/Title + Repeated Score) ====================

    @Test
    void independentSameFilenameTitleAndRepeatedScoreProduceDistinctEvents() {
        // 6a. Two independent Document uploads with identical filename AND identical title
        for (int i = 0; i < 2; i++) {
            MultiValueMap<String, Object> docBody = new LinkedMultiValueMap<>();
            docBody.add("title", "Identical Syllabus Title");
            docBody.add("file", filePart("syllabus.txt", "same filename and content".getBytes(StandardCharsets.UTF_8)));
            assertEquals(HttpStatus.CREATED,
                    multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, docBody).getStatusCode());
        }
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM document WHERE class_id = ?", Integer.class, classId));
        assertEquals(2, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE class_id = ? AND type = 'DOCUMENT_UPLOADED'", Integer.class, classId));
        assertEquals(2, listItems(s1Token).size());
        assertEquals(2, listItems(s2Token).size());

        // 6b. Grading sequence null -> 8 -> 5 -> 8 (score 8 repeated across revisions 1 and 3)
        long asgId = createReadyDraftAssignment(classId, "Repeated Score HW");
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());
        MultiValueMap<String, Object> sub = new LinkedMultiValueMap<>();
        sub.add("file", filePart("repeat-score.pdf", MINIMAL_PDF));
        long subId = ((Number) multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1Token, sub)
                .getBody().get("id")).longValue();
        String fv = downloadFileVersion(subId, teacherToken);
        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", asgId);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fv, "score", 8, "feedback", "rev1")).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fv, "score", 5, "feedback", "rev2")).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fv, "score", 8, "feedback", "rev3")).getStatusCode());

        assertEquals(3L, submissions.findById(subId).orElseThrow().getGradeRevision());
        assertEquals(3, jdbc.queryForObject(
                "SELECT COUNT(*) FROM notification_event WHERE source_type='SUBMISSION' AND source_id = ? AND event_family = 'GRADE_CHANGED'",
                Integer.class, subId));

        List<Map<String, Object>> s1Items = listItems(s1Token);
        // 2 docs + 1 asg publish + 3 grade events = 6 distinct items
        assertEquals(6, s1Items.size());
        assertEquals("ASSIGNMENT_GRADE_UPDATED", s1Items.get(0).get("type"));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreBefore").toString()).compareTo(new BigDecimal("5")));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreAfter").toString()).compareTo(new BigDecimal("8")));

        assertEquals("ASSIGNMENT_GRADE_UPDATED", s1Items.get(1).get("type"));
        assertEquals(0, new BigDecimal(s1Items.get(1).get("scoreBefore").toString()).compareTo(new BigDecimal("8")));
        assertEquals(0, new BigDecimal(s1Items.get(1).get("scoreAfter").toString()).compareTo(new BigDecimal("5")));

        assertEquals("ASSIGNMENT_GRADED", s1Items.get(2).get("type"));
        assertNull(s1Items.get(2).get("scoreBefore"));
        assertEquals(0, new BigDecimal(s1Items.get(2).get("scoreAfter").toString()).compareTo(new BigDecimal("8")));

        // S2 only has 2 docs + 1 asg publish = 3 (0 grade events)
        assertEquals(3, listItems(s2Token).size());
    }

    // ==================== 7. Real Lock-Order Concurrency (Join/Leave vs Upload/Publish) ====================

    @Test
    void concurrentJoinAndLeaveWithUploadAndPublishAreDeadlockFreeAndLinearized() throws Exception {
        // 7a. 6 rounds of concurrent student JOIN vs Document upload / Quiz publish / Assignment publish
        for (int round = 0; round < 6; round++) {
            String uname = "p3jr" + round + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
            String stuToken = register(uname, Role.STUDENT);
            Long stuId = findUserIdByTokenUsernamePrefix(uname);
            createdUserIds.add(stuId);

            int kind = round % 3;
            Callable<Long> producerAction;
            NotificationSourceType expectedSource;
            if (kind == 0) {
                expectedSource = NotificationSourceType.DOCUMENT;
                int r = round;
                producerAction = () -> {
                    MultiValueMap<String, Object> doc = new LinkedMultiValueMap<>();
                    doc.add("title", "Race Doc " + r);
                    doc.add("file", filePart("race-" + r + ".txt", ("race " + r).getBytes(StandardCharsets.UTF_8)));
                    ResponseEntity<Map> resp = multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, doc);
                    assertEquals(HttpStatus.CREATED, resp.getStatusCode());
                    return ((Number) resp.getBody().get("id")).longValue();
                };
            } else if (kind == 1) {
                expectedSource = NotificationSourceType.QUIZ;
                long quizId = createReadyDraftQuiz(classId, "Race Quiz Round " + round);
                producerAction = () -> {
                    ResponseEntity<Map> resp = jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null);
                    assertEquals(HttpStatus.OK, resp.getStatusCode());
                    return quizId;
                };
            } else {
                expectedSource = NotificationSourceType.ASSIGNMENT;
                long asgId = createReadyDraftAssignment(classId, "Race Asg Round " + round);
                producerAction = () -> {
                    ResponseEntity<Map> resp = jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null);
                    assertEquals(HttpStatus.OK, resp.getStatusCode());
                    return asgId;
                };
            }

            List<Object> results = runPairConcurrently(
                    () -> {
                        ResponseEntity<Map> joinResp = jsonReq(HttpMethod.POST, "/classes/join", stuToken, Map.of("joinCode", joinCode));
                        assertEquals(HttpStatus.OK, joinResp.getStatusCode());
                        return joinResp.getStatusCode().value();
                    },
                    producerAction::call
            );
            long resourceId = (Long) results.get(1);

            Instant joinedAt = dbInstant("SELECT joined_at FROM class_member WHERE class_id = ? AND student_id = ?", classId, stuId);
            UUID eventId = jdbc.queryForObject(
                    "SELECT id FROM notification_event WHERE source_type = ? AND source_id = ?",
                    (rs, n) -> rs.getObject(1, UUID.class), expectedSource.name(), resourceId);
            Instant occurredAt = dbInstant("SELECT occurred_at FROM notification_event WHERE id = ?", eventId);
            Integer notiCount = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM notification WHERE event_id = ? AND recipient_id = ?", Integer.class, eventId, stuId);

            assertNotNull(joinedAt);
            assertNotNull(occurredAt);
            boolean expectedIncluded = !joinedAt.isAfter(occurredAt);
            assertEquals(expectedIncluded ? 1 : 0, notiCount.intValue(),
                    "Linearization invariant violated in round " + round + ": joinedAt=" + joinedAt + " occurredAt=" + occurredAt);
        }

        // 7b. 4 rounds of concurrent student LEAVE vs Document upload / Assignment publish
        for (int round = 0; round < 4; round++) {
            String uname = "p3lr" + round + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
            String stuToken = register(uname, Role.STUDENT);
            Long stuId = findUserIdByTokenUsernamePrefix(uname);
            createdUserIds.add(stuId);
            assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", stuToken, Map.of("joinCode", joinCode)).getStatusCode());

            boolean isDoc = (round % 2 == 0);
            Callable<Long> producerAction;
            NotificationSourceType expectedSource;
            if (isDoc) {
                expectedSource = NotificationSourceType.DOCUMENT;
                int r = round;
                producerAction = () -> {
                    MultiValueMap<String, Object> doc = new LinkedMultiValueMap<>();
                    doc.add("title", "LeaveRace Doc " + r);
                    doc.add("file", filePart("leaverace-" + r + ".txt", ("leave " + r).getBytes(StandardCharsets.UTF_8)));
                    ResponseEntity<Map> resp = multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacherToken, doc);
                    assertEquals(HttpStatus.CREATED, resp.getStatusCode());
                    return ((Number) resp.getBody().get("id")).longValue();
                };
            } else {
                expectedSource = NotificationSourceType.ASSIGNMENT;
                long asgId = createReadyDraftAssignment(classId, "LeaveRace Asg " + round);
                producerAction = () -> {
                    ResponseEntity<Map> resp = jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null);
                    assertEquals(HttpStatus.OK, resp.getStatusCode());
                    return asgId;
                };
            }

            List<Object> results = runPairConcurrently(
                    () -> {
                        ResponseEntity<Map> leaveResp = jsonReq(HttpMethod.POST, "/classes/" + classId + "/leave", stuToken, null);
                        assertEquals(HttpStatus.OK, leaveResp.getStatusCode());
                        return leaveResp.getStatusCode().value();
                    },
                    producerAction::call
            );
            long resourceId = (Long) results.get(1);

            // Membership must be cleanly removed with zero deadlock/500
            assertEquals(0, jdbc.queryForObject(
                    "SELECT COUNT(*) FROM class_member WHERE class_id = ? AND student_id = ?", Integer.class, classId, stuId));

            UUID eventId = jdbc.queryForObject(
                    "SELECT id FROM notification_event WHERE source_type = ? AND source_id = ?",
                    (rs, n) -> rs.getObject(1, UUID.class), expectedSource.name(), resourceId);
            Integer notiCount = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM notification WHERE event_id = ? AND recipient_id = ?", Integer.class, eventId, stuId);
            assertTrue(notiCount == 0 || notiCount == 1);

            // If producer committed before leave, student's API read must still mask metadata (UNAVAILABLE)
            List<Map<String, Object>> stuItems = listItems(stuToken);
            assertEquals(notiCount.intValue(), stuItems.size());
            for (Map<String, Object> item : stuItems) {
                assertEquals("UNAVAILABLE", item.get("targetState"));
                assertEquals("Content unavailable", item.get("title"));
                assertNull(item.get("className"));
                assertNull(item.get("target"));
            }
        }
    }

    private <T> List<T> runPairConcurrently(Callable<T> first, Callable<T> second) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        try {
            Future<T> f1 = pool.submit(() -> {
                ready.countDown();
                assertTrue(go.await(10, TimeUnit.SECONDS));
                return first.call();
            });
            Future<T> f2 = pool.submit(() -> {
                ready.countDown();
                assertTrue(go.await(10, TimeUnit.SECONDS));
                return second.call();
            });
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            go.countDown();
            return List.of(f1.get(20, TimeUnit.SECONDS), f2.get(20, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }
}
