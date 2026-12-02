package com.learnclass.assignment;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-06.04 integration tests — Student vào lớp sau Deadline của Assignment (Spec §5.5, U-08, AC-CL-06).
 *
 * <p>Phủ:
 * <ul>
 *   <li>Không bị tính thiếu: chi tiết/danh sách của Student vào muộn trả {@code studentStatus = null}
 *       (không phải {@code MISSING}) và Teacher không thấy Student đó trong danh sách "Cần hoàn thành".</li>
 *   <li>Không nộp được bài đã đóng trước lúc vào lớp: {@code 400 DEADLINE_EXCEEDED}, không tạo bản ghi.</li>
 *   <li>Bài còn hạn vẫn dùng bình thường: xem được và nộp được ({@code 201}).</li>
 *   <li>Tài liệu của lớp vẫn tải được theo quyền (DOC-03 không phụ thuộc CL-06).</li>
 *   <li>Biên {@code joined_at == deadline} vẫn thuộc diện phải làm (Spec §5.5 dùng {@code <=}).</li>
 *   <li>Assignment {@code DRAFT} có deadline null: danh sách "Cần hoàn thành" rỗng, không lỗi.</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AssignmentLateJoinAccessIntegrationTest {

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
    ClassMemberRepository classMemberRepository;

    @Autowired
    AssignmentRepository assignmentRepository;

    @Autowired
    FileStorageService storage;

    @Autowired
    JdbcTemplate jdbc;

    private String teacherToken;
    private String earlyToken;
    private String lateToken;
    private String boundaryToken;
    private String outsiderToken;
    private Clazz clazz;
    private Assignment closed;
    private Assignment open;
    private Assignment draft;
    private User early;
    private User late;
    private User boundary;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        teacherToken = registerAndLogin("cl0604_teacher", Role.TEACHER);
        earlyToken = registerAndLogin("cl0604_early", Role.STUDENT);
        lateToken = registerAndLogin("cl0604_late", Role.STUDENT);
        boundaryToken = registerAndLogin("cl0604_boundary", Role.STUDENT);
        outsiderToken = registerAndLogin("cl0604_outsider", Role.STUDENT);

        User teacher = userRepository.findByUsername("cl0604_teacher").orElseThrow();
        early = userRepository.findByUsername("cl0604_early").orElseThrow();
        late = userRepository.findByUsername("cl0604_late").orElseThrow();
        boundary = userRepository.findByUsername("cl0604_boundary").orElseThrow();

        Instant now = Instant.now();
        Instant closedDeadline = now.minusSeconds(3600);   // Assignment A đóng 1 giờ trước
        Instant openDeadline = now.plusSeconds(7200);      // Assignment B còn hạn 2 giờ

        clazz = classRepository.saveAndFlush(new Clazz("CL0604 Class", "Late join", "CL06BB", teacher.getId()));

        classMemberRepository.saveAndFlush(new ClassMember(clazz.getId(), early.getId(), now.minusSeconds(3 * 3600)));
        classMemberRepository.saveAndFlush(new ClassMember(clazz.getId(), late.getId(), now.minusSeconds(1800)));
        // biên: vào đúng deadline A — Spec §5.5 dùng <= nên vẫn thuộc diện phải làm
        classMemberRepository.saveAndFlush(new ClassMember(clazz.getId(), boundary.getId(), closedDeadline));

        closed = publish(new Assignment(clazz.getId(), "Closed Assignment A", "Đã đóng trước lúc vào", closedDeadline, null, null, null));
        open = publish(new Assignment(clazz.getId(), "Open Assignment B", "Còn hạn", openDeadline, null, null, null));
        draft = assignmentRepository.saveAndFlush(
                new Assignment(clazz.getId(), "Draft Assignment C", null, null, null, null, null));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private Assignment publish(Assignment assignment) {
        assignment.publish();
        return assignmentRepository.saveAndFlush(assignment);
    }

    private void cleanDb() {
        List<String> documentPaths = jdbc.queryForList("SELECT stored_file_path FROM document", String.class);
        List<String> submissionPaths = jdbc.queryForList("SELECT stored_file_path FROM submission", String.class);
        jdbc.update("DELETE FROM submission");
        jdbc.update("DELETE FROM document");
        submissionPaths.forEach(storage::delete);
        documentPaths.forEach(storage::delete);
        assignmentRepository.deleteAll();
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", "User " + username, role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    private ResponseEntity<Map> getAssignment(String token, Long assignmentId) {
        return rest.exchange(base() + "/assignments/" + assignmentId, HttpMethod.GET,
                new HttpEntity<>(authHeaders(token)), Map.class);
    }

    private List<Map<String, Object>> listAssignments(String token) {
        ResponseEntity<List<Map<String, Object>>> res = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/assignments", HttpMethod.GET,
                new HttpEntity<>(authHeaders(token)), new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        return res.getBody();
    }

    private ResponseEntity<Map[]> teacherEligibleList(Long assignmentId) {
        return rest.exchange(base() + "/assignments/" + assignmentId + "/submissions", HttpMethod.GET,
                new HttpEntity<>(authHeaders(teacherToken)), Map[].class);
    }

    private ResponseEntity<Map> submit(String token, Long assignmentId, String filename, byte[] contents) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        HttpHeaders part = new HttpHeaders();
        part.setContentType(MediaType.APPLICATION_PDF);
        form.add("file", new HttpEntity<>(new ByteArrayResource(contents) {
            @Override public String getFilename() { return filename; }
        }, part));
        return rest.postForEntity(base() + "/assignments/" + assignmentId + "/submission",
                new HttpEntity<>(form, headers), Map.class);
    }

    // ================= CL-06.04 — không bị tính thiếu =================

    @Test
    void lateJoinerDetail_closedAssignment_hasNoMissingStatus() {
        ResponseEntity<Map> res = getAssignment(lateToken, closed.getId());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNull(res.getBody().get("studentStatus"),
                "Student vào lớp sau Deadline không bị tính MISSING (Spec §5.5)");
        assertNull(res.getBody().get("ownSubmission"));
    }

    @Test
    void lateJoinerList_showsClosedAssignmentWithoutMissingStatus() {
        List<Map<String, Object>> list = listAssignments(lateToken);

        Map<String, Object> closedRow = list.stream()
                .filter(row -> ((Number) row.get("id")).longValue() == closed.getId()).findFirst().orElseThrow();
        assertNull(closedRow.get("studentStatus"));

        Map<String, Object> openRow = list.stream()
                .filter(row -> ((Number) row.get("id")).longValue() == open.getId()).findFirst().orElseThrow();
        assertEquals("NOT_SUBMITTED", openRow.get("studentStatus"));
    }

    @Test
    void teacherEligibleList_excludesLateJoiner_keepsEarlyAndBoundary() {
        ResponseEntity<Map[]> res = teacherEligibleList(closed.getId());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        List<Long> ids = List.of(res.getBody()).stream().map(row -> ((Number) row.get("id")).longValue()).toList();
        assertTrue(ids.contains(early.getId()), "Student vào trước Deadline thuộc diện phải làm");
        assertTrue(ids.contains(boundary.getId()), "Biên joined_at == deadline vẫn thuộc diện (Spec §5.5 dùng <=)");
        assertFalse(ids.contains(late.getId()), "Student vào sau Deadline không nằm trong mẫu số");

        Map<String, Object> boundaryRow = List.of(res.getBody()).stream()
                .filter(row -> ((Number) row.get("id")).longValue() == boundary.getId()).findFirst().orElseThrow();
        assertEquals("MISSING", boundaryRow.get("status"));
    }

    @Test
    void boundaryStudentDetail_closedAssignment_isMissing() {
        ResponseEntity<Map> res = getAssignment(boundaryToken, closed.getId());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("MISSING", res.getBody().get("studentStatus"));
    }

    // ================= CL-06.04 — không nộp được bài đã đóng =================

    @Test
    void lateJoinerCannotSubmit_closedAssignment() {
        ResponseEntity<Map> res = submit(lateToken, closed.getId(), "work.pdf", new byte[]{1, 2, 3});

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("DEADLINE_EXCEEDED", res.getBody().get("errorCode"));
        assertEquals(0, jdbc.queryForObject(
                "SELECT count(*) FROM submission WHERE assignment_id = ? AND student_id = ?",
                Integer.class, closed.getId(), late.getId()));
    }

    @Test
    void openAssignment_lateJoinerCanSubmitAndSeeSubmitted() {
        ResponseEntity<Map> upload = submit(lateToken, open.getId(), "work.pdf", new byte[]{1, 2, 3});
        assertEquals(HttpStatus.CREATED, upload.getStatusCode());

        ResponseEntity<Map> detail = getAssignment(lateToken, open.getId());
        assertEquals(HttpStatus.OK, detail.getStatusCode());
        assertEquals("SUBMITTED", detail.getBody().get("studentStatus"));
    }

    // ================= CL-06.04 — tài liệu vẫn tải được theo quyền =================

    @Test
    void lateJoinerCanStillDownloadClassDocument() {
        byte[] pdf = "%PDF-1.4 cl0604".getBytes(StandardCharsets.US_ASCII);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(teacherToken);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("title", "Lecture 1");
        HttpHeaders part = new HttpHeaders();
        part.setContentType(MediaType.APPLICATION_PDF);
        form.add("file", new HttpEntity<>(new ByteArrayResource(pdf) {
            @Override public String getFilename() { return "lecture.pdf"; }
        }, part));
        ResponseEntity<Map> upload = rest.postForEntity(base() + "/classes/" + clazz.getId() + "/documents",
                new HttpEntity<>(form, headers), Map.class);
        assertEquals(HttpStatus.CREATED, upload.getStatusCode());
        Long documentId = ((Number) upload.getBody().get("id")).longValue();

        ResponseEntity<byte[]> download = rest.exchange(base() + "/documents/" + documentId + "/download",
                HttpMethod.GET, new HttpEntity<>(authHeaders(lateToken)), byte[].class);
        assertEquals(HttpStatus.OK, download.getStatusCode(),
                "Student vào muộn vẫn tải được tài liệu của lớp (DOC-03 không phụ thuộc CL-06)");
        assertArrayEquals(pdf, download.getBody());

        ResponseEntity<byte[]> outsider = rest.exchange(base() + "/documents/" + documentId + "/download",
                HttpMethod.GET, new HttpEntity<>(authHeaders(outsiderToken)), byte[].class);
        assertEquals(HttpStatus.FORBIDDEN, outsider.getStatusCode());
    }

    // ================= CL-06.04 — case deadline null =================

    @Test
    void draftAssignmentWithNullDeadline_eligibleListIsEmpty() {
        ResponseEntity<Map[]> res = teacherEligibleList(draft.getId());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(0, res.getBody().length,
                "Assignment chưa có Deadline: danh sách Cần hoàn thành rỗng, không lỗi");
    }
}
