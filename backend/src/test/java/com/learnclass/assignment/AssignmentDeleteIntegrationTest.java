package com.learnclass.assignment;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.AllowedType;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.nio.file.Files;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AssignmentDeleteIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired SubmissionRepository submissions;
    @SpyBean AssignmentRepository assignments;
    @SpyBean FileStorageService storage;
    @Autowired JdbcTemplate jdbc;
    @PersistenceContext EntityManager entityManager;
    private User owner, outsider, student;
    private Clazz clazz;
    private String ownerToken, outsiderToken, studentToken;

    @BeforeEach void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        ownerToken = register("ado" + suffix, Role.TEACHER);
        outsiderToken = register("adt" + suffix, Role.TEACHER);
        studentToken = register("ads" + suffix, Role.STUDENT);
        owner = users.findByUsername("ado" + suffix).orElseThrow();
        outsider = users.findByUsername("adt" + suffix).orElseThrow();
        student = users.findByUsername("ads" + suffix).orElseThrow();
        clazz = classes.saveAndFlush(new Clazz("AS10 deletion", null, suffix.substring(0, 6).toUpperCase(), owner.getId()));
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(60)));
    }

    @AfterEach void tearDown() {
        reset(assignments, storage);
        if (clazz != null) {
            for (Assignment item : assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId())) {
                for (Submission submission : submissions.findByAssignmentId(item.getId())) storage.delete(submission.getStoredFilePath());
                jdbc.update("DELETE FROM submission WHERE assignment_id = ?", item.getId());
                storage.delete(item.getAttachmentStoredPath());
                assignments.deleteById(item.getId());
            }
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
            classes.deleteById(clazz.getId());
        }
        for (User user : new User[]{owner, outsider, student}) if (user != null) users.delete(user);
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "secret123", "secret123", "AS10 tester", role.name()));
        return auth.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private Assignment assignment(boolean published, boolean attachment) {
        var file = attachment ? storage.store(new MockMultipartFile("file", "question.pdf", "application/pdf", new byte[]{1, 2}), AllowedType.AS) : null;
        Assignment item = new Assignment(clazz.getId(), "AS10 assignment", "Instructions", Instant.now().plusSeconds(3600),
                file == null ? null : file.originalName(), file == null ? null : file.storedPath(), file == null ? null : file.size());
        if (published) item.publish();
        return assignments.saveAndFlush(item);
    }

    private <T> ResponseEntity<T> request(HttpMethod method, String path, String token, Class<T> type) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(headers), type);
    }

    @Test void onlyOwnerCanDeleteAndMissingReturns404() {
        Assignment item = assignment(true, false);
        String path = "/assignments/" + item.getId();
        assertEquals(HttpStatus.UNAUTHORIZED, request(HttpMethod.DELETE, path, null, Map.class).getStatusCode());
        for (String token : new String[]{outsiderToken, studentToken}) {
            assertEquals(HttpStatus.FORBIDDEN, request(HttpMethod.DELETE, path, token, Map.class).getStatusCode());
        }
        assertTrue(assignments.existsById(item.getId()));
        assertEquals(HttpStatus.NO_CONTENT, request(HttpMethod.DELETE, path, ownerToken, Void.class).getStatusCode());
        assertFalse(assignments.existsById(item.getId()));
        assertEquals(HttpStatus.NOT_FOUND, request(HttpMethod.DELETE, path, ownerToken, Map.class).getStatusCode());
    }

    @Test void ungradedAndZeroGradedSubmissionBlockDeletion() throws Exception {
        Assignment item = assignment(true, true);
        var file = storage.store(new MockMultipartFile("file", "answer.pdf", "application/pdf", new byte[]{3, 4}), AllowedType.AS);
        Submission submission = submissions.saveAndFlush(new Submission(item.getId(), student.getId(), file, Instant.now()));
        for (boolean graded : new boolean[]{false, true}) {
            if (graded) jdbc.update("UPDATE submission SET score = 0, graded_at = now() WHERE id = ?", submission.getId());
            ResponseEntity<Map> response = request(HttpMethod.DELETE, "/assignments/" + item.getId(), ownerToken, Map.class);
            assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
            assertEquals("ASSIGNMENT_HAS_SUBMISSIONS", response.getBody().get("errorCode"));
            assertTrue(assignments.existsById(item.getId()));
            assertTrue(submissions.existsById(submission.getId()));
            assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(storage.storageDir().resolve(item.getAttachmentStoredPath())));
            assertArrayEquals(new byte[]{3, 4}, Files.readAllBytes(storage.storageDir().resolve(file.storedPath())));
        }
    }

    private ResponseEntity<Map> upload(Long assignmentId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(studentToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new HttpEntity<>(new ByteArrayResource(new byte[]{3, 4}) {
            @Override public String getFilename() { return "answer.pdf"; }
        }, fileHeaders));
        return rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignmentId + "/submission",
                new HttpEntity<>(form, headers), Map.class);
    }

    private void awaitAssignmentLockWait() throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < until) {
            if (Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM pg_stat_activity "
                    + "WHERE datname = current_database() AND pid <> pg_backend_pid() "
                    + "AND wait_event_type = 'Lock' AND query ILIKE '%assignment%')", Boolean.class))) return;
            Thread.sleep(25);
        }
        fail("The competing request did not reach the Assignment row lock");
    }

    @Test void firstSubmissionCommitWinsAgainstDeletion() throws Exception {
        Assignment item = assignment(true, false);
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            storing.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            return invocation.callRealMethod();
        }).when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> upload = pool.submit(() -> upload(item.getId()));
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> deletion = pool.submit(() -> request(HttpMethod.DELETE,
                    "/assignments/" + item.getId(), ownerToken, Map.class));
            awaitAssignmentLockWait();
            assertFalse(deletion.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.CREATED, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            ResponseEntity<Map> denied = deletion.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CONFLICT, denied.getStatusCode());
            assertEquals("ASSIGNMENT_HAS_SUBMISSIONS", denied.getBody().get("errorCode"));
            assertTrue(assignments.existsById(item.getId()));
            var saved = submissions.findByAssignmentId(item.getId());
            assertEquals(1, saved.size());
            assertArrayEquals(new byte[]{3, 4}, Files.readAllBytes(storage.storageDir().resolve(saved.get(0).getStoredFilePath())));
        } finally {
            proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test void deletionCommitWinsAgainstFirstSubmissionWithoutOrphans() throws Exception {
        Assignment item = assignment(true, false);
        CountDownLatch deleting = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            deleting.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            entityManager.flush(); return null;
        }).when(assignments).flush();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Void>> deletion = pool.submit(() -> request(HttpMethod.DELETE,
                    "/assignments/" + item.getId(), ownerToken, Void.class));
            assertTrue(deleting.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> upload = pool.submit(() -> upload(item.getId()));
            awaitAssignmentLockWait();
            assertFalse(upload.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.NO_CONTENT, deletion.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.NOT_FOUND, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            assertFalse(assignments.existsById(item.getId()));
            assertTrue(submissions.findByAssignmentId(item.getId()).isEmpty());
            verify(storage, never()).store(any(), eq(AllowedType.AS));
        } finally {
            proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test void draftAndPublishedDeletionRevokeAttachmentOnlyAfterCommit() throws Exception {
        for (boolean published : new boolean[]{false, true}) {
            Assignment item = assignment(published, true);
            var cleanupObserved = new java.util.concurrent.atomic.AtomicBoolean();
            doAnswer(invocation -> {
                assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM assignment WHERE id = ?", Integer.class, item.getId()));
                cleanupObserved.set(true);
                return invocation.callRealMethod();
            }).when(storage).delete(item.getAttachmentStoredPath());
            String path = "/assignments/" + item.getId();
            assertEquals(HttpStatus.NO_CONTENT, request(HttpMethod.DELETE, path, ownerToken, Void.class).getStatusCode());
            assertTrue(cleanupObserved.get(), "attachment cleanup must run after the DB delete commits");
            assertFalse(Files.exists(storage.storageDir().resolve(item.getAttachmentStoredPath())));
            assertEquals(HttpStatus.NOT_FOUND, request(HttpMethod.GET, path, ownerToken, Map.class).getStatusCode());
            assertEquals(HttpStatus.NOT_FOUND, request(HttpMethod.GET, path + "/attachment/download", ownerToken, Map.class).getStatusCode());
            assertEquals(HttpStatus.NOT_FOUND, request(HttpMethod.GET, path + "/attachment/download", studentToken, Map.class).getStatusCode());
            Map[] remaining = request(HttpMethod.GET, "/classes/" + clazz.getId() + "/assignments", ownerToken, Map[].class).getBody();
            assertTrue(java.util.Arrays.stream(remaining).noneMatch(row -> ((Number) row.get("id")).longValue() == item.getId()));
        }
    }

    @Test void failedDeletionKeepsAssignmentMetadataAndAttachment() throws Exception {
        Assignment item = assignment(true, true);
        doThrow(new DataIntegrityViolationException("simulated AS10 deletion failure")).when(assignments).flush();
        ResponseEntity<Map> failed = request(HttpMethod.DELETE, "/assignments/" + item.getId(), ownerToken, Map.class);
        assertEquals(HttpStatus.CONFLICT, failed.getStatusCode());
        Assignment saved = assignments.findById(item.getId()).orElseThrow();
        assertEquals(item.getAttachmentStoredPath(), saved.getAttachmentStoredPath());
        assertEquals(item.getTitle(), saved.getTitle());
        verify(storage, never()).delete(item.getAttachmentStoredPath());
        assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(storage.storageDir().resolve(item.getAttachmentStoredPath())));
        ResponseEntity<byte[]> download = request(HttpMethod.GET, "/assignments/" + item.getId() + "/attachment/download", ownerToken, byte[].class);
        assertEquals(HttpStatus.OK, download.getStatusCode());
        assertArrayEquals(new byte[]{1, 2}, download.getBody());
    }
}
