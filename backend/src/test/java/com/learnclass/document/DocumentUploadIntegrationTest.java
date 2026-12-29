package com.learnclass.document;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DOC-01 integration tests — TC-DOC-01-01, Spec §5.3, §7.3, §10.2, AC-DOC-01.
 * Server thật RANDOM_PORT.
 * POST /classes/{classId}/documents:
 *  - Teacher chủ lớp tải lên PDF/DOCX/TXT hợp lệ (<= 10MB) -> 201 + lưu DB + lưu file UUID trên đĩa.
 *  - 401 khi không có token.
 *  - 403 khi là Student hoặc Teacher ngoài lớp.
 *  - 404 khi lớp không tồn tại.
 *  - 400 validation: thiếu tiêu đề, tiêu đề < 3 hoặc > 200, thiếu file, file 0 byte, sai định dạng (.exe/.png), MIME mismatch.
 *  - 413 khi file > 10MB.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        // Keep the test upload below the servlet parser cap so the request reaches
        // FileValidator and exercises the API's deterministic 413 error response.
        properties = {
                "spring.servlet.multipart.max-file-size=11MB",
                "spring.servlet.multipart.max-request-size=12MB"
        })
class DocumentUploadIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    DocumentRepository documentRepository;

    @Autowired
    FileStorageService storageService;

    @Autowired
    JdbcTemplate jdbc;

    String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", username + " name", role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private Long createClass(String teacherToken, String name) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(teacherToken);
        h.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name), h), Map.class);
        assertEquals(201, res.getStatusCode().value());
        return ((Number) res.getBody().get("id")).longValue();
    }

    private ResponseEntity<Map> upload(String token, Long classId, String title, String description,
                                      String filename, String contentType, byte[] content) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        if (title != null) {
            body.add("title", title);
        }
        if (description != null) {
            body.add("description", description);
        }
        if (filename != null && content != null) {
            HttpHeaders partHeaders = new HttpHeaders();
            if (contentType != null) {
                partHeaders.setContentType(MediaType.parseMediaType(contentType));
            }
            HttpEntity<ByteArrayResource> fileEntity = new HttpEntity<>(new ByteArrayResource(content) {
                @Override
                public String getFilename() {
                    return filename;
                }
            }, partHeaders);
            body.add("file", fileEntity);
        }

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        return rest.exchange(base() + "/classes/" + classId + "/documents", HttpMethod.POST, entity, Map.class);
    }

    private ResponseEntity<Object> list(String token, Long classId) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(base() + "/classes/" + classId + "/documents", HttpMethod.GET,
                new HttpEntity<>(headers), Object.class);
    }

    private ResponseEntity<byte[]> download(String token, Long documentId) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(base() + "/documents/" + documentId + "/download", HttpMethod.GET,
                new HttpEntity<>(headers), byte[].class);
    }

    private ResponseEntity<Object> update(String token, Long documentId, String title, String description,
                                          String filename, String contentType, byte[] content) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        if (title != null) body.add("title", title);
        if (description != null) body.add("description", description);
        if (filename != null && content != null) {
            HttpHeaders partHeaders = new HttpHeaders();
            if (contentType != null) partHeaders.setContentType(MediaType.parseMediaType(contentType));
            body.add("file", new HttpEntity<>(new ByteArrayResource(content) {
                @Override public String getFilename() { return filename; }
            }, partHeaders));
        }
        return rest.exchange(base() + "/documents/" + documentId, HttpMethod.PUT,
                new HttpEntity<>(body, headers), Object.class);
    }

    private ResponseEntity<Void> deleteDocument(String token, Long documentId) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(base() + "/documents/" + documentId, HttpMethod.DELETE,
                new HttpEntity<>(headers), Void.class);
    }

    @Test
    void uploadPdf_valid_201_dbAndDiskSaved_TC_DOC_01_01() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Toan Cao Cap");

        byte[] content = "Hello PDF Content".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> res = upload(teacher, classId, "Giao trinh Toan 1", "Mo ta chuong 1",
                "toan1.pdf", "application/pdf", content);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        Map body = res.getBody();
        assertNotNull(body.get("id"));
        assertEquals(classId.intValue(), ((Number) body.get("classId")).intValue());
        assertEquals("Giao trinh Toan 1", body.get("title"));
        assertEquals("Mo ta chuong 1", body.get("description"));
        assertEquals("toan1.pdf", body.get("originalFileName"));
        assertEquals("PDF", body.get("fileType"));
        assertEquals("application/pdf", body.get("contentType"));
        assertEquals(content.length, ((Number) body.get("fileSize")).intValue());
        assertNotNull(body.get("createdAt"));
        assertNull(body.get("storedFilePath"), "storedFilePath must not be exposed to client");

        Long docId = ((Number) body.get("id")).longValue();
        Document doc = documentRepository.findById(docId).orElseThrow();
        assertEquals("toan1.pdf", doc.getOriginalFileName());
        assertNotNull(doc.getStoredFilePath());

        // Check physical file on disk
        Path targetPath = storageService.storageDir().resolve(doc.getStoredFilePath());
        assertTrue(Files.exists(targetPath), "Physical file must exist on disk");
    }

    @Test
    void uploadDocxAndTxt_valid_201() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Van hoc 10");

        // DOCX
        byte[] docxContent = "Docx binary fake content".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> resDocx = upload(teacher, classId, "Bai tap 1", null,
                "baitap.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", docxContent);
        assertEquals(HttpStatus.CREATED, resDocx.getStatusCode());
        assertEquals("DOCX", resDocx.getBody().get("fileType"));

        // TXT
        byte[] txtContent = "Text plain note".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> resTxt = upload(teacher, classId, "Ghi chu txt", "  ghi chu  ",
                "note.txt", "text/plain", txtContent);
        assertEquals(HttpStatus.CREATED, resTxt.getStatusCode());
        assertEquals("TXT", resTxt.getBody().get("fileType"));
        assertEquals("ghi chu", resTxt.getBody().get("description"), "description should be trimmed");
    }

    @Test
    void uploadNoToken_401() {
        byte[] content = "PDF content".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> res = upload(null, 1L, "Title", null, "test.pdf", "application/pdf", content);
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
        assertEquals(401, ((Number) res.getBody().get("status")).intValue());
    }

    @Test
    void uploadStudentOrOutsiderTeacher_403() {
        String teacherOwner = registerAndLogin("owner", Role.TEACHER);
        String teacherOutsider = registerAndLogin("outsider", Role.TEACHER);
        String student = registerAndLogin("student1", Role.STUDENT);

        Long classId = createClass(teacherOwner, "Lop Tieng Anh");

        byte[] content = "PDF content".getBytes(StandardCharsets.UTF_8);

        // Student -> 403
        ResponseEntity<Map> resStudent = upload(student, classId, "Doc student", null,
                "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.FORBIDDEN, resStudent.getStatusCode());

        // Outsider Teacher -> 403
        ResponseEntity<Map> resOutsider = upload(teacherOutsider, classId, "Doc outsider", null,
                "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.FORBIDDEN, resOutsider.getStatusCode());

        assertEquals(0, documentRepository.count(), "No document should be saved");
    }

    @Test
    void uploadNonExistentClass_404() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        byte[] content = "PDF content".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> res = upload(teacher, 999999L, "Title 1", null, "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void uploadValidationErrors_titleInvalid_400() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Lop Ly");
        byte[] content = "PDF content".getBytes(StandardCharsets.UTF_8);

        // Empty title
        ResponseEntity<Map> res1 = upload(teacher, classId, "   ", null, "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.BAD_REQUEST, res1.getStatusCode());
        Map fe1 = (Map) res1.getBody().get("fieldErrors");
        assertNotNull(fe1.get("title"));

        // Short title (< 3 chars)
        ResponseEntity<Map> res2 = upload(teacher, classId, "ab", null, "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.BAD_REQUEST, res2.getStatusCode());
        Map fe2 = (Map) res2.getBody().get("fieldErrors");
        assertNotNull(fe2.get("title"));

        // Long title (> 200 chars)
        String longTitle = "a".repeat(201);
        ResponseEntity<Map> res3 = upload(teacher, classId, longTitle, null, "a.pdf", "application/pdf", content);
        assertEquals(HttpStatus.BAD_REQUEST, res3.getStatusCode());
        Map fe3 = (Map) res3.getBody().get("fieldErrors");
        assertNotNull(fe3.get("title"));
    }

    @Test
    void uploadValidationErrors_fileMissingOrEmpty_400() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Lop Hoa");

        // Missing file
        ResponseEntity<Map> resNoFile = upload(teacher, classId, "Tieu de", null, null, null, null);
        assertEquals(HttpStatus.BAD_REQUEST, resNoFile.getStatusCode());
        Map fe1 = (Map) resNoFile.getBody().get("fieldErrors");
        assertNotNull(fe1.get("file"));

        // 0-byte file
        ResponseEntity<Map> resEmptyFile = upload(teacher, classId, "Tieu de", null, "empty.pdf", "application/pdf", new byte[0]);
        assertEquals(HttpStatus.BAD_REQUEST, resEmptyFile.getStatusCode());
        Map fe2 = (Map) resEmptyFile.getBody().get("fieldErrors");
        assertNotNull(fe2.get("file"));
    }

    @Test
    void uploadInvalidFormatOrMimeMismatch_400() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Lop Sinh");

        // Invalid extension (.exe)
        byte[] exeContent = "malicious binary".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> resExe = upload(teacher, classId, "Tieu de", null, "program.exe", "application/octet-stream", exeContent);
        assertEquals(HttpStatus.BAD_REQUEST, resExe.getStatusCode());
        Map feExe = (Map) resExe.getBody().get("fieldErrors");
        assertNotNull(feExe.get("file"));

        // Invalid extension (.png)
        byte[] pngContent = "fake png".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> resPng = upload(teacher, classId, "Tieu de", null, "image.png", "image/png", pngContent);
        assertEquals(HttpStatus.BAD_REQUEST, resPng.getStatusCode());

        // MIME mismatch (.pdf with text/plain)
        ResponseEntity<Map> resMismatch = upload(teacher, classId, "Tieu de", null, "real.pdf", "text/plain", "abc".getBytes());
        assertEquals(HttpStatus.BAD_REQUEST, resMismatch.getStatusCode());
    }

    @Test
    void uploadFileSizeExceeds10MB_413() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Long classId = createClass(teacher, "Lop Su");

        // 10 MB + 1 byte
        byte[] oversized = new byte[10 * 1024 * 1024 + 1];
        ResponseEntity<Map> res = upload(teacher, classId, "Tieu de", null, "heavy.pdf", "application/pdf", oversized);
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, res.getStatusCode());
        assertEquals("PAYLOAD_TOO_LARGE", res.getBody().get("errorCode"));
    }

    @Test
    void listDocuments_ownerAndMemberSeeOnlyTheirClassNewestFirst_TC_DOC_02_01() throws Exception {
        String owner = registerAndLogin("list_owner", Role.TEACHER);
        String outsiderTeacher = registerAndLogin("list_teacher_out", Role.TEACHER);
        String member = registerAndLogin("list_member", Role.STUDENT);
        String outsiderStudent = registerAndLogin("list_student_out", Role.STUDENT);
        Long classA = createClass(owner, "Class A");
        Long classB = createClass(owner, "Class B");

        byte[] oldBytes = "Older document".getBytes(StandardCharsets.UTF_8);
        upload(owner, classA, "Older title", "Older description", "older.pdf", "application/pdf", oldBytes);
        Thread.sleep(10);
        byte[] newBytes = "Newer notes".getBytes(StandardCharsets.UTF_8);
        upload(owner, classA, "Newer title", "Newer description", "newer.txt", "text/plain", newBytes);
        upload(owner, classB, "Other class", null, "other.pdf", "application/pdf", oldBytes);

        Clazz clazz = classRepository.findById(classA).orElseThrow();
        HttpHeaders joinHeaders = new HttpHeaders();
        joinHeaders.setBearerAuth(member);
        joinHeaders.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> joined = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", clazz.getJoinCode()), joinHeaders), Map.class);
        assertEquals(HttpStatus.OK, joined.getStatusCode());

        ResponseEntity<Object> ownerResult = list(owner, classA);
        ResponseEntity<Object> memberResult = list(member, classA);
        assertEquals(HttpStatus.OK, ownerResult.getStatusCode());
        assertEquals(HttpStatus.OK, memberResult.getStatusCode());
        List ownerDocuments = (List) ownerResult.getBody();
        List memberDocuments = (List) memberResult.getBody();
        assertEquals(2, ownerDocuments.size());
        assertEquals(ownerDocuments, memberDocuments);

        Map newest = (Map) ownerDocuments.get(0);
        Map older = (Map) ownerDocuments.get(1);
        assertEquals("Newer title", newest.get("title"));
        assertEquals("Newer description", newest.get("description"));
        assertEquals("newer.txt", newest.get("originalFileName"));
        assertEquals("TXT", newest.get("fileType"));
        assertEquals(newBytes.length, ((Number) newest.get("fileSize")).intValue());
        assertNotNull(newest.get("createdAt"));
        assertNull(newest.get("storedFilePath"));
        assertEquals("Older title", older.get("title"));
        assertEquals("older.pdf", older.get("originalFileName"));
        assertEquals("PDF", older.get("fileType"));
    }

    @Test
    void listDocuments_requiresAuthenticationAndClassAccess() {
        String owner = registerAndLogin("list_auth_owner", Role.TEACHER);
        String outsiderTeacher = registerAndLogin("list_auth_teacher", Role.TEACHER);
        String outsiderStudent = registerAndLogin("list_auth_student", Role.STUDENT);
        Long classId = createClass(owner, "Private class");

        ResponseEntity<Map> unauthenticated = rest.exchange(base() + "/classes/" + classId + "/documents",
                HttpMethod.GET, HttpEntity.EMPTY, Map.class);
        assertEquals(HttpStatus.UNAUTHORIZED, unauthenticated.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, list(outsiderTeacher, classId).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, list(outsiderStudent, classId).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, list(owner, 999999L).getStatusCode());
    }

    @Test
    void downloadDocument_memberGetsExactBytesAndUtf8OriginalFilename_TC_DOC_03_01() {
        String owner = registerAndLogin("download_owner", Role.TEACHER);
        String outsiderTeacher = registerAndLogin("download_teacher_out", Role.TEACHER);
        String member = registerAndLogin("download_member", Role.STUDENT);
        String outsiderStudent = registerAndLogin("download_student_out", Role.STUDENT);
        Long classId = createClass(owner, "Download class");
        byte[] fileBytes = "Exact current file content".getBytes(StandardCharsets.UTF_8);
        String originalName = "Bài giảng lý thuyết.pdf";
        ResponseEntity<Map> uploaded = upload(owner, classId, "Lecture", null,
                originalName, "application/pdf", fileBytes);
        Long documentId = ((Number) uploaded.getBody().get("id")).longValue();

        Clazz clazz = classRepository.findById(classId).orElseThrow();
        HttpHeaders joinHeaders = new HttpHeaders();
        joinHeaders.setBearerAuth(member);
        joinHeaders.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> joined = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", clazz.getJoinCode()), joinHeaders), Map.class);
        assertEquals(HttpStatus.OK, joined.getStatusCode());

        ResponseEntity<byte[]> result = download(member, documentId);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertArrayEquals(fileBytes, result.getBody());
        String disposition = result.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertNotNull(disposition);
        assertTrue(disposition.startsWith("attachment"));
        assertTrue(disposition.contains("filename*=UTF-8''"));
        assertTrue(disposition.contains("%C3%A0i"));
        assertEquals(MediaType.APPLICATION_OCTET_STREAM, result.getHeaders().getContentType());

        assertEquals(HttpStatus.FORBIDDEN, download(outsiderTeacher, documentId).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, download(outsiderStudent, documentId).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, download(null, documentId).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, download(member, 999999L).getStatusCode());
    }

    @Test
    void updateDocument_preservesOldFileOnFailureAndDeletesItAfterReplacement_TC_DOC_04_01() {
        String owner = registerAndLogin("edit_owner", Role.TEACHER);
        String outsider = registerAndLogin("edit_outsider", Role.TEACHER);
        Long classId = createClass(owner, "Edit class");
        byte[] originalBytes = "Original A".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> uploaded = upload(owner, classId, "Original title", "Original description",
                "original.pdf", "application/pdf", originalBytes);
        Long documentId = ((Number) uploaded.getBody().get("id")).longValue();
        String oldPath = documentRepository.findById(documentId).orElseThrow().getStoredFilePath();
        Path oldFile = storageService.storageDir().resolve(oldPath);

        ResponseEntity<Object> metadataOnly = update(owner, documentId, "Edited title", "Edited description",
                null, null, null);
        assertEquals(HttpStatus.OK, metadataOnly.getStatusCode());
        Document afterMetadata = documentRepository.findById(documentId).orElseThrow();
        assertEquals("Edited title", afterMetadata.getTitle());
        assertEquals("Edited description", afterMetadata.getDescription());
        assertEquals(oldPath, afterMetadata.getStoredFilePath());
        assertArrayEquals(originalBytes, download(owner, documentId).getBody());

        ResponseEntity<Object> invalidReplace = update(owner, documentId, "Must stay edited", "Must stay edited",
                "bad.exe", "application/octet-stream", "bad file".getBytes(StandardCharsets.UTF_8));
        assertEquals(HttpStatus.BAD_REQUEST, invalidReplace.getStatusCode());
        Document afterFailure = documentRepository.findById(documentId).orElseThrow();
        assertEquals("Edited title", afterFailure.getTitle());
        assertEquals("Edited description", afterFailure.getDescription());
        assertEquals(oldPath, afterFailure.getStoredFilePath());
        assertTrue(Files.exists(oldFile));
        assertArrayEquals(originalBytes, download(owner, documentId).getBody());

        byte[] replacementBytes = "Replacement B".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Object> replacement = update(owner, documentId, "Replacement title", "Replacement description",
                "replacement.txt", "text/plain", replacementBytes);
        assertEquals(HttpStatus.OK, replacement.getStatusCode());
        Document afterReplacement = documentRepository.findById(documentId).orElseThrow();
        assertEquals("Replacement title", afterReplacement.getTitle());
        assertEquals("replacement.txt", afterReplacement.getOriginalFileName());
        assertNotEquals(oldPath, afterReplacement.getStoredFilePath());
        assertFalse(Files.exists(oldFile));
        assertArrayEquals(replacementBytes, download(owner, documentId).getBody());
        assertEquals(HttpStatus.FORBIDDEN, update(outsider, documentId, "Outsider title", null,
                null, null, null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, update(null, documentId, "No token title", null,
                null, null, null).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, update(owner, documentId, "x", null,
                null, null, null).getStatusCode());
    }

    @Test
    void deleteDocument_revokesDownloadDeletesFileAndKeepsClassDeleteGuard_TC_DOC_05_01() {
        String owner = registerAndLogin("delete_owner", Role.TEACHER);
        String outsider = registerAndLogin("delete_outsider", Role.TEACHER);
        Long classId = createClass(owner, "Delete class");
        ResponseEntity<Map> uploaded = upload(owner, classId, "Delete this", null,
                "delete.txt", "text/plain", "Delete me".getBytes(StandardCharsets.UTF_8));
        Long documentId = ((Number) uploaded.getBody().get("id")).longValue();
        Document document = documentRepository.findById(documentId).orElseThrow();
        Path storedFile = storageService.storageDir().resolve(document.getStoredFilePath());
        assertTrue(Files.exists(storedFile));

        HttpHeaders ownerHeaders = new HttpHeaders();
        ownerHeaders.setBearerAuth(owner);
        ResponseEntity<Map> deleteClassWithDocument = rest.exchange(base() + "/classes/" + classId,
                HttpMethod.DELETE, new HttpEntity<>(ownerHeaders), Map.class);
        assertEquals(HttpStatus.CONFLICT, deleteClassWithDocument.getStatusCode());

        assertEquals(HttpStatus.FORBIDDEN, deleteDocument(outsider, documentId).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, deleteDocument(null, documentId).getStatusCode());
        assertEquals(HttpStatus.OK, deleteDocument(owner, documentId).getStatusCode());
        assertFalse(documentRepository.existsById(documentId));
        assertFalse(Files.exists(storedFile));
        assertEquals(HttpStatus.NOT_FOUND, download(owner, documentId).getStatusCode());
        assertTrue(list(owner, classId).getBody() instanceof List);
        assertTrue(((List<?>) list(owner, classId).getBody()).isEmpty());

        ResponseEntity<Map> deleteEmptyClass = rest.exchange(base() + "/classes/" + classId,
                HttpMethod.DELETE, new HttpEntity<>(ownerHeaders), Map.class);
        assertEquals(HttpStatus.OK, deleteEmptyClass.getStatusCode());
    }

    @Test
    void uploadTxtWithCharsetParamAndSanitizedFilename_201_QA02_QA09() {
        String teacher = registerAndLogin("teacher_qa02", Role.TEACHER);
        Long classId = createClass(teacher, "QA02 Class");

        byte[] content = "UTF-8 text notes".getBytes(StandardCharsets.UTF_8);
        ResponseEntity<Map> res = upload(teacher, classId, "UTF8 Notes", null,
                "../../../../etc/utf8_notes.txt", "text/plain; charset=utf-8", content);
        assertEquals(HttpStatus.CREATED, res.getStatusCode(), String.valueOf(res.getBody()));
        assertEquals("utf8_notes.txt", res.getBody().get("originalFileName"));
        assertEquals("TXT", res.getBody().get("fileType"));
        assertEquals("text/plain", res.getBody().get("contentType"));

        Long docId = ((Number) res.getBody().get("id")).longValue();
        Document saved = documentRepository.findById(docId).orElseThrow();
        assertEquals("utf8_notes.txt", saved.getOriginalFileName());
        assertEquals("text/plain", saved.getContentType());
    }
}
