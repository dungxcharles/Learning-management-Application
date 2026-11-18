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
 * CL-04 backend tests — AC-CL-04, TC-CL-04-01/02, §11 case 5. Server thật RANDOM_PORT.
 * POST /classes/{id}/leave (Student tự rời) + DELETE /classes/{id}/members/{studentId}
 * (Teacher chủ lớp xóa): cùng rule 409 MEMBER_HAS_ACTIVITY nếu đã có attempt/submission
 * TRONG LỚP ĐÓ (JdbcTemplate INSERT trực tiếp vì Sprint 2 chưa có entity).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassLeaveRemoveIntegrationTest {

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
        // Thứ tự xóa tôn trọng FK: attempt/submission → quiz/assignment → member → class → user
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM submission");
        jdbc.update("DELETE FROM assignment");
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

    private ResponseEntity<String> post(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.POST, new HttpEntity<>(bearerJson(token)), String.class);
    }

    private ResponseEntity<String> delete(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.DELETE, new HttpEntity<>(bearerJson(token)), String.class);
    }

    // --- dữ liệu Sprint 2 chèn trực tiếp vào DB (chưa có entity/API) ---

    private Long insertQuizInClass(Long classId) {
        return jdbc.queryForObject(
                "INSERT INTO quiz (class_id, title, status) VALUES (?, 'Quiz 1', 'PUBLISHED') RETURNING id",
                Long.class, classId);
    }

    private Long insertAssignmentInClass(Long classId) {
        return jdbc.queryForObject(
                "INSERT INTO assignment (class_id, title, status) VALUES (?, 'AS 1', 'PUBLISHED') RETURNING id",
                Long.class, classId);
    }

    private void insertAttempt(Long quizId, Long studentId) {
        jdbc.update("INSERT INTO quiz_attempt (quiz_id, student_id, start_time, effective_end_time, presentation_order) "
                + "VALUES (?, ?, now(), now() + interval '1 hour', '[]'::jsonb)", quizId, studentId);
    }

    private void insertSubmission(Long assignmentId, Long studentId) {
        jdbc.update("INSERT INTO submission (assignment_id, student_id, original_file_name, stored_file_path, file_size) "
                + "VALUES (?, ?, 'a.pdf', '/tmp/x.pdf', 10)", assignmentId, studentId);
    }

    private int countAttempts(Long classId, Long studentId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM quiz_attempt qa JOIN quiz q ON qa.quiz_id = q.id WHERE qa.student_id = ? AND q.class_id = ?",
                Integer.class, studentId, classId);
    }

    private int countSubmissions(Long classId, Long studentId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM submission s JOIN assignment a ON s.assignment_id = a.id WHERE s.student_id = ? AND a.class_id = ?",
                Integer.class, studentId, classId);
    }

    @Test
    void studentLeave_success_membershipRemoved_TC_CL_04_01() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s1 = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Roi");
        Long classId = classIdOf(created);
        studentJoins(s1, joinCodeOf(created));
        assertEquals(1, memberRepository.count());

        ResponseEntity<String> res = post(s1, "/classes/" + classId + "/leave");
        assertEquals(200, res.getStatusCode().value());
        assertTrue(res.getBody().contains("Bạn đã rời lớp học"), res.getBody());
        assertEquals(0, memberRepository.count(), "membership phải bị xóa");

        // Danh sách lớp của student không còn lớp này
        ResponseEntity<String> list = rest.exchange(base() + "/classes", HttpMethod.GET,
                new HttpEntity<>(bearerJson(s1)), String.class);
        assertEquals(200, list.getStatusCode().value());
        assertFalse(list.getBody().contains("Lop Roi"), list.getBody());
    }

    @Test
    void teacherRemoveMember_success_TC_CL_04_01() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s1 = registerAndLogin("student1", Role.STUDENT);
        String s2 = registerAndLogin("student2", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Xoa Member");
        Long classId = classIdOf(created);
        studentJoins(s1, joinCodeOf(created));
        studentJoins(s2, joinCodeOf(created));
        assertEquals(2, memberRepository.count());

        ResponseEntity<String> res = delete(teacher, "/classes/" + classId + "/members/" + userId("student2"));
        assertEquals(200, res.getStatusCode().value());
        assertTrue(res.getBody().contains("Đã xóa thành viên khỏi lớp"), res.getBody());
        assertEquals(1, memberRepository.count());
        assertTrue(memberRepository.existsByClassIdAndStudentId(classId, userId("student1")));
        assertFalse(memberRepository.existsByClassIdAndStudentId(classId, userId("student2")));
    }

    @Test
    void leaveWithAttemptInClass_409_andEverythingKept_TC_CL_04_02() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s3 = registerAndLogin("student3", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Attempt");
        Long classId = classIdOf(created);
        studentJoins(s3, joinCodeOf(created));
        Long quizId = insertQuizInClass(classId);
        insertAttempt(quizId, userId("student3"));

        ResponseEntity<String> res = post(s3, "/classes/" + classId + "/leave");
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("MEMBER_HAS_ACTIVITY"), res.getBody());
        assertTrue(memberRepository.existsByClassIdAndStudentId(classId, userId("student3")), "membership phải còn nguyên");
        assertEquals(1, countAttempts(classId, userId("student3")), "attempt phải còn nguyên");

        // Teacher xóa cùng bạn đó cũng 409
        ResponseEntity<String> res2 = delete(teacher, "/classes/" + classId + "/members/" + userId("student3"));
        assertEquals(409, res2.getStatusCode().value());
        assertTrue(memberRepository.existsByClassIdAndStudentId(classId, userId("student3")));
        assertEquals(1, countAttempts(classId, userId("student3")));
    }

    @Test
    void removeMemberWithSubmissionInClass_409_andKept_TC_CL_04_02() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s4 = registerAndLogin("student4", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Submission");
        Long classId = classIdOf(created);
        studentJoins(s4, joinCodeOf(created));
        Long asId = insertAssignmentInClass(classId);
        insertSubmission(asId, userId("student4"));

        ResponseEntity<String> res = post(s4, "/classes/" + classId + "/leave");
        assertEquals(409, res.getStatusCode().value());
        assertTrue(res.getBody().contains("MEMBER_HAS_ACTIVITY"), res.getBody());

        ResponseEntity<String> res2 = delete(teacher, "/classes/" + classId + "/members/" + userId("student4"));
        assertEquals(409, res2.getStatusCode().value());
        assertTrue(memberRepository.existsByClassIdAndStudentId(classId, userId("student4")));
        assertEquals(1, countSubmissions(classId, userId("student4")), "submission phải còn nguyên");
    }

    @Test
    void activityInOtherClass_doesNotBlock_leaveInThisClass_CL_04_02() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s5 = registerAndLogin("student5", Role.STUDENT);
        Map<String, Object> classX = teacherCreatesClass(teacher, "Lop X");
        Map<String, Object> classY = teacherCreatesClass(teacher, "Lop Y");
        Long xId = classIdOf(classX);
        Long yId = classIdOf(classY);
        studentJoins(s5, joinCodeOf(classX));
        studentJoins(s5, joinCodeOf(classY));
        // Hoạt động của S5 ở lớp Y (khác X)
        Long quizY = insertQuizInClass(yId);
        insertAttempt(quizY, userId("student5"));

        // Rời lớp X (sạch) → 200; hoạt động ở Y không ảnh hưởng
        ResponseEntity<String> res = post(s5, "/classes/" + xId + "/leave");
        assertEquals(200, res.getStatusCode().value());
        assertFalse(memberRepository.existsByClassIdAndStudentId(xId, userId("student5")));
        // Thành viên lớp Y + attempt ở Y vẫn còn
        assertTrue(memberRepository.existsByClassIdAndStudentId(yId, userId("student5")));
        assertEquals(1, countAttempts(yId, userId("student5")));
    }

    @Test
    void roleChecks_teacherLeave_403_studentRemove_403_outsiderTeacher_403() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER);
        String teacherB = registerAndLogin("teacherb", Role.TEACHER);
        String s1 = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacherA, "Lop Quyen");
        Long classId = classIdOf(created);
        studentJoins(s1, joinCodeOf(created));

        // Teacher gọi leave → 403
        ResponseEntity<String> r1 = post(teacherA, "/classes/" + classId + "/leave");
        assertEquals(403, r1.getStatusCode().value());
        assertTrue(r1.getBody().contains("FORBIDDEN"), r1.getBody());

        // Student gọi DELETE members → 403
        ResponseEntity<String> r2 = delete(s1, "/classes/" + classId + "/members/" + userId("student1"));
        assertEquals(403, r2.getStatusCode().value());

        // Teacher ngoài lớp xóa thành viên → 403 (requireClassOwner)
        ResponseEntity<String> r3 = delete(teacherB, "/classes/" + classId + "/members/" + userId("student1"));
        assertEquals(403, r3.getStatusCode().value());

        // Student ngoài lớp tự rời → 403
        String sOut = registerAndLogin("studentout", Role.STUDENT);
        assertEquals(403, post(sOut, "/classes/" + classId + "/leave").getStatusCode().value());

        assertEquals(1, memberRepository.count(), "không thay đổi membership nào");
    }

    @Test
    void notFoundCases_leaveMissingClass_404_removeNonMember_404() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER);
        String s1 = registerAndLogin("student1", Role.STUDENT);
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop 404");
        Long classId = classIdOf(created);
        studentJoins(s1, joinCodeOf(created));

        // leave lớp không tồn tại → 404
        ResponseEntity<String> r1 = post(s1, "/classes/999999/leave");
        assertEquals(404, r1.getStatusCode().value());
        assertTrue(r1.getBody().contains("NOT_FOUND"), r1.getBody());

        // xóa studentId không phải thành viên → 404 (dùng id của chính teacher, chưa join)
        ResponseEntity<String> r2 = delete(teacher, "/classes/" + classId + "/members/" + userId("teacher1"));
        assertEquals(404, r2.getStatusCode().value());

        assertEquals(1, memberRepository.count());
    }

    @Test
    void noToken_401_bothRoutes() {
        assertEquals(401, post(null, "/classes/1/leave").getStatusCode().value());
        assertEquals(401, delete(null, "/classes/1/members/2").getStatusCode().value());
    }
}
