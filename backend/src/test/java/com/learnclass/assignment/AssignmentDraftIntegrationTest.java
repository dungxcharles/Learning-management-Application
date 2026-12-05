package com.learnclass.assignment;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import com.learnclass.storage.FileStorageService;
import com.learnclass.storage.AllowedType;
import org.springframework.mock.web.MockMultipartFile;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import java.util.Map;
import java.util.UUID;
import java.nio.file.Files;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.concurrent.*;
import java.math.BigDecimal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.servlet.multipart.max-file-size=11MB", "spring.servlet.multipart.max-request-size=12MB"})
class AssignmentDraftIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @SpyBean AssignmentRepository assignments;
    @SpyBean FileStorageService storage;
    @SpyBean SubmissionRepository submissions;
    @PersistenceContext EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;

    private User owner, other, student;
    private User otherStudent;
    private Clazz clazz;
    private String ownerToken, otherToken, studentToken;

    @BeforeEach
    void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        ownerToken = register("aso" + suffix, Role.TEACHER);
        otherToken = register("ast" + suffix, Role.TEACHER);
        studentToken = register("ass" + suffix, Role.STUDENT);
        owner = users.findByUsername("aso" + suffix).orElseThrow();
        other = users.findByUsername("ast" + suffix).orElseThrow();
        student = users.findByUsername("ass" + suffix).orElseThrow();
        clazz = classes.saveAndFlush(new Clazz("Assignment test", null,
                suffix.substring(0, 6).toUpperCase(), owner.getId()));
    }

    @AfterEach
    void tearDown() {
        reset(assignments);
        reset(storage, submissions);
        if (clazz != null) {
            var saved = assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId());
            for (Assignment assignment : saved) {
                jdbc.queryForList("SELECT stored_file_path FROM submission WHERE assignment_id = ?", String.class,
                        assignment.getId()).forEach(storage::delete);
                jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignment.getId());
            }
            for (Assignment assignment : saved) storage.delete(assignment.getAttachmentStoredPath());
            assignments.deleteAll(saved);
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
            classes.deleteById(clazz.getId());
        }
        if (owner != null) users.delete(owner);
        if (other != null) users.delete(other);
        if (student != null) users.delete(student);
        if (otherStudent != null) users.delete(otherStudent);
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "secret123", "secret123", "Assignment tester", role.name()));
        return auth.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private ResponseEntity<Map> create(String token, String title) {
        return create(token, title, null, null, null);
    }

    private ResponseEntity<Map> create(String token, String title, String filename, String mime, byte[] bytes) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        if (token != null) headers.setBearerAuth(token);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        if (title != null) form.add("title", title);
        else form.add("instructions", "optional");
        if (filename != null) {
            HttpHeaders partHeaders = new HttpHeaders();
            partHeaders.setContentType(MediaType.parseMediaType(mime));
            form.add("file", new HttpEntity<>(new ByteArrayResource(bytes) {
                @Override public String getFilename() { return filename; }
            }, partHeaders));
        }
        return rest.postForEntity("http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/assignments",
                new HttpEntity<>(form, headers), Map.class);
    }

    private ResponseEntity<Map> update(long id, String token, String title, String instructions, Instant deadline,
                                       String filename, byte[] bytes, boolean removeAttachment) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        if (token != null) headers.setBearerAuth(token);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        if (title != null) form.add("title", title);
        if (instructions != null) form.add("instructions", instructions);
        if (deadline != null) form.add("deadline", deadline.toString());
        if (removeAttachment) form.add("removeAttachment", "true");
        if (filename != null) {
            HttpHeaders partHeaders = new HttpHeaders();
            partHeaders.setContentType(MediaType.APPLICATION_PDF);
            form.add("file", new HttpEntity<>(new ByteArrayResource(bytes) {
                @Override public String getFilename() { return filename; }
            }, partHeaders));
        }
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + id, HttpMethod.PUT,
                new HttpEntity<>(form, headers), Map.class);
    }

    @Test
    void titleOnlyCreatesDraftBelongingToClass() {
        ResponseEntity<Map> response = create(ownerToken, "  Draft title  ");
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Draft title", response.getBody().get("title"));
        assertEquals("DRAFT", response.getBody().get("status"));
        assertNull(response.getBody().get("instructions"));
        assertNull(response.getBody().get("deadline"));
        Assignment saved = assignments.findById(((Number) response.getBody().get("id")).longValue()).orElseThrow();
        assertEquals(clazz.getId(), saved.getClassId());
        assertEquals(AssignmentStatus.DRAFT, saved.getStatus());
    }

    @Test
    void accessAndValidationUseStandardErrors() {
        assertEquals(HttpStatus.UNAUTHORIZED, create(null, "Draft").getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, create(studentToken, "Draft").getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, create(otherToken, "Draft").getStatusCode());
        ResponseEntity<Map> invalid = create(ownerToken, " x ");
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals("VALIDATION_ERROR", invalid.getBody().get("errorCode"));
        assertTrue(((Map<?, ?>) invalid.getBody().get("fieldErrors")).containsKey("title"));
        assertTrue(assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId()).isEmpty());
    }

    @Test
    void optionalAttachmentAcceptsPdfAndDocxAndRejectsInvalidFiles() throws Exception {
        for (String[] item : new String[][] {{"lesson.pdf", "application/pdf"},
                {"lesson.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"}}) {
            var response = create(ownerToken, "Valid draft", item[0], item[1], new byte[] {1, 2, 3});
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(item[0], response.getBody().get("attachmentOriginalName"));
            Assignment saved = assignments.findById(((Number) response.getBody().get("id")).longValue()).orElseThrow();
            assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(storage.storageDir().resolve(saved.getAttachmentStoredPath())));
        }
        var txt = create(ownerToken, "Invalid draft", "bad.txt", "text/plain", new byte[] {1});
        assertEquals(HttpStatus.BAD_REQUEST, txt.getStatusCode());
        assertEquals("VALIDATION_ERROR", txt.getBody().get("errorCode"));
        assertTrue(((Map<?, ?>) txt.getBody().get("fieldErrors")).containsKey("file"));
        assertEquals(HttpStatus.BAD_REQUEST, create(ownerToken, "Invalid draft", "empty.pdf", "application/pdf", new byte[0]).getStatusCode());
        var large = create(ownerToken, "Invalid draft", "large.pdf", "application/pdf", new byte[10 * 1024 * 1024 + 1]);
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, large.getStatusCode());
        assertEquals("PAYLOAD_TOO_LARGE", large.getBody().get("errorCode"));
        assertEquals(2, assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId()).size());
    }

    @Test
    void failedDatabaseSaveRemovesNewFile() throws Exception {
        Set<String> before;
        try (var paths = Files.list(storage.storageDir())) {
            before = paths.map(path -> path.getFileName().toString()).collect(Collectors.toSet());
        }
        doThrow(new DataIntegrityViolationException("simulated database failure"))
                .when(assignments).saveAndFlush(any(Assignment.class));
        var response = create(ownerToken, "Failed draft", "lesson.pdf", "application/pdf", new byte[] {1});
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        try (var paths = Files.list(storage.storageDir())) {
            assertEquals(before, paths.map(path -> path.getFileName().toString()).collect(Collectors.toSet()));
        }
        assertTrue(assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId()).isEmpty());
    }

    @Test
    void ownerCanReloadDraftAndOtherUsersCannotReadIt() {
        var created = create(ownerToken, "Reload draft", "lesson.pdf", "application/pdf", new byte[] {1, 2});
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        long id = ((Number) created.getBody().get("id")).longValue();
        String url = "http://localhost:" + port + "/api/v1/assignments/" + id;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(ownerToken);
        var detail = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, detail.getStatusCode());
        assertEquals("Reload draft", detail.getBody().get("title"));
        assertEquals("lesson.pdf", detail.getBody().get("attachmentOriginalName"));
        assertFalse(detail.getBody().containsKey("attachmentStoredPath"));
        var list = rest.exchange("http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/assignments",
                HttpMethod.GET, new HttpEntity<>(headers), java.util.List.class);
        assertEquals(HttpStatus.OK, list.getStatusCode());
        assertEquals(1, list.getBody().size());
        headers.setBearerAuth(studentToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, rest.getForEntity(url, Map.class).getStatusCode());
    }

    @Test
    void publishRequiresOwnerAndValidDraftAndDoesNotNeedAttachment() {
        var incomplete = assignments.saveAndFlush(new Assignment(clazz.getId(), "Draft assignment", null, null, null, null, null));
        String url = "http://localhost:" + port + "/api/v1/assignments/" + incomplete.getId() + "/publish";
        HttpHeaders headers = new HttpHeaders();
        assertEquals(HttpStatus.UNAUTHORIZED, rest.postForEntity(url, new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(studentToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.postForEntity(url, new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.postForEntity(url, new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(ownerToken);
        var invalid = rest.postForEntity(url, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals("VALIDATION_ERROR", invalid.getBody().get("errorCode"));
        assertTrue(((Map<?, ?>) invalid.getBody().get("fieldErrors")).keySet().containsAll(java.util.Set.of("instructions", "deadline")));
        assertEquals(AssignmentStatus.DRAFT, assignments.findById(incomplete.getId()).orElseThrow().getStatus());

        var ready = assignments.saveAndFlush(new Assignment(clazz.getId(), "Ready assignment", "Do the work",
                java.time.Instant.now().plusSeconds(3600), null, null, null));
        String readyUrl = "http://localhost:" + port + "/api/v1/assignments/" + ready.getId() + "/publish";
        var result = rest.postForEntity(readyUrl, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("PUBLISHED", result.getBody().get("status"));
        assertEquals(AssignmentStatus.PUBLISHED, assignments.findById(ready.getId()).orElseThrow().getStatus());
        assertEquals(HttpStatus.CONFLICT, rest.postForEntity(readyUrl, new HttpEntity<>(headers), Map.class).getStatusCode());
    }

    @Test
    void studentListShowsOnlyPublishedAssignments() {
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), java.time.Instant.now()));
        var draft = assignments.saveAndFlush(new Assignment(clazz.getId(), "Visible after publish", "Instructions",
                java.time.Instant.now().plusSeconds(3600), null, null, null));
        String url = "http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/assignments";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(studentToken);
        var before = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), java.util.List.class);
        assertEquals(HttpStatus.OK, before.getStatusCode());
        assertTrue(before.getBody().isEmpty());
        headers.setBearerAuth(ownerToken);
        assertEquals(HttpStatus.OK, rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + draft.getId() + "/publish",
                new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(studentToken);
        var after = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), java.util.List.class);
        assertEquals(HttpStatus.OK, after.getStatusCode());
        assertEquals(1, after.getBody().size());
        assertEquals("PUBLISHED", ((Map<?, ?>) after.getBody().get(0)).get("status"));
        headers.setBearerAuth(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getStatusCode());
    }

    @Test
    void studentDetailOnlyContainsOwnSubmission() {
        String otherUsername = "asa" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String otherStudentToken = register(otherUsername, Role.STUDENT);
        otherStudent = users.findByUsername(otherUsername).orElseThrow();
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), java.time.Instant.now()));
        members.saveAndFlush(new ClassMember(clazz.getId(), otherStudent.getId(), java.time.Instant.now()));
        var attachment = storage.store(new MockMultipartFile("file", "question.pdf", "application/pdf", new byte[]{7}), AllowedType.AS);
        Assignment draft = assignments.saveAndFlush(new Assignment(clazz.getId(), "Private assignment", "Instructions",
                java.time.Instant.now().plusSeconds(3600), attachment.originalName(), attachment.storedPath(), attachment.size()));
        String url = "http://localhost:" + port + "/api/v1/assignments/" + draft.getId();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(studentToken);
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(ownerToken);
        assertEquals(HttpStatus.OK, rest.postForEntity(url + "/publish", new HttpEntity<>(headers), Map.class).getStatusCode());
        jdbc.update("INSERT INTO submission (assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at) VALUES (?, ?, ?, ?, ?, ?, now())",
                draft.getId(), otherStudent.getId(), "student-a-private.pdf", "fixture-private", "application/pdf", 1);
        headers.setBearerAuth(studentToken);
        var responseB = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, responseB.getStatusCode());
        assertEquals("Instructions", responseB.getBody().get("instructions"));
        assertEquals("question.pdf", responseB.getBody().get("attachmentOriginalName"));
        assertNotNull(responseB.getBody().get("deadline"));
        assertEquals("NOT_SUBMITTED", responseB.getBody().get("studentStatus"));
        assertNull(responseB.getBody().get("ownSubmission"));
        assertFalse(responseB.getBody().toString().contains("student-a-private"));
        headers.setBearerAuth(otherStudentToken);
        var responseA = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals("SUBMITTED", responseA.getBody().get("studentStatus"));
        assertEquals("student-a-private.pdf", ((Map<?, ?>) responseA.getBody().get("ownSubmission")).get("originalFileName"));
        assertFalse(responseA.getBody().toString().contains("fixture-private"));
    }

    @Test
    void attachmentDownloadRespectsMembershipAndPublication() {
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), java.time.Instant.now()));
        var file = storage.store(new MockMultipartFile("file", "đề-bài.pdf", "application/pdf", new byte[]{4, 5, 6}), AllowedType.AS);
        var draft = assignments.saveAndFlush(new Assignment(clazz.getId(), "File assignment", "Instructions",
                java.time.Instant.now().plusSeconds(3600), file.originalName(), file.storedPath(), file.size()));
        String url = "http://localhost:" + port + "/api/v1/assignments/" + draft.getId() + "/attachment/download";
        HttpHeaders headers = new HttpHeaders();
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class).getStatusCode());
        headers.setBearerAuth(studentToken);
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class).getStatusCode());
        headers.setBearerAuth(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class).getStatusCode());
        headers.setBearerAuth(ownerToken);
        assertEquals(HttpStatus.OK, rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + draft.getId() + "/publish", new HttpEntity<>(headers), Map.class).getStatusCode());
        headers.setBearerAuth(studentToken);
        var result = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertArrayEquals(new byte[]{4, 5, 6}, result.getBody());
        assertTrue(result.getHeaders().getFirst("Content-Disposition").contains("filename*=UTF-8''"));
    }

    @Test
    void titleOnlyDraftCanBeUpdatedAndPublishedWithoutAttachment() {
        var created = create(ownerToken, "Title only draft");
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        long id = ((Number) created.getBody().get("id")).longValue();
        String url = "http://localhost:" + port + "/api/v1/assignments/" + id;
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("title", "Title only draft");
        form.add("instructions", "Complete this assignment");
        form.add("deadline", java.time.Instant.now().plusSeconds(3600).toString());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class).getStatusCode());
        headers.setBearerAuth(studentToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class).getStatusCode());
        headers.setBearerAuth(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class).getStatusCode());
        headers.setBearerAuth(ownerToken);
        var updated = rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class);
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertEquals("DRAFT", updated.getBody().get("status"));
        assertEquals("Complete this assignment", updated.getBody().get("instructions"));
        assertNull(updated.getBody().get("attachmentOriginalName"));
        headers.setContentType(null);
        var published = rest.postForEntity(url + "/publish", new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, published.getStatusCode());
        assertEquals("PUBLISHED", published.getBody().get("status"));
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        assertEquals(HttpStatus.OK, rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class).getStatusCode());
    }

    @Test
    void pdfAndDocxDraftsCanBeCompletedAndPublished() {
        for (String[] file : new String[][] {{"question.pdf", "application/pdf"},
                {"question.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"}}) {
            var created = create(ownerToken, "Draft with attachment", file[0], file[1], new byte[] {4, 5, 6});
            assertEquals(HttpStatus.CREATED, created.getStatusCode());
            long id = ((Number) created.getBody().get("id")).longValue();
            String url = "http://localhost:" + port + "/api/v1/assignments/" + id;
            MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
            form.add("title", "Draft with attachment");
            form.add("instructions", "Read the attached question");
            form.add("deadline", java.time.Instant.now().plusSeconds(3600).toString());
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(ownerToken);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            var updated = rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class);
            assertEquals(HttpStatus.OK, updated.getStatusCode());
            assertEquals(file[0], updated.getBody().get("attachmentOriginalName"));
            headers.setContentType(null);
            var published = rest.postForEntity(url + "/publish", new HttpEntity<>(headers), Map.class);
            assertEquals(HttpStatus.OK, published.getStatusCode());
            assertEquals("PUBLISHED", published.getBody().get("status"));
            assertEquals(file[0], published.getBody().get("attachmentOriginalName"));
        }
    }

    @Test
    void publishedWithoutSubmissionsAllowsFullEditAndAttachmentRemoval() throws Exception {
        var oldFile = storage.store(new MockMultipartFile("file", "old.pdf", "application/pdf", new byte[]{1}), AllowedType.AS);
        Instant originalDeadline = Instant.now().plusSeconds(3600);
        Assignment assignment = new Assignment(clazz.getId(), "Original title", "Original instructions", originalDeadline,
                oldFile.originalName(), oldFile.storedPath(), oldFile.size());
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        long id = assignment.getId();

        assertEquals(HttpStatus.UNAUTHORIZED, update(id, null, "Edited title", "Edited instructions", null,
                null, null, false).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, update(id, studentToken, "Edited title", "Edited instructions", null,
                null, null, false).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, update(id, otherToken, "Edited title", "Edited instructions", null,
                null, null, false).getStatusCode());

        Instant extended = Instant.now().plusSeconds(7200).truncatedTo(ChronoUnit.MICROS);
        var changed = update(id, ownerToken, "Edited title", "Edited instructions", extended,
                "new.pdf", new byte[]{2, 3}, false);
        assertEquals(HttpStatus.OK, changed.getStatusCode());
        assertEquals("Edited title", changed.getBody().get("title"));
        assertEquals("Edited instructions", changed.getBody().get("instructions"));
        assertEquals("new.pdf", changed.getBody().get("attachmentOriginalName"));
        assertFalse(Files.exists(storage.storageDir().resolve(oldFile.storedPath())));
        String newPath = assignments.findById(id).orElseThrow().getAttachmentStoredPath();
        assertArrayEquals(new byte[]{2, 3}, Files.readAllBytes(storage.storageDir().resolve(newPath)));

        var removed = update(id, ownerToken, "Edited title", "Edited instructions", extended,
                null, null, true);
        assertEquals(HttpStatus.OK, removed.getStatusCode());
        assertNull(removed.getBody().get("attachmentOriginalName"));
        assertNull(assignments.findById(id).orElseThrow().getAttachmentStoredPath());
        assertFalse(Files.exists(storage.storageDir().resolve(newPath)));

        var invalidDeadline = update(id, ownerToken, "Edited title", "Edited instructions", Instant.now().minusSeconds(10),
                null, null, false);
        assertEquals(HttpStatus.BAD_REQUEST, invalidDeadline.getStatusCode());
        assertEquals(extended, assignments.findById(id).orElseThrow().getDeadline());
    }

    @Test
    void failedPublishedAttachmentReplaceKeepsOldFile() throws Exception {
        var oldFile = storage.store(new MockMultipartFile("file", "old.pdf", "application/pdf", new byte[]{4}), AllowedType.AS);
        Assignment assignment = new Assignment(clazz.getId(), "Original title", "Original instructions",
                Instant.now().plusSeconds(3600), oldFile.originalName(), oldFile.storedPath(), oldFile.size());
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        long id = assignment.getId();
        Set<String> before;
        try (var paths = Files.list(storage.storageDir())) {
            before = paths.map(path -> path.getFileName().toString()).collect(Collectors.toSet());
        }
        doThrow(new DataIntegrityViolationException("simulated database failure"))
                .when(assignments).saveAndFlush(any(Assignment.class));
        var response = update(id, ownerToken, "Original title", "Original instructions", null,
                "new.pdf", new byte[]{5}, false);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertArrayEquals(new byte[]{4}, Files.readAllBytes(storage.storageDir().resolve(oldFile.storedPath())));
        try (var paths = Files.list(storage.storageDir())) {
            assertEquals(before, paths.map(path -> path.getFileName().toString()).collect(Collectors.toSet()));
        }
    }

    @Test
    void createdDeadlineMatchesPersistedValueAtSubMicrosecondInputPrecision() {
        Instant preciseDeadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS).plusNanos(123456789);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(ownerToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("title", "Precise draft");
        form.add("deadline", preciseDeadline.toString());
        var created = rest.postForEntity("http://localhost:" + port + "/api/v1/classes/" + clazz.getId() + "/assignments",
                new HttpEntity<>(form, headers), Map.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        long id = ((Number) created.getBody().get("id")).longValue();
        assertEquals(Instant.parse((String) created.getBody().get("deadline")), assignments.findById(id).orElseThrow().getDeadline());
    }

    @Test
    void gradingRejectsPendingReplacementThenStaleFileAndAcceptsReloadedCurrentFile() throws Exception {
        Instant deadline = Instant.now().plusSeconds(8).truncatedTo(ChronoUnit.MICROS);
        Assignment assignment = reviewPublishedAssignment(deadline);
        var original = storage.store(new MockMultipartFile("file", "original.pdf", "application/pdf", new byte[]{1}), AllowedType.AS);
        Submission opened = submissions.saveAndFlush(new Submission(assignment.getId(), student.getId(), original,
                Instant.now().minusSeconds(1).truncatedTo(ChronoUnit.MICROS)));
        HttpHeaders teacherHeaders = new HttpHeaders();
        teacherHeaders.setBearerAuth(ownerToken);
        String downloadUrl = "http://localhost:" + port + "/api/v1/submissions/" + opened.getId() + "/download";
        var fileA = rest.exchange(downloadUrl, HttpMethod.GET, new HttpEntity<>(teacherHeaders), byte[].class);
        assertEquals(HttpStatus.OK, fileA.getStatusCode());
        assertEquals(SubmissionFileVersion.of(opened), fileA.getHeaders().getFirst("X-Submission-File-Version"));
        CountDownLatch copying = new CountDownLatch(1), release = new CountDownLatch(1);
        doAnswer(invocation -> {
            copying.countDown();
            assertTrue(release.await(20, TimeUnit.SECONDS));
            return invocation.callRealMethod();
        }).when(storage).store(any(), eq(AllowedType.AS));
        HttpHeaders uploadHeaders = new HttpHeaders();
        uploadHeaders.setBearerAuth(studentToken);
        uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new HttpEntity<>(new ByteArrayResource(new byte[]{2, 3}) {
            @Override public String getFilename() { return "replacement.pdf"; }
        }, fileHeaders));
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<ResponseEntity<Map>> upload = pool.submit(() -> rest.exchange(
                    "http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submission",
                    HttpMethod.POST, new HttpEntity<>(form, uploadHeaders), Map.class));
            assertTrue(copying.await(10, TimeUnit.SECONDS));
            while (!Instant.now().isAfter(deadline)) Thread.sleep(20);
            var pending = reviewGrade(opened);
            assertEquals(HttpStatus.CONFLICT, pending.getStatusCode());
            assertEquals("SUBMISSION_PROCESSING", pending.getBody().get("errorCode"));
            assertFalse(upload.isDone());
            release.countDown();
            assertEquals(HttpStatus.OK, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            var stale = reviewGrade(opened);
            assertEquals(HttpStatus.CONFLICT, stale.getStatusCode());
            assertEquals("SUBMISSION_CHANGED", stale.getBody().get("errorCode"));
            Submission current = submissions.findById(opened.getId()).orElseThrow();
            assertNull(current.getScore());
            var fileB = rest.exchange(downloadUrl, HttpMethod.GET, new HttpEntity<>(teacherHeaders), byte[].class);
            assertEquals(HttpStatus.OK, fileB.getStatusCode());
            assertArrayEquals(new byte[]{2, 3}, fileB.getBody());
            assertEquals(SubmissionFileVersion.of(current), fileB.getHeaders().getFirst("X-Submission-File-Version"));
            assertEquals(HttpStatus.OK, reviewGrade(current).getStatusCode());
            assertEquals(0, submissions.findById(current.getId()).orElseThrow().getScore().compareTo(BigDecimal.ZERO));
            assertFalse(Files.exists(storage.storageDir().resolve(original.storedPath())));
        } finally { release.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS)); }
    }

    @Test
    void failedGradeUpdateRollsBackScoreFeedbackAndTimeAfterDatabaseFlush() throws Exception {
        Instant deadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        Assignment assignment = reviewPublishedAssignment(deadline);
        var file = storage.store(new MockMultipartFile("file", "review.pdf", "application/pdf", new byte[]{1, 2}), AllowedType.AS);
        Submission submission = new Submission(assignment.getId(), student.getId(), file, deadline.minusSeconds(1));
        Instant oldGradedAt = deadline.plusSeconds(1);
        submission.grade(new BigDecimal("8.50"), "Before failure", oldGradedAt);
        submission = submissions.saveAndFlush(submission);
        doAnswer(invocation -> {
            entityManager.flush();
            throw new DataIntegrityViolationException("simulated failure after grade update was flushed");
        }).when(submissions).saveAndFlush(any(Submission.class));
        assertEquals(HttpStatus.CONFLICT, reviewGrade(submission).getStatusCode());
        Submission after = submissions.findById(submission.getId()).orElseThrow();
        assertEquals(new BigDecimal("8.50"), after.getScore());
        assertEquals("Before failure", after.getFeedback());
        assertEquals(oldGradedAt, after.getGradedAt());
        assertEquals(SubmissionFileVersion.of(submission), SubmissionFileVersion.of(after));
        assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(storage.storageDir().resolve(after.getStoredFilePath())));
    }

    @Test
    void returnedDeadlineCanBeReusedAfterSubmissionWithoutFalseShorteningConflict() {
        Assignment assignment = new Assignment(clazz.getId(), "Original title", "Original instructions",
                Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS), null, null, null);
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        Instant preciseDeadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS).plusNanos(123456789);
        var edited = update(assignment.getId(), ownerToken, "Precise deadline", "Original instructions",
                preciseDeadline, null, null, false);
        assertEquals(HttpStatus.OK, edited.getStatusCode());
        Instant returnedDeadline = Instant.parse((String) edited.getBody().get("deadline"));
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(60)));
        var file = storage.store(new MockMultipartFile("file", "student.pdf", "application/pdf", new byte[]{1}), AllowedType.AS);
        jdbc.update("INSERT INTO submission (assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at) VALUES (?, ?, ?, ?, ?, ?, now())",
                assignment.getId(), student.getId(), file.originalName(), file.storedPath(), file.contentType(), file.size());
        var titleOnly = update(assignment.getId(), ownerToken, "Title correction", "Original instructions",
                returnedDeadline, null, null, false);
        assertEquals(HttpStatus.OK, titleOnly.getStatusCode(), "Reusing the deadline returned by the server must not look like shortening");
        assertEquals(returnedDeadline, assignments.findById(assignment.getId()).orElseThrow().getDeadline());
    }

    @Test
    void staleEditCannotChangeLockedFieldsAndZeroGradeLocksDeadline() {
        Instant deadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        var attachment = storage.store(new MockMultipartFile("file", "question.pdf", "application/pdf", new byte[]{8}), AllowedType.AS);
        Assignment assignment = new Assignment(clazz.getId(), "Original title", "Original instructions",
                deadline, attachment.originalName(), attachment.storedPath(), attachment.size());
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        long id = assignment.getId();
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(60)));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(ownerToken);
        var openedBeforeSubmission = rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + id,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, openedBeforeSubmission.getStatusCode());
        jdbc.update("INSERT INTO submission (assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at) VALUES (?, ?, ?, ?, ?, ?, now())",
                id, student.getId(), "student.pdf", "fixture-as09", "application/pdf", 1);

        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Edited title", "Changed instructions", deadline,
                null, null, false).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Edited title", "", deadline,
                null, null, false).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Edited title", "Original instructions", deadline,
                "changed.pdf", new byte[]{6}, false).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Edited title", "Original instructions", deadline,
                null, null, true).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Edited title", "Original instructions",
                deadline.minusSeconds(60), null, null, false).getStatusCode());
        assertEquals("Original title", assignments.findById(id).orElseThrow().getTitle());
        assertEquals("Original instructions", assignments.findById(id).orElseThrow().getInstructions());
        assertEquals(deadline, assignments.findById(id).orElseThrow().getDeadline());

        Instant extended = deadline.plusSeconds(3600);
        assertEquals(HttpStatus.OK, update(id, ownerToken, "Fixed title", "Original instructions", extended,
                null, null, false).getStatusCode());
        jdbc.update("UPDATE submission SET score = 0, graded_at = now() WHERE assignment_id = ?", id);
        assertEquals(HttpStatus.CONFLICT, update(id, ownerToken, "Fixed title", "Original instructions",
                extended.plusSeconds(3600), null, null, false).getStatusCode());
        assertEquals(HttpStatus.OK, update(id, ownerToken, "Corrected title", "Original instructions", extended,
                null, null, false).getStatusCode());
        assertEquals(extended, assignments.findById(id).orElseThrow().getDeadline());
    }

    @Test
    void extensionAfterExpiryReopensSubmissionAndRecomputesEligibility() {
        String username = "asn" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String newcomerToken = register(username, Role.STUDENT);
        otherStudent = users.findByUsername(username).orElseThrow();
        Instant oldDeadline = Instant.now().minusSeconds(3600);
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), oldDeadline.minusSeconds(60)));
        members.saveAndFlush(new ClassMember(clazz.getId(), otherStudent.getId(), oldDeadline.plusSeconds(60)));
        Assignment assignment = new Assignment(clazz.getId(), "Expired assignment", "Original instructions",
                oldDeadline, null, null, null);
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        long id = assignment.getId();
        jdbc.update("INSERT INTO submission (assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, student.getId(), "student.pdf", "fixture-as09", "application/pdf", 1,
                java.sql.Timestamp.from(oldDeadline.minusSeconds(30)));
        HttpHeaders teacherHeaders = new HttpHeaders();
        teacherHeaders.setBearerAuth(ownerToken);
        String listUrl = "http://localhost:" + port + "/api/v1/assignments/" + id + "/submissions";
        assertEquals(1, rest.exchange(listUrl, HttpMethod.GET, new HttpEntity<>(teacherHeaders), java.util.List.class)
                .getBody().size());

        Instant newDeadline = Instant.now().plusSeconds(3600);
        assertEquals(HttpStatus.OK, update(id, ownerToken, "Expired assignment", "Original instructions", newDeadline,
                null, null, false).getStatusCode());
        assertEquals(2, rest.exchange(listUrl, HttpMethod.GET, new HttpEntity<>(teacherHeaders), java.util.List.class)
                .getBody().size());
        HttpHeaders studentHeaders = new HttpHeaders();
        studentHeaders.setBearerAuth(newcomerToken);
        studentHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        form.add("file", new HttpEntity<>(new ByteArrayResource(new byte[]{7}) {
            @Override public String getFilename() { return "late-join.pdf"; }
        }, fileHeaders));
        var submitted = rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + id + "/submission",
                new HttpEntity<>(form, studentHeaders), Map.class);
        assertEquals(HttpStatus.CREATED, submitted.getStatusCode());
        assertTrue(jdbc.queryForObject("SELECT COUNT(*) FROM submission WHERE assignment_id = ?", Integer.class, id) == 2);
    }

    private Assignment reviewPublishedAssignment(Instant deadline) {
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(7200)));
        Assignment assignment = new Assignment(clazz.getId(), "Review assignment", "Original instructions",
                deadline, null, null, null);
        assignment.publish();
        return assignments.saveAndFlush(assignment);
    }

    private ResponseEntity<Map> reviewGrade(Submission submission) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(ownerToken);
        return rest.exchange("http://localhost:" + port + "/api/v1/submissions/" + submission.getId() + "/grade",
                HttpMethod.PUT, new HttpEntity<>(new GradeRequest(SubmissionFileVersion.of(submission), BigDecimal.ZERO,
                        "Review feedback"), headers), Map.class);
    }

    private void awaitAssignmentLockWait() throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < until) {
            if (Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM pg_stat_activity "
                    + "WHERE datname = current_database() AND pid <> pg_backend_pid() "
                    + "AND wait_event_type = 'Lock' AND query ILIKE '%assignment%')", Boolean.class))) return;
            Thread.sleep(25);
        }
        fail("The competing HTTP request did not reach the assignment row lock");
    }

    @Test
    void editWaitsForFirstSubmissionCommitThenEnforcesInstructionsLock() throws Exception {
        Assignment assignment = reviewPublishedAssignment(Instant.now().plusSeconds(3600));
        CountDownLatch storing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            storing.countDown();
            assertTrue(proceed.await(15, TimeUnit.SECONDS));
            return invocation.callRealMethod();
        }).when(storage).store(any(), eq(AllowedType.AS));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> upload = pool.submit(() -> {
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(studentToken);
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
                HttpHeaders fileHeaders = new HttpHeaders();
                fileHeaders.setContentType(MediaType.APPLICATION_PDF);
                form.add("file", new HttpEntity<>(new ByteArrayResource(new byte[]{1}) {
                    @Override public String getFilename() { return "review.pdf"; }
                }, fileHeaders));
                return rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId()
                        + "/submission", new HttpEntity<>(form, headers), Map.class);
            });
            assertTrue(storing.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> edit = pool.submit(() -> update(assignment.getId(), ownerToken,
                    "Review assignment", "Changed instructions", null, null, null, false));
            awaitAssignmentLockWait();
            assertFalse(edit.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.CREATED, upload.get(10, TimeUnit.SECONDS).getStatusCode());
            ResponseEntity<Map> rejected = edit.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CONFLICT, rejected.getStatusCode());
            assertEquals("ASSIGNMENT_INSTRUCTIONS_LOCKED", rejected.getBody().get("errorCode"));
            assertEquals("Original instructions", assignments.findById(assignment.getId()).orElseThrow().getInstructions());
        } finally {
            proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void extensionWaitsForGradeCommitThenRejectsChangingDeadline() throws Exception {
        Instant deadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        Assignment assignment = reviewPublishedAssignment(deadline);
        var file = storage.store(new MockMultipartFile("file", "review.pdf", "application/pdf", new byte[]{1}), AllowedType.AS);
        Submission submission = submissions.saveAndFlush(new Submission(assignment.getId(), student.getId(), file,
                deadline.minusSeconds(1)));
        CountDownLatch grading = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            grading.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            entityManager.flush();
            return invocation.getArgument(0);
        }).when(submissions).saveAndFlush(any(Submission.class));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> grade = pool.submit(() -> reviewGrade(submission));
            assertTrue(grading.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> edit = pool.submit(() -> update(assignment.getId(), ownerToken,
                    "Review assignment", "Original instructions", Instant.now().plusSeconds(3600), null, null, false));
            awaitAssignmentLockWait();
            assertFalse(edit.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.OK, grade.get(10, TimeUnit.SECONDS).getStatusCode());
            ResponseEntity<Map> rejected = edit.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CONFLICT, rejected.getStatusCode());
            assertEquals("ASSIGNMENT_DEADLINE_LOCKED", rejected.getBody().get("errorCode"));
            assertEquals(deadline, assignments.findById(assignment.getId()).orElseThrow().getDeadline());
            assertEquals(0, submissions.findById(submission.getId()).orElseThrow().getScore().compareTo(BigDecimal.ZERO));
        } finally {
            proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void gradingWaitsForExtensionCommitThenRejectsGradingBeforeNewDeadline() throws Exception {
        Instant deadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        Instant extended = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        Assignment assignment = reviewPublishedAssignment(deadline);
        var file = storage.store(new MockMultipartFile("file", "review.pdf", "application/pdf", new byte[]{1}), AllowedType.AS);
        Submission submission = submissions.saveAndFlush(new Submission(assignment.getId(), student.getId(), file,
                deadline.minusSeconds(1)));
        CountDownLatch editing = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            editing.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            entityManager.flush();
            return invocation.getArgument(0);
        }).when(assignments).saveAndFlush(any(Assignment.class));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> edit = pool.submit(() -> update(assignment.getId(), ownerToken,
                    "Review assignment", "Original instructions", extended, null, null, false));
            assertTrue(editing.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> grade = pool.submit(() -> reviewGrade(submission));
            awaitAssignmentLockWait();
            assertFalse(grade.isDone());
            proceed.countDown();
            assertEquals(HttpStatus.OK, edit.get(10, TimeUnit.SECONDS).getStatusCode());
            ResponseEntity<Map> rejected = grade.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.BAD_REQUEST, rejected.getStatusCode());
            assertEquals("GRADING_NOT_OPEN", rejected.getBody().get("errorCode"));
            assertEquals(extended, assignments.findById(assignment.getId()).orElseThrow().getDeadline());
            assertNull(submissions.findById(submission.getId()).orElseThrow().getScore());
        } finally {
            proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void failedAttachmentRemovalKeepsMetadataAndPhysicalFile() {
        var file = storage.store(new MockMultipartFile("file", "question.pdf", "application/pdf", new byte[]{9}), AllowedType.AS);
        Assignment assignment = new Assignment(clazz.getId(), "Review assignment", "Original instructions",
                Instant.now().plusSeconds(3600), file.originalName(), file.storedPath(), file.size());
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
        doThrow(new DataIntegrityViolationException("simulated removal failure"))
                .when(assignments).saveAndFlush(any(Assignment.class));
        assertEquals(HttpStatus.CONFLICT, update(assignment.getId(), ownerToken, "Review assignment",
                "Original instructions", null, null, null, true).getStatusCode());
        assertEquals(file.storedPath(), assignments.findById(assignment.getId()).orElseThrow().getAttachmentStoredPath());
        assertTrue(Files.exists(storage.storageDir().resolve(file.storedPath())));
    }

    @Test
    void malformedEditParametersReturnClientErrorsAndLeaveAssignmentUnchanged() {
        Assignment assignment = reviewPublishedAssignment(Instant.now().plusSeconds(3600));
        Map<String, ResponseEntity<Map>> responses = new java.util.LinkedHashMap<>();
        for (var invalid : Map.of("removeAttachment", "not-a-boolean", "deadline", "not-a-date").entrySet()) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(ownerToken);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
            form.add("title", "Changed title");
            form.add(invalid.getKey(), invalid.getValue());
            ResponseEntity<Map> response = rest.exchange("http://localhost:" + port + "/api/v1/assignments/"
                    + assignment.getId(), HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class);
            responses.put(invalid.getKey(), response);
        }
        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, responses.get("removeAttachment").getStatusCode(), "invalid removeAttachment"),
                () -> assertEquals(HttpStatus.BAD_REQUEST, responses.get("deadline").getStatusCode(), "invalid deadline"),
                () -> assertEquals("VALIDATION_ERROR", responses.get("removeAttachment").getBody().get("errorCode")),
                () -> assertEquals("VALIDATION_ERROR", responses.get("deadline").getBody().get("errorCode")),
                () -> assertTrue(((Map) responses.get("removeAttachment").getBody().get("fieldErrors")).containsKey("removeAttachment")),
                () -> assertTrue(((Map) responses.get("deadline").getBody().get("fieldErrors")).containsKey("deadline")),
                () -> assertEquals("Review assignment", assignments.findById(assignment.getId()).orElseThrow().getTitle()));
    }
}
