package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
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
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-06.01..06.03 integration tests — lọc Quiz theo thời điểm tham gia lớp (Spec §5.5, U-08, AC-CL-06).
 *
 * <p>Phủ:
 * <ul>
 *   <li>CL-06.02: Student vào muộn không thấy Quiz đã đóng trước lúc vào, vẫn thấy Quiz còn hạn;
 *       Student vào trước hạn vẫn thấy Quiz đã đóng (giữ nguyên hành vi cũ); biên joined_at == deadline
 *       vẫn thuộc diện phải làm (Spec §5.5 dùng {@code <=}).</li>
 *   <li>CL-06.03: mở trực tiếp Quiz đã đóng trước lúc vào → 403 QUIZ_NOT_ELIGIBLE, cùng errorCode/message
 *       với QZ-04 start attempt (một nguồn duy nhất qua {@code QuizService.quizNotEligible()}).</li>
 *   <li>Teacher vẫn thấy đủ danh sách (kể cả DRAFT và Quiz đã đóng).</li>
 * </ul>
 *
 * <p>Không chạy TC-CL-06-01/02 đầy đủ: cần Assignment (AS-02/AS-03) và thống kê LP (Sprint 3).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizLateJoinAccessIntegrationTest {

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
    QuizRepository quizRepository;

    @Autowired
    JdbcTemplate jdbc;

    private String ownerToken;
    private String earlyStudentToken;
    private String lateStudentToken;
    private String boundaryStudentToken;
    private Clazz clazz;
    private Quiz closedQuiz;
    private Quiz openQuiz;
    private Quiz draftQuiz;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        ownerToken = registerAndLogin("cl0603_owner", Role.TEACHER);
        earlyStudentToken = registerAndLogin("cl0603_early", Role.STUDENT);
        lateStudentToken = registerAndLogin("cl0603_late", Role.STUDENT);
        boundaryStudentToken = registerAndLogin("cl0603_boundary", Role.STUDENT);

        User owner = userRepository.findByUsername("cl0603_owner").orElseThrow();
        User early = userRepository.findByUsername("cl0603_early").orElseThrow();
        User late = userRepository.findByUsername("cl0603_late").orElseThrow();
        User boundary = userRepository.findByUsername("cl0603_boundary").orElseThrow();

        Instant now = Instant.now();
        Instant closedDeadline = now.minusSeconds(3600);   // Quiz A đóng 1 giờ trước
        Instant openDeadline = now.plusSeconds(7200);      // Quiz B còn hạn 2 giờ

        clazz = classRepository.save(new Clazz("CL06 Class", "Late join", "CL06AA", owner.getId()));

        // early: vào lớp 3 giờ trước (trước deadline A) — thuộc diện phải làm A
        classMemberRepository.save(new ClassMember(clazz.getId(), early.getId(), now.minusSeconds(3 * 3600)));
        // late: vào lớp 30 phút trước (sau deadline A) — không thuộc diện phải làm A
        classMemberRepository.save(new ClassMember(clazz.getId(), late.getId(), now.minusSeconds(1800)));
        // boundary: vào đúng thời điểm deadline A — Spec §5.5 dùng <= nên vẫn thuộc diện
        classMemberRepository.save(new ClassMember(clazz.getId(), boundary.getId(), closedDeadline));

        Quiz closed = new Quiz(clazz.getId(), "Closed Quiz A", "Đã đóng trước lúc vào", closedDeadline, 30, false, false);
        closed.setStatus(QuizStatus.PUBLISHED);
        closedQuiz = quizRepository.saveAndFlush(closed);

        Quiz open = new Quiz(clazz.getId(), "Open Quiz B", "Còn hạn", openDeadline, 30, false, false);
        open.setStatus(QuizStatus.PUBLISHED);
        openQuiz = quizRepository.saveAndFlush(open);

        draftQuiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Draft Quiz C", null, null, null, false, false));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM quiz_answer");
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM question_option");
        jdbc.update("DELETE FROM question");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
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

    private List<Map<String, Object>> listQuizzes(String token) {
        ResponseEntity<List<Map<String, Object>>> res = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(token)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        return res.getBody();
    }

    private static List<Long> idsOf(List<Map<String, Object>> quizzes) {
        return quizzes.stream().map(q -> ((Number) q.get("id")).longValue()).toList();
    }

    // ================= CL-06.02 — lọc danh sách =================

    @Test
    void lateStudentList_hidesQuizClosedBeforeJoin_keepsOpenQuiz_CL0602() {
        List<Map<String, Object>> list = listQuizzes(lateStudentToken);
        List<Long> ids = idsOf(list);

        assertFalse(ids.contains(closedQuiz.getId()),
                "Quiz đã đóng trước lúc Student vào lớp phải bị ẩn khỏi danh sách");
        assertTrue(ids.contains(openQuiz.getId()),
                "Quiz còn hạn phải hiển thị cho Student vào muộn");
        assertFalse(ids.contains(draftQuiz.getId()), "Student không bao giờ thấy DRAFT");
        assertEquals(1, list.size());
    }

    @Test
    void earlyStudentList_stillSeesQuizClosedAfterJoin() {
        List<Long> ids = idsOf(listQuizzes(earlyStudentToken));

        assertTrue(ids.contains(closedQuiz.getId()),
                "Student vào lớp trước deadline vẫn thấy Quiz đã đóng (giữ nguyên hành vi QZ-01.03)");
        assertTrue(ids.contains(openQuiz.getId()));
        assertFalse(ids.contains(draftQuiz.getId()));
    }

    @Test
    void boundaryStudentJoinedExactlyAtDeadline_isEligible() {
        List<Long> ids = idsOf(listQuizzes(boundaryStudentToken));

        assertTrue(ids.contains(closedQuiz.getId()),
                "Spec §5.5 dùng joined_at <= deadline: vào đúng deadline vẫn thuộc diện phải làm");
    }

    // ================= CL-06.03 — truy cập chi tiết =================

    @Test
    void lateStudentDirectDetail_closedQuiz_403QuizNotEligible_sameAsStartAttempt_CL0603() {
        ResponseEntity<Map> detail = rest.exchange(
                base() + "/quizzes/" + closedQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(lateStudentToken)), Map.class);

        assertEquals(HttpStatus.FORBIDDEN, detail.getStatusCode());
        assertEquals(QuizService.QUIZ_NOT_ELIGIBLE_CODE, detail.getBody().get("errorCode"));
        assertEquals(QuizService.QUIZ_NOT_ELIGIBLE_MESSAGE, detail.getBody().get("message"));
        assertFalse(String.valueOf(detail.getBody()).contains("Closed Quiz A"),
                "Không được rò rỉ nội dung Quiz bị từ chối");

        // Cùng errorCode/message với QZ-04 start attempt (một nguồn duy nhất)
        ResponseEntity<Map> start = rest.exchange(
                base() + "/quizzes/" + closedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(lateStudentToken)), Map.class);
        assertEquals(HttpStatus.FORBIDDEN, start.getStatusCode());
        assertEquals(detail.getBody().get("errorCode"), start.getBody().get("errorCode"));
        assertEquals(detail.getBody().get("message"), start.getBody().get("message"));
    }

    @Test
    void lateStudentDirectDetail_openQuiz_200() {
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + openQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(lateStudentToken)), Map.class);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("Open Quiz B", res.getBody().get("title"));
        assertEquals("PUBLISHED", res.getBody().get("status"));
    }

    @Test
    void earlyStudentDirectDetail_closedQuiz_still200() {
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + closedQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(earlyStudentToken)), Map.class);

        assertEquals(HttpStatus.OK, res.getStatusCode(),
                "Student vào trước deadline vẫn mở được Quiz đã đóng (không bị CL-06.03 chặn nhầm)");
        assertEquals("Closed Quiz A", res.getBody().get("title"));
    }

    // ================= Teacher giữ nguyên hành vi =================

    @Test
    void teacherList_seesAllQuizzes_includingClosedAndDraft() {
        List<Map<String, Object>> list = listQuizzes(ownerToken);
        List<Long> ids = idsOf(list);

        assertEquals(3, list.size());
        assertTrue(ids.containsAll(List.of(closedQuiz.getId(), openQuiz.getId(), draftQuiz.getId())),
                "Teacher chủ lớp thấy đủ Quiz, không bị lọc theo joined_at");
    }

    @Test
    void teacherDirectDetail_closedQuiz_still200() {
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + closedQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("Closed Quiz A", res.getBody().get("title"));
    }
}
