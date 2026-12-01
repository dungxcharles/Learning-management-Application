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
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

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
    @Autowired FileStorageService storage;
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
        if (clazz != null) {
            var saved = assignments.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId());
            for (Assignment assignment : saved) jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignment.getId());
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
        assertEquals(HttpStatus.CONFLICT, rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(form, headers), Map.class).getStatusCode());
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
}
