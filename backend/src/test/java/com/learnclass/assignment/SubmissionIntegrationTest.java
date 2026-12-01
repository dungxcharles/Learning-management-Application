package com.learnclass.assignment;

import com.learnclass.classes.*;
import com.learnclass.storage.*;
import com.learnclass.user.*;
import com.learnclass.user.dto.*;
import com.learnclass.common.BusinessException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import java.nio.file.Files;
import java.io.IOException;
import java.io.InputStream;
import java.io.File;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.sql.Connection;
import javax.sql.DataSource;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.servlet.multipart.max-file-size=11MB", "spring.servlet.multipart.max-request-size=12MB"})
class SubmissionIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired AssignmentRepository assignments;
    @SpyBean SubmissionRepository submissions;
    @SpyBean SubmissionClock clock;
    @SpyBean FileStorageService storage;
    @Autowired JdbcTemplate jdbc;
    @Autowired SubmissionGradeCoordinator gradeCoordinator;
    @Autowired SubmissionProcessingRegistry processing;
    @Autowired DataSource dataSource;
    @Autowired EntityManager em;
    User teacher, student, outsider;
    Clazz clazz;
    Assignment assignment;
    String teacherToken, studentToken, outsiderToken;
    Instant deadline;

    @BeforeEach void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        teacherToken = register("sit" + suffix, Role.TEACHER);
        studentToken = register("sis" + suffix, Role.STUDENT);
        outsiderToken = register("sio" + suffix, Role.STUDENT);
        teacher = users.findByUsername("sit" + suffix).orElseThrow();
        student = users.findByUsername("sis" + suffix).orElseThrow();
        outsider = users.findByUsername("sio" + suffix).orElseThrow();
        clazz = classes.saveAndFlush(new Clazz("Submission test", null, suffix.substring(0, 6).toUpperCase(), teacher.getId()));
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now()));
        deadline = Instant.now().plusSeconds(30).truncatedTo(ChronoUnit.MICROS);
        assignment = new Assignment(clazz.getId(), "Submission test", "Instructions", deadline, null, null, null);
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
    }

    @AfterEach void tearDown() {
        reset(clock, submissions, storage);
        if (assignment != null) {
            List<String> paths = jdbc.queryForList("SELECT stored_file_path FROM submission WHERE assignment_id = ?", String.class, assignment.getId());
            jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignment.getId());
            paths.forEach(storage::delete);
            assignments.deleteById(assignment.getId());
        }
        if (clazz != null) { members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId())); classes.deleteById(clazz.getId()); }
        if (teacher != null) users.delete(teacher);
        if (student != null) users.delete(student);
        if (outsider != null) users.delete(outsider);
    }

    private String register(String name, Role role) {
        auth.register(new RegisterRequest(name, "secret123", "secret123", "Submission tester", role.name()));
        return auth.login(new LoginRequest(name, "secret123")).accessToken();
    }

    private ResponseEntity<Map> submit(String token, String filename, String mime, byte[] contents) {
        HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        if (token != null) headers.setBearerAuth(token);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        HttpHeaders part = new HttpHeaders(); part.setContentType(MediaType.parseMediaType(mime));
        form.add("file", new HttpEntity<>(new ByteArrayResource(contents) {
            @Override public String getFilename() { return filename; }
        }, part));
        return rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submission", new HttpEntity<>(form, headers), Map.class);
    }

    private ResponseEntity<Map> grade(Long id, String version) {
        HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(teacherToken);
        return rest.exchange("http://localhost:" + port + "/api/v1/submissions/" + id + "/grade", HttpMethod.PUT,
                new HttpEntity<>(Map.of("fileVersion", version, "score", 8, "feedback", "Good"), headers), Map.class);
    }

    @Test void onTimeReplacementIsRegisteredBeforeWaitingForLocksAndCannotBeGraded() throws Exception {
        ResponseEntity<Map> original = submit(studentToken, "a.pdf", "application/pdf", new byte[]{1, 2});
        assertEquals(HttpStatus.CREATED, original.getStatusCode());
        Long submissionId = ((Number) original.getBody().get("id")).longValue();
        HttpHeaders teacherHeaders = new HttpHeaders(); teacherHeaders.setBearerAuth(teacherToken);
        String downloadUrl = "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/download";
        String versionA = rest.exchange(downloadUrl, HttpMethod.GET, new HttpEntity<>(teacherHeaders), byte[].class)
                .getHeaders().getFirst("X-Submission-File-Version");
        deadline = Instant.now().plusSeconds(15).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignments.saveAndFlush(assignment);
        CountDownLatch gateHeld = new CountDownLatch(1), releaseGate = new CountDownLatch(1), captured = new CountDownLatch(1);
        AtomicReference<SubmissionReceipt> capturedReceipt = new AtomicReference<>();
        doAnswer(invocation -> {
            SubmissionReceipt receipt = (SubmissionReceipt) invocation.callRealMethod();
            capturedReceipt.set(receipt); captured.countDown(); return receipt;
        }).when(clock).capture();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement = connection.prepareStatement("SELECT id FROM assignment WHERE id = ? FOR UPDATE")) {
                statement.setLong(1, assignment.getId());
                try (var rows = statement.executeQuery()) { assertTrue(rows.next()); }
            }
            try {
                Future<?> heldGate = pool.submit(() -> processing.withGradingGate(assignment.getId(), student.getId(), () -> {
                    gateHeld.countDown();
                    try { assertTrue(releaseGate.await(30, TimeUnit.SECONDS)); }
                    catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new AssertionError(ex); }
                    return null;
                }));
                assertTrue(gateHeld.await(5, TimeUnit.SECONDS));
                Future<ResponseEntity<Map>> replacement = pool.submit(() -> submit(studentToken, "b.pdf", "application/pdf", new byte[]{3, 4}));
                assertTrue(captured.await(5, TimeUnit.SECONDS), "receipt must be captured while the grading gate is held");
                assertFalse(capturedReceipt.get().receivedAt().isAfter(deadline));
                assertTrue(processing.hasOnTime(assignment.getId(), student.getId(), deadline));
                assertThrows(TimeoutException.class, () -> replacement.get(200, TimeUnit.MILLISECONDS));
                Thread.sleep(Math.max(1, Duration.between(Instant.now(), deadline).toMillis() + 100));
                assertTrue(Instant.now().isAfter(deadline));
                Future<ResponseEntity<Map>> grading = pool.submit(() -> grade(submissionId, versionA));
                releaseGate.countDown();
                heldGate.get(5, TimeUnit.SECONDS);
                ResponseEntity<Map> blockedGrade = grading.get(8, TimeUnit.SECONDS);
                assertEquals(HttpStatus.CONFLICT, blockedGrade.getStatusCode());
                assertEquals("SUBMISSION_PROCESSING", blockedGrade.getBody().get("errorCode"));
                assertNull(submissions.findById(submissionId).orElseThrow().getScore());
                connection.commit();
                ResponseEntity<Map> saved = replacement.get(15, TimeUnit.SECONDS);
                assertEquals(HttpStatus.OK, saved.getStatusCode());
                assertEquals(capturedReceipt.get().receivedAt(), Instant.parse((String) saved.getBody().get("submittedAt")));
                Submission current = submissions.findById(submissionId).orElseThrow();
                assertEquals(capturedReceipt.get().receivedAt(), current.getSubmittedAt());
                assertEquals("b.pdf", current.getOriginalFileName());
                assertNull(current.getScore());
            } finally { releaseGate.countDown(); connection.rollback(); }
        } finally { releaseGate.countDown(); pool.shutdownNow(); }
    }

    @Test void gradingRejectsOnTimeReplacementInFlightAndStaleFileVersion() throws Exception {
        ResponseEntity<Map> initial = submit(studentToken, "same.pdf", "application/pdf", new byte[]{1, 2});
        assertEquals(HttpStatus.CREATED, initial.getStatusCode());
        Long id = ((Number) initial.getBody().get("id")).longValue();
        HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(teacherToken);
        String url = "http://localhost:" + port + "/api/v1/submissions/" + id + "/download";
        ResponseEntity<byte[]> openedA = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
        String versionA = openedA.getHeaders().getFirst("X-Submission-File-Version");
        assertNotNull(versionA);
        assertArrayEquals(new byte[]{1, 2}, openedA.getBody());
        deadline = Instant.now().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                Timestamp.from(deadline.minusSeconds(1)), clazz.getId(), student.getId());
        doReturn(new SubmissionReceipt(deadline)).when(clock).capture();
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> { storing.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS)); return invocation.callRealMethod(); })
                .when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<ResponseEntity<Map>> replacement = pool.submit(() -> submit(studentToken, "same.pdf", "application/pdf", new byte[]{3, 4}));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            HttpHeaders teacherHeaders = new HttpHeaders(); teacherHeaders.setBearerAuth(teacherToken);
            ResponseEntity<Map[]> teacherList = rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submissions",
                    HttpMethod.GET, new HttpEntity<>(teacherHeaders), Map[].class);
            assertEquals(Boolean.TRUE, teacherList.getBody()[0].get("onTimeProcessing"));
            assertEquals("SUBMITTED", teacherList.getBody()[0].get("status"));
            BusinessException pending = assertThrows(BusinessException.class, () ->
                    gradeCoordinator.withCurrentSubmission(id, teacher, versionA, s -> s.getId()));
            assertEquals(409, pending.status());
            assertEquals("SUBMISSION_PROCESSING", pending.errorCode());
            ResponseEntity<Map> pendingApi = grade(id, versionA);
            assertEquals(HttpStatus.CONFLICT, pendingApi.getStatusCode());
            assertEquals("SUBMISSION_PROCESSING", pendingApi.getBody().get("errorCode"));
            assertNull(submissions.findById(id).orElseThrow().getScore());
            proceed.countDown();
            assertEquals(HttpStatus.OK, replacement.get(15, TimeUnit.SECONDS).getStatusCode());
            BusinessException stale = assertThrows(BusinessException.class, () ->
                    gradeCoordinator.withCurrentSubmission(id, teacher, versionA, s -> s.getId()));
            assertEquals(409, stale.status());
            assertEquals("SUBMISSION_CHANGED", stale.errorCode());
            ResponseEntity<Map> staleApi = grade(id, versionA);
            assertEquals(HttpStatus.CONFLICT, staleApi.getStatusCode());
            assertEquals("SUBMISSION_CHANGED", staleApi.getBody().get("errorCode"));
            assertNull(submissions.findById(id).orElseThrow().getScore());
            ResponseEntity<byte[]> openedB = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
            String versionB = openedB.getHeaders().getFirst("X-Submission-File-Version");
            assertNotEquals(versionA, versionB, "same filename must still produce a new version");
            assertArrayEquals(new byte[]{3, 4}, openedB.getBody());
            assertEquals(id, gradeCoordinator.withCurrentSubmission(id, teacher, versionB, s -> s.getId()));
            assertEquals(HttpStatus.OK, grade(id, versionB).getStatusCode());
            assertEquals("GRADED", readAssignment(studentToken).getBody().get("studentStatus"));
        } finally { proceed.countDown(); pool.shutdownNow(); }
    }

    @Test void authorizationAndFileValidationDoNotWrite() {
        byte[] data = {1};
        assertEquals(HttpStatus.UNAUTHORIZED, submit(null, "a.pdf", "application/pdf", data).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, submit(teacherToken, "a.pdf", "application/pdf", data).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, submit(outsiderToken, "a.pdf", "application/pdf", data).getStatusCode());
        ResponseEntity<Map> bad = submit(studentToken, "a.txt", "text/plain", data);
        assertEquals(HttpStatus.BAD_REQUEST, bad.getStatusCode());
        assertEquals("VALIDATION_ERROR", bad.getBody().get("errorCode"));
        assertTrue(((Map<?, ?>) bad.getBody().get("fieldErrors")).containsKey("file"));
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, submit(studentToken, "big.pdf", "application/pdf", new byte[10 * 1024 * 1024 + 1]).getStatusCode());
        assertTrue(submissions.findByAssignmentIdAndStudentId(assignment.getId(), student.getId()).isEmpty());
    }

    @Test void receiptAtDeadlineSurvivesDelayedStorage() throws Exception {
        deadline = Instant.now().plusSeconds(8).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignment = assignments.saveAndFlush(assignment);
        doReturn(new SubmissionReceipt(deadline)).when(clock).capture();
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> { storing.countDown(); assertTrue(proceed.await(10, TimeUnit.SECONDS)); return invocation.callRealMethod(); })
                .when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<ResponseEntity<Map>> result = pool.submit(() -> submit(studentToken, "work.pdf", "application/pdf", new byte[]{1, 2}));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            assertTrue(Instant.now().isBefore(deadline));
            long waitMillis = Math.max(1, Duration.between(Instant.now(), deadline).toMillis() + 25);
            Thread.sleep(waitMillis);
            assertTrue(Instant.now().isAfter(deadline));
            proceed.countDown();
            ResponseEntity<Map> response = result.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(deadline, Instant.parse((String) response.getBody().get("submittedAt")));
            assertEquals(deadline, submissions.findByAssignmentIdAndStudentId(assignment.getId(), student.getId()).orElseThrow().getSubmittedAt());
        } finally { proceed.countDown(); pool.shutdownNow(); }
    }

    @Test void twoConcurrentRequestsProduceOneSubmission() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Callable<ResponseEntity<Map>> request = () -> { start.await(); return submit(studentToken, "work.pdf", "application/pdf", new byte[]{1}); };
            Future<ResponseEntity<Map>> first = pool.submit(request), second = pool.submit(request);
            start.countDown();
            assertEquals(Set.of(201, 200), Set.of(first.get(15, TimeUnit.SECONDS).getStatusCode().value(), second.get(15, TimeUnit.SECONDS).getStatusCode().value()));
            assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM submission WHERE assignment_id = ? AND student_id = ?", Integer.class, assignment.getId(), student.getId()));
        } finally { pool.shutdownNow(); }
    }

    @Test void validReplacementUpdatesMetadataAndRevokesPreviousFile() throws Exception {
        ResponseEntity<Map> initial = submit(studentToken, "a.pdf", "application/pdf", new byte[]{1, 2});
        assertEquals(HttpStatus.CREATED, initial.getStatusCode());
        Long id = ((Number) initial.getBody().get("id")).longValue();
        String oldPath = submissions.findById(id).orElseThrow().getStoredFilePath();
        assertTrue(Files.exists(storage.storageDir().resolve(oldPath)));
        Instant replacementTime = deadline;
        doReturn(new SubmissionReceipt(replacementTime)).when(clock).capture();
        ResponseEntity<Map> replaced = submit(studentToken, "b.pdf", "application/pdf", new byte[]{3, 4, 5});
        assertEquals(HttpStatus.OK, replaced.getStatusCode());
        assertEquals(id, ((Number) replaced.getBody().get("id")).longValue());
        assertEquals("b.pdf", replaced.getBody().get("originalFileName"));
        assertEquals(replacementTime, Instant.parse((String) replaced.getBody().get("submittedAt")));
        Submission saved = submissions.findById(id).orElseThrow();
        assertArrayEquals(new byte[]{3, 4, 5}, Files.readAllBytes(storage.storageDir().resolve(saved.getStoredFilePath())));
        assertFalse(Files.exists(storage.storageDir().resolve(oldPath)));
    }

    @Test void rejectedReplacementLeavesOriginalMetadataAndDownloadIntact() throws Exception {
        ResponseEntity<Map> initial = submit(studentToken, "a.pdf", "application/pdf", new byte[]{1, 2, 3});
        Long id = ((Number) initial.getBody().get("id")).longValue();
        Submission original = submissions.findById(id).orElseThrow();
        String oldPath = original.getStoredFilePath();
        Instant oldTime = original.getSubmittedAt();
        doReturn(new SubmissionReceipt(deadline.plusNanos(1))).when(clock).capture();
        ResponseEntity<Map> late = submit(studentToken, "b.pdf", "application/pdf", new byte[]{4});
        assertEquals(HttpStatus.BAD_REQUEST, late.getStatusCode());
        assertEquals("DEADLINE_EXCEEDED", late.getBody().get("errorCode"));
        reset(clock);
        assertEquals(HttpStatus.BAD_REQUEST, submit(studentToken, "b.png", "image/png", new byte[]{4}).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, submit(outsiderToken, "b.pdf", "application/pdf", new byte[]{4}).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, submit(null, "b.pdf", "application/pdf", new byte[]{4}).getStatusCode());
        doThrow(new DataIntegrityViolationException("simulated replacement failure")).when(submissions).saveAndFlush(any(Submission.class));
        assertEquals(HttpStatus.CONFLICT, submit(studentToken, "b.pdf", "application/pdf", new byte[]{4}).getStatusCode());
        reset(submissions);
        Submission saved = submissions.findById(id).orElseThrow();
        assertEquals("a.pdf", saved.getOriginalFileName());
        assertEquals(oldTime, saved.getSubmittedAt());
        assertEquals(oldPath, saved.getStoredFilePath());
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(storage.storageDir().resolve(oldPath)));
        String url = "http://localhost:" + port + "/api/v1/submissions/" + id + "/download";
        HttpHeaders own = new HttpHeaders(); own.setBearerAuth(studentToken);
        HttpHeaders other = new HttpHeaders(); other.setBearerAuth(outsiderToken);
        ResponseEntity<byte[]> download = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(own), byte[].class);
        assertEquals(HttpStatus.OK, download.getStatusCode());
        assertArrayEquals(new byte[]{1, 2, 3}, download.getBody());
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(other), byte[].class).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, byte[].class).getStatusCode());
    }

    @Test void interruptedReplacementKeepsOriginalAndDeletesPartialFile() throws Exception {
        ResponseEntity<Map> initial = submit(studentToken, "a.pdf", "application/pdf", new byte[]{1, 2, 3});
        Long id = ((Number) initial.getBody().get("id")).longValue();
        Submission original = submissions.findById(id).orElseThrow();
        String oldPath = original.getStoredFilePath();
        Instant oldTime = original.getSubmittedAt();
        Set<String> before;
        try (var files = Files.list(storage.storageDir())) {
            before = files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
        }
        doAnswer(invocation -> {
            MultipartFile interrupted = new MultipartFile() {
                public String getName() { return "file"; }
                public String getOriginalFilename() { return "b.pdf"; }
                public String getContentType() { return "application/pdf"; }
                public boolean isEmpty() { return false; }
                public long getSize() { return 3; }
                public byte[] getBytes() throws IOException { throw new IOException("interrupted"); }
                public InputStream getInputStream() { return new InputStream() {
                    boolean first = true;
                    public int read() throws IOException { if (first) { first = false; return 4; } throw new IOException("interrupted"); }
                }; }
                public void transferTo(File dest) throws IOException { throw new IOException("interrupted"); }
            };
            return new FileStorageService(storage.storageDir().toString(), new FileValidator()).store(interrupted, AllowedType.AS);
        }).when(storage).store(any(), eq(AllowedType.AS));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, submit(studentToken, "b.pdf", "application/pdf", new byte[]{4, 5, 6}).getStatusCode());
        Set<String> after;
        try (var files = Files.list(storage.storageDir())) {
            after = files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
        }
        assertEquals(before, after);
        Submission saved = submissions.findById(id).orElseThrow();
        assertEquals(oldPath, saved.getStoredFilePath());
        assertEquals(oldTime, saved.getSubmittedAt());
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(storage.storageDir().resolve(oldPath)));
    }

    @Test void disconnectedMultipartRequestKeepsExistingSubmission() throws Exception {
        ResponseEntity<Map> initial = submit(studentToken, "a.pdf", "application/pdf", new byte[]{1, 2, 3});
        Long id = ((Number) initial.getBody().get("id")).longValue();
        Submission before = submissions.findById(id).orElseThrow();
        String oldPath = before.getStoredFilePath();
        Instant oldTime = before.getSubmittedAt();
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            String partial = "--as04-boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"b.pdf\"\r\nContent-Type: application/pdf\r\n\r\n%PDF-partial";
            String headers = "POST /api/v1/assignments/" + assignment.getId() + "/submission HTTP/1.1\r\n"
                    + "Host: localhost\r\nAuthorization: Bearer " + studentToken + "\r\n"
                    + "Content-Type: multipart/form-data; boundary=as04-boundary\r\n"
                    + "Content-Length: 1000000\r\nConnection: close\r\n\r\n";
            socket.getOutputStream().write((headers + partial).getBytes(StandardCharsets.US_ASCII));
            socket.getOutputStream().flush();
            socket.shutdownOutput();
            try { socket.getInputStream().readAllBytes(); } catch (IOException ignored) { /* aborted requests may close without a response */ }
        }
        Submission after = submissions.findById(id).orElseThrow();
        assertEquals(oldPath, after.getStoredFilePath());
        assertEquals(oldTime, after.getSubmittedAt());
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(storage.storageDir().resolve(oldPath)));
    }

    private ResponseEntity<Map> readAssignment(String token) {
        HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId(), HttpMethod.GET, new HttpEntity<>(headers), Map.class);
    }

    @Test void concurrentFirstCommitNeverTurnsProcessingIntoFalseMissing() throws Exception {
        deadline = Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                Timestamp.from(deadline.minusSeconds(1)), clazz.getId(), student.getId());
        doReturn(new SubmissionReceipt(deadline)).when(clock).capture();
        CountDownLatch storing = new CountDownLatch(1), allowCommit = new CountDownLatch(1);
        CountDownLatch studentRead = new CountDownLatch(1), teacherRead = new CountDownLatch(1), allowResponses = new CountDownLatch(1);
        doAnswer(invocation -> {
            storing.countDown(); assertTrue(allowCommit.await(20, TimeUnit.SECONDS)); return invocation.callRealMethod();
        }).when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newFixedThreadPool(3);
        Future<ResponseEntity<Map>> upload = null;
        try {
            upload = pool.submit(() -> submit(studentToken, "first.pdf", "application/pdf", new byte[]{1, 2}));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            doAnswer(invocation -> {
                // Spring Boot spies a Spring Data JDK proxy with delegatesTo(...), so callRealMethod()
                // is unavailable; run the equivalent read in the request thread/transaction instead.
                Object emptyBeforeCommit = em.createQuery(
                                "select s from Submission s where s.assignmentId = :aid and s.studentId = :sid", Submission.class)
                        .setParameter("aid", assignment.getId()).setParameter("sid", student.getId())
                        .getResultList().stream().findFirst();
                studentRead.countDown(); assertTrue(allowResponses.await(20, TimeUnit.SECONDS)); return emptyBeforeCommit;
            }).when(submissions).findByAssignmentIdAndStudentId(assignment.getId(), student.getId());
            doAnswer(invocation -> {
                Object emptyBeforeCommit = em.createQuery(
                                "select s from Submission s where s.assignmentId = :aid", Submission.class)
                        .setParameter("aid", assignment.getId())
                        .getResultList();
                teacherRead.countDown(); assertTrue(allowResponses.await(20, TimeUnit.SECONDS)); return emptyBeforeCommit;
            }).when(submissions).findByAssignmentId(assignment.getId());
            Future<ResponseEntity<Map>> studentView = pool.submit(() -> readAssignment(studentToken));
            Future<ResponseEntity<Map[]>> teacherView = pool.submit(() -> {
                HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(teacherToken);
                return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submissions",
                        HttpMethod.GET, new HttpEntity<>(headers), Map[].class);
            });
            assertTrue(studentRead.await(10, TimeUnit.SECONDS));
            assertTrue(teacherRead.await(10, TimeUnit.SECONDS));
            allowCommit.countDown();
            assertEquals(HttpStatus.CREATED, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            assertFalse(processing.hasOnTime(assignment.getId(), student.getId(), deadline));
            allowResponses.countDown();
            assertEquals("PROCESSING", studentView.get(10, TimeUnit.SECONDS).getBody().get("studentStatus"));
            assertEquals("PROCESSING", teacherView.get(10, TimeUnit.SECONDS).getBody()[0].get("status"));
            assertEquals("SUBMITTED", readAssignment(studentToken).getBody().get("studentStatus"));
            HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(teacherToken);
            Map[] after = rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submissions",
                    HttpMethod.GET, new HttpEntity<>(headers), Map[].class).getBody();
            assertEquals("SUBMITTED", after[0].get("status"));
            assertEquals("first.pdf", after[0].get("filename"));
        } finally {
            allowCommit.countDown(); allowResponses.countDown();
            // Wait for the in-flight transaction to commit before teardown deletes rows,
            // otherwise the FK submission_assignment_id_fkey can fail and leave leftovers.
            if (upload != null) { try { upload.get(20, TimeUnit.SECONDS); } catch (Exception ignored) { } }
            pool.shutdownNow();
        }
    }

    @Test void pendingOnTimeFirstUploadShowsProcessingThenSubmitted() throws Exception {
        deadline = Instant.now().plusSeconds(8).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignment = assignments.saveAndFlush(assignment);
        doReturn(new SubmissionReceipt(deadline)).when(clock).capture();
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> { storing.countDown(); assertTrue(proceed.await(12, TimeUnit.SECONDS)); return invocation.callRealMethod(); })
                .when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<ResponseEntity<Map>> upload = pool.submit(() -> submit(studentToken, "work.pdf", "application/pdf", new byte[]{1}));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            long waitMillis = Math.max(1, Duration.between(Instant.now(), deadline).toMillis() + 25);
            Thread.sleep(waitMillis);
            assertTrue(Instant.now().isAfter(deadline));
            ResponseEntity<Map> pending = readAssignment(studentToken);
            assertEquals(HttpStatus.OK, pending.getStatusCode());
            assertEquals("PROCESSING", pending.getBody().get("studentStatus"));
            assertNull(pending.getBody().get("ownSubmission"));
            proceed.countDown();
            assertEquals(HttpStatus.CREATED, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals("SUBMITTED", readAssignment(studentToken).getBody().get("studentStatus"));
        } finally { proceed.countDown(); pool.shutdownNow(); }
    }

    @Test void multipartStartedBeforeDeadlineButCompletedAfterIsRejectedAndMissing() throws Exception {
        deadline = Instant.now().plusSeconds(4).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignment = assignments.saveAndFlush(assignment);
        String body = "--as05-boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"work.pdf\"\r\nContent-Type: application/pdf\r\n\r\n%PDF-test\r\n--as05-boundary--\r\n";
        byte[] bytes = body.getBytes(StandardCharsets.US_ASCII);
        String headers = "POST /api/v1/assignments/" + assignment.getId() + "/submission HTTP/1.1\r\n"
                + "Host: localhost\r\nAuthorization: Bearer " + studentToken + "\r\n"
                + "Content-Type: multipart/form-data; boundary=as05-boundary\r\n"
                + "Content-Length: " + bytes.length + "\r\nConnection: close\r\n\r\n";
        String response;
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(10000);
            socket.getOutputStream().write(headers.getBytes(StandardCharsets.US_ASCII));
            socket.getOutputStream().write(bytes, 0, bytes.length - 4);
            socket.getOutputStream().flush();
            assertTrue(Instant.now().isBefore(deadline));
            Thread.sleep(Math.max(1, Duration.between(Instant.now(), deadline).toMillis() + 25));
            socket.getOutputStream().write(bytes, bytes.length - 4, 4);
            socket.getOutputStream().flush();
            response = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        assertTrue(response.contains("400"), response);
        assertTrue(response.contains("DEADLINE_EXCEEDED"), response);
        assertTrue(submissions.findByAssignmentIdAndStudentId(assignment.getId(), student.getId()).isEmpty());
        assertEquals("MISSING", readAssignment(studentToken).getBody().get("studentStatus"));
    }

    @Test void missingOnlyAppliesToStudentsWhoJoinedByDeadline() {
        deadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignment = assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?", Timestamp.from(deadline.minusSeconds(1)), clazz.getId(), student.getId());
        members.saveAndFlush(new ClassMember(clazz.getId(), outsider.getId(), deadline.plusSeconds(1)));
        assertEquals("MISSING", readAssignment(studentToken).getBody().get("studentStatus"));
        assertNull(readAssignment(outsiderToken).getBody().get("studentStatus"));
    }

    @Test void clientSuppliedPastDateCannotBypassServerDeadline() {
        deadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline);
        assignment = assignments.saveAndFlush(assignment);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(studentToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("Date", "Wed, 01 Jan 2020 00:00:00 GMT");
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("clientTime", "2020-01-01T00:00:00Z");
        HttpHeaders part = new HttpHeaders(); part.setContentType(MediaType.APPLICATION_PDF);
        form.add("file", new HttpEntity<>(new ByteArrayResource(new byte[]{1}) {
            @Override public String getFilename() { return "work.pdf"; }
        }, part));
        ResponseEntity<Map> result = rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submission", new HttpEntity<>(form, headers), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("DEADLINE_EXCEEDED", result.getBody().get("errorCode"));
        assertTrue(submissions.findByAssignmentIdAndStudentId(assignment.getId(), student.getId()).isEmpty());
    }

    @Test void databaseFailureRemovesNewFile() throws Exception {
        Set<String> before;
        try (var files = Files.list(storage.storageDir())) {
            before = files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
        }
        doThrow(new DataIntegrityViolationException("simulated save failure")).when(submissions).saveAndFlush(any(Submission.class));
        assertEquals(HttpStatus.CONFLICT, submit(studentToken, "work.pdf", "application/pdf", new byte[]{1}).getStatusCode());
        Set<String> after;
        try (var files = Files.list(storage.storageDir())) {
            after = files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
        }
        assertEquals(before, after);
        assertTrue(submissions.findByAssignmentIdAndStudentId(assignment.getId(), student.getId()).isEmpty());
    }

    @Test void submissionSerializesAgainstLeaveAndTeacherRemoval() throws Exception {
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> { storing.countDown(); assertTrue(proceed.await(10, TimeUnit.SECONDS)); return invocation.callRealMethod(); })
                .when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            Future<ResponseEntity<Map>> upload = pool.submit(() -> submit(studentToken, "work.pdf", "application/pdf", new byte[]{1}));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            HttpHeaders studentHeaders = new HttpHeaders(); studentHeaders.setBearerAuth(studentToken);
            HttpHeaders teacherHeaders = new HttpHeaders(); teacherHeaders.setBearerAuth(teacherToken);
            Future<ResponseEntity<String>> leave = pool.submit(() -> rest.postForEntity("http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/leave", new HttpEntity<>(studentHeaders), String.class));
            Future<ResponseEntity<String>> remove = pool.submit(() -> rest.exchange("http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/members/" + student.getId(), HttpMethod.DELETE, new HttpEntity<>(teacherHeaders), String.class));
            Thread.sleep(250);
            assertFalse(leave.isDone());
            assertFalse(remove.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.CREATED, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.CONFLICT, leave.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.CONFLICT, remove.get(10, TimeUnit.SECONDS).getStatusCode());
            assertTrue(members.existsByClassIdAndStudentId(clazz.getId(), student.getId()));
        } finally { proceed.countDown(); pool.shutdownNow(); }
    }
}
