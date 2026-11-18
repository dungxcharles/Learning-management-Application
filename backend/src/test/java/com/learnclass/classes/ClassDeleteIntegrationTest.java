package com.learnclass.classes;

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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-05 backend tests — AC-CL-05, TC-CL-05-01, Spec §8.4 (hard delete, không cascade).
 * Server thật RANDOM_PORT. DELETE /classes/{id}: chỉ Teacher chủ lớp; lớp rỗng → 200 + mất khỏi DB;
 * còn 1 trong 4 nhóm (member/document/quiz DRAFT/assignment DRAFT) → 409 CLASS_NOT_EMPTY liệt kê
 * đủ lý do và giữ nguyên 100% dữ liệu phụ thuộc. Dữ liệu chặn INSERT trực tiếp qua JdbcTemplate.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassDeleteIntegrationTest {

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
    ClassMemberRepository memberRepository;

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
        // Dọn cả sau test cuối để không để row mồ côi làm hỏng các test class khác ở lần chạy sau
        cleanDb();
    }

    private void cleanDb() {
        // Thứ tự xóa tôn trọng FK
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM submission");
        jdbc.update("DELETE FROM assignment");
        jdbc.update("DELETE FROM document");
        memberRepository.deleteAll();
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", username + " name", role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private Long userId(String username) {
        return userRepository.findByUsername(username).orElseThrow().getId();
    }

    private HttpHeaders bearerJson(String token) {
        HttpHeaders h = new HttpHeaders();
        if (token != null) h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> teacherCreatesClass(String teacherToken, String name) {
        ResponseEntity<Map> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name, "description", "d"), bearerJson(teacherToken)), Map.class);
        assertEquals(201, res.getStatusCode().value());
        return res.getBody();
    }

    private Long classIdOf(Map<String, Object> created) {
        return ((Number) created.get("id")).longValue();
    }

    private String joinCodeOf(Map<String, Object> created) {
        return (String) created.get("joinCode");
    }

    private void studentJoins(String studentToken, String code) {
        ResponseEntity<Map> res = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(studentToken)), Map.class);
        assertEquals(200, res.getStatusCode().value());
    }

    private ResponseEntity<String> delete(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.DELETE, new HttpEntity<>(bearerJson(token)), String.class);
    }

    // --- dữ liệu chặn INSERT trực tiếp vào DB (chưa có entity/API của DOC/QZ/AS) ---

    private void insertDocument(Long classId) {
        jdbc.update("INSERT INTO document (class_id, title, original_file_name, stored_file_path, file_size) "
                + "VALUES (?, 'Doc 1', 'a.pdf', '/tmp/a.pdf', 10)", classId);
    }

    private void insertQuiz(Long classId, String status) {
        jdbc.update("INSERT INTO quiz (class_id, title, status) VALUES (?, 'Quiz 1', ?)", classId, status);
    }

    private void insertAssignment(Long classId, String status) {
        jdbc.update("INSERT INTO assignment (class_id, title, status) VALUES (?, 'AS 1', ?)", classId, status);
    }

    private int countOf(String table, Long classId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE class_id = ?", Integer.class, classId);
    }

    @Test
    void deleteEmptyClass_200_andGoneFromDb_TC_CL_05_01() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Rong");
        Long classId = classIdOf(created);

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(200, res.getStatusCode().value());
        assertTrue(res.getBody().contains("Đã xóa lớp học"), res.getBody());
        assertFalse(classRepository.existsById(classId), "lớp phải bị hard delete khỏi DB");

        // Danh sách lớp của teacher không còn lớp này
        ResponseEntity<String> list = rest.exchange(base() + "/classes", HttpMethod.GET,
                new HttpEntity<>(bearerJson(teacher)), String.class);
        assertFalse(list.getBody().contains("Lop Rong"), list.getBody());
    }

    @Test
    void deleteWithMember_409_reasonListed_dataKept() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String student = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Member");
        Long classId = classIdOf(created);
        studentJoins(student, joinCodeOf(created));

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("CLASS_NOT_EMPTY"), res.getBody());
        assertTrue(res.getBody().contains("thành viên"), res.getBody());
        assertTrue(classRepository.existsById(classId), "lớp phải còn nguyên");
        assertEquals(1, memberRepository.countByClassId(classId), "membership phải còn nguyên 100%");
    }

    @Test
    void deleteWithDocument_409_reasonListed_dataKept() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Doc");
        Long classId = classIdOf(created);
        insertDocument(classId);

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("CLASS_NOT_EMPTY"), res.getBody());
        assertTrue(res.getBody().contains("tài liệu"), res.getBody());
        assertEquals(1, countOf("document", classId), "document phải còn nguyên 100%");
        assertTrue(classRepository.existsById(classId));
    }

    @Test
    void deleteWithDraftQuiz_409_reasonListed_dataKept() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Quiz Draft");
        Long classId = classIdOf(created);
        insertQuiz(classId, "DRAFT"); // kể cả DRAFT cũng chặn (AC-CL-05)

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("CLASS_NOT_EMPTY"), res.getBody());
        assertTrue(res.getBody().contains("quiz"), res.getBody());
        assertEquals(1, countOf("quiz", classId), "quiz DRAFT phải còn nguyên 100%");
        assertTrue(classRepository.existsById(classId));
    }

    @Test
    void deleteWithDraftAssignment_409_reasonListed_dataKept() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co AS Draft");
        Long classId = classIdOf(created);
        insertAssignment(classId, "DRAFT"); // kể cả DRAFT cũng chặn

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("CLASS_NOT_EMPTY"), res.getBody());
        assertTrue(res.getBody().contains("assignment"), res.getBody());
        assertEquals(1, countOf("assignment", classId), "assignment DRAFT phải còn nguyên 100%");
        assertTrue(classRepository.existsById(classId));
    }

    @Test
    void deleteWithAllFourGroups_409_listsEveryReason() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String student = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Day Du");
        Long classId = classIdOf(created);
        studentJoins(student, joinCodeOf(created));
        insertDocument(classId);
        insertQuiz(classId, "DRAFT");
        insertAssignment(classId, "PUBLISHED");

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId);
        assertEquals(409, res.getStatusCode().value());
        String body = res.getBody();
        assertTrue(body.contains("CLASS_NOT_EMPTY"), body);
        assertTrue(body.contains("thành viên"), body);
        assertTrue(body.contains("tài liệu"), body);
        assertTrue(body.contains("quiz"), body);
        assertTrue(body.contains("assignment"), body);
        // Không cascade: toàn bộ dữ liệu phụ thuộc còn nguyên
        assertEquals(1, memberRepository.countByClassId(classId));
        assertEquals(1, countOf("document", classId));
        assertEquals(1, countOf("quiz", classId));
        assertEquals(1, countOf("assignment", classId));
        assertTrue(classRepository.existsById(classId));
    }

    @Test
    void outsiderTeacher_403_student_403() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER);
        String teacherB = registerAndLogin("teacherb", Role.TEACHER);
        String student = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacherA, "Lop Cua A");
        Long classId = classIdOf(created);
        studentJoins(student, joinCodeOf(created));

        assertEquals(403, delete(teacherB, "/classes/" + classId).getStatusCode().value());
        assertEquals(403, delete(student, "/classes/" + classId).getStatusCode().value());
        assertTrue(classRepository.existsById(classId), "lớp không bị xóa bởi người ngoài");
        assertEquals(1, memberRepository.countByClassId(classId));
    }

    @Test
    void deleteNonExistentClass_404() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        ResponseEntity<String> res = delete(teacher, "/classes/999999");
        assertEquals(404, res.getStatusCode().value());
        assertTrue(res.getBody().contains("NOT_FOUND"), res.getBody());
    }

    @Test
    void noToken_401() {
        assertEquals(401, delete(null, "/classes/1").getStatusCode().value());
    }
}
