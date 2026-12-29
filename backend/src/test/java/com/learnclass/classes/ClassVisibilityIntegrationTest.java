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

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PB-04 (G08, GATE-PB-04-01, AC-PB-G08, TC-PB-12) — Per-user class visibility tests.
 * Verifies POST/DELETE /classes/{id}/hide (idempotent 204), GET /classes?includeHidden=false|true,
 * 401/403/404 guards, strict user isolation, direct GET /classes/{id} still 200 when hidden,
 * and CL-05 DELETE /classes/{id} on a hidden empty class returning 200 OK while cascading user_hidden_class.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassVisibilityIntegrationTest {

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
    UserHiddenClassRepository userHiddenClassRepository;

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
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM quiz");
        userHiddenClassRepository.deleteAll();
        memberRepository.deleteAll();
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role, String displayName) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", displayName, role.name()));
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
    private Map<String, Object> teacherCreatesClass(String teacherToken, String name, String description) {
        ResponseEntity<Map> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name, "description", description), bearerJson(teacherToken)),
                Map.class);
        assertEquals(201, res.getStatusCode().value());
        assertEquals(Boolean.FALSE, res.getBody().get("hidden"));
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

    private ResponseEntity<String> exchange(HttpMethod method, String token, String path) {
        return rest.exchange(base() + path, method, new HttpEntity<>(bearerJson(token)), String.class);
    }

    @SuppressWarnings("unchecked")
    private ResponseEntity<List<Map<String, Object>>> getList(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.GET, new HttpEntity<>(bearerJson(token)),
                (Class<List<Map<String, Object>>>) (Class<?>) List.class);
    }

    @Test
    void unauthenticatedRequests_return401() {
        assertEquals(401, exchange(HttpMethod.POST, null, "/classes/1/hide").getStatusCode().value());
        assertEquals(401, exchange(HttpMethod.DELETE, null, "/classes/1/hide").getStatusCode().value());
        assertEquals(401, exchange(HttpMethod.GET, null, "/classes?includeHidden=true").getStatusCode().value());
    }

    @Test
    void nonExistentClass_returns404_forTeacherAndStudent() {
        String teacher = registerAndLogin("teacher404", Role.TEACHER, "Teacher 404");
        String student = registerAndLogin("student404", Role.STUDENT, "Student 404");

        ResponseEntity<String> tHide = exchange(HttpMethod.POST, teacher, "/classes/999999/hide");
        assertEquals(404, tHide.getStatusCode().value());
        assertTrue(tHide.getBody().contains("NOT_FOUND"), tHide.getBody());

        ResponseEntity<String> tUnhide = exchange(HttpMethod.DELETE, teacher, "/classes/999999/hide");
        assertEquals(404, tUnhide.getStatusCode().value());
        assertTrue(tUnhide.getBody().contains("NOT_FOUND"), tUnhide.getBody());

        ResponseEntity<String> sHide = exchange(HttpMethod.POST, student, "/classes/999999/hide");
        assertEquals(404, sHide.getStatusCode().value());
        assertTrue(sHide.getBody().contains("NOT_FOUND"), sHide.getBody());

        ResponseEntity<String> sUnhide = exchange(HttpMethod.DELETE, student, "/classes/999999/hide");
        assertEquals(404, sUnhide.getStatusCode().value());
        assertTrue(sUnhide.getBody().contains("NOT_FOUND"), sUnhide.getBody());
    }

    @Test
    void outsiderTeacherAndNonMemberStudent_return403_withoutMutatingDb() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String teacherB = registerAndLogin("teacherb", Role.TEACHER, "Teacher B");
        String studentOut = registerAndLogin("studentout", Role.STUDENT, "Student Out");

        Map<String, Object> classA = teacherCreatesClass(teacherA, "Class A", "Class A description");
        Long classAId = classIdOf(classA);

        ResponseEntity<String> tbHide = exchange(HttpMethod.POST, teacherB, "/classes/" + classAId + "/hide");
        assertEquals(403, tbHide.getStatusCode().value());
        assertTrue(tbHide.getBody().contains("FORBIDDEN"), tbHide.getBody());

        ResponseEntity<String> tbUnhide = exchange(HttpMethod.DELETE, teacherB, "/classes/" + classAId + "/hide");
        assertEquals(403, tbUnhide.getStatusCode().value());
        assertTrue(tbUnhide.getBody().contains("FORBIDDEN"), tbUnhide.getBody());

        ResponseEntity<String> soHide = exchange(HttpMethod.POST, studentOut, "/classes/" + classAId + "/hide");
        assertEquals(403, soHide.getStatusCode().value());
        assertTrue(soHide.getBody().contains("FORBIDDEN"), soHide.getBody());

        ResponseEntity<String> soUnhide = exchange(HttpMethod.DELETE, studentOut, "/classes/" + classAId + "/hide");
        assertEquals(403, soUnhide.getStatusCode().value());
        assertTrue(soUnhide.getBody().contains("FORBIDDEN"), soUnhide.getBody());

        assertEquals(0, userHiddenClassRepository.count(), "Forbidden calls must never create hidden rows");
    }

    @Test
    void studentHideAndUnhide_idempotent_isolated_andDirectAccessStill200() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String s1 = registerAndLogin("student1", Role.STUDENT, "Student One");
        String s2 = registerAndLogin("student2", Role.STUDENT, "Student Two");

        Map<String, Object> classA = teacherCreatesClass(teacherA, "Software Engineering A", "Core class A");
        Map<String, Object> classB = teacherCreatesClass(teacherA, "Databases B", "Core class B");
        Long classAId = classIdOf(classA);
        Long classBId = classIdOf(classB);

        studentJoins(s1, joinCodeOf(classA));
        studentJoins(s1, joinCodeOf(classB));
        studentJoins(s2, joinCodeOf(classA));

        // S1 hides Class A twice — both calls idempotent 204 and preserve first hidden_at timestamp.
        assertEquals(204, exchange(HttpMethod.POST, s1, "/classes/" + classAId + "/hide").getStatusCode().value());
        String firstHiddenAt = jdbc.queryForObject(
                "SELECT hidden_at::text FROM user_hidden_class WHERE user_id = ? AND class_id = ?",
                String.class, userId("student1"), classAId);
        assertNotNull(firstHiddenAt);

        assertEquals(204, exchange(HttpMethod.POST, s1, "/classes/" + classAId + "/hide").getStatusCode().value());
        assertEquals(1, userHiddenClassRepository.countByIdClassId(classAId));
        String secondHiddenAt = jdbc.queryForObject(
                "SELECT hidden_at::text FROM user_hidden_class WHERE user_id = ? AND class_id = ?",
                String.class, userId("student1"), classAId);
        assertEquals(firstHiddenAt, secondHiddenAt, "Idempotent hide must keep original hidden_at");

        // Default GET /classes and includeHidden=false omit Class A for S1.
        List<Map<String, Object>> s1Default = getList(s1, "/classes").getBody();
        assertNotNull(s1Default);
        assertEquals(1, s1Default.size());
        assertEquals(classBId, ((Number) s1Default.get(0).get("id")).longValue());
        assertEquals(Boolean.FALSE, s1Default.get(0).get("hidden"));

        List<Map<String, Object>> s1ExplicitFalse = getList(s1, "/classes?includeHidden=false").getBody();
        assertNotNull(s1ExplicitFalse);
        assertEquals(1, s1ExplicitFalse.size());
        assertEquals(classBId, ((Number) s1ExplicitFalse.get(0).get("id")).longValue());

        // includeHidden=true returns both classes with accurate hidden flags and still omits joinCode (U-14).
        ResponseEntity<String> s1IncludeHiddenRaw = exchange(HttpMethod.GET, s1, "/classes?includeHidden=true");
        assertEquals(200, s1IncludeHiddenRaw.getStatusCode().value());
        assertFalse(s1IncludeHiddenRaw.getBody().contains("joinCode"), "Student must never see joinCode (U-14)");

        List<Map<String, Object>> s1IncludeHidden = getList(s1, "/classes?includeHidden=true").getBody();
        assertNotNull(s1IncludeHidden);
        assertEquals(2, s1IncludeHidden.size());
        Map<String, Object> itemA = s1IncludeHidden.stream()
                .filter(m -> ((Number) m.get("id")).longValue() == classAId).findFirst().orElseThrow();
        Map<String, Object> itemB = s1IncludeHidden.stream()
                .filter(m -> ((Number) m.get("id")).longValue() == classBId).findFirst().orElseThrow();
        assertEquals(Boolean.TRUE, itemA.get("hidden"));
        assertEquals(Boolean.FALSE, itemB.get("hidden"));

        // Direct URL access GET /classes/{id} still works (200 OK) while hidden.
        ResponseEntity<String> directDetail = exchange(HttpMethod.GET, s1, "/classes/" + classAId);
        assertEquals(200, directDetail.getStatusCode().value());
        assertTrue(directDetail.getBody().contains("Software Engineering A"), directDetail.getBody());

        // Isolation: S2 and Teacher A still see Class A normally with hidden=false.
        List<Map<String, Object>> s2List = getList(s2, "/classes").getBody();
        assertNotNull(s2List);
        assertEquals(1, s2List.size());
        assertEquals(classAId, ((Number) s2List.get(0).get("id")).longValue());
        assertEquals(Boolean.FALSE, s2List.get(0).get("hidden"));

        List<Map<String, Object>> teacherList = getList(teacherA, "/classes").getBody();
        assertNotNull(teacherList);
        assertEquals(2, teacherList.size());
        assertTrue(teacherList.stream().allMatch(m -> Boolean.FALSE.equals(m.get("hidden"))));

        // S1 unhides Class A twice — both calls idempotent 204 and Class A reappears in default GET /classes.
        assertEquals(204, exchange(HttpMethod.DELETE, s1, "/classes/" + classAId + "/hide").getStatusCode().value());
        assertEquals(204, exchange(HttpMethod.DELETE, s1, "/classes/" + classAId + "/hide").getStatusCode().value());
        assertEquals(0, userHiddenClassRepository.countByIdClassId(classAId));

        List<Map<String, Object>> s1AfterUnhide = getList(s1, "/classes").getBody();
        assertNotNull(s1AfterUnhide);
        assertEquals(2, s1AfterUnhide.size());
        assertTrue(s1AfterUnhide.stream().allMatch(m -> Boolean.FALSE.equals(m.get("hidden"))));
    }

    @Test
    @SuppressWarnings("unchecked")
    void teacherHideClass_isolatedFromStudents_andDeleteHiddenEmptyClass_CL05_200_cascades() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String s1 = registerAndLogin("student1", Role.STUDENT, "Student One");

        Map<String, Object> classA = teacherCreatesClass(teacherA, "Active Class A", "Shared class");
        Map<String, Object> emptyClassR = teacherCreatesClass(teacherA, "Empty Class R", "Will be hidden then deleted");
        Long classAId = classIdOf(classA);
        Long emptyClassRId = classIdOf(emptyClassR);
        studentJoins(s1, joinCodeOf(classA));

        // Teacher A hides Class A and Empty Class R.
        assertEquals(204, exchange(HttpMethod.POST, teacherA, "/classes/" + classAId + "/hide").getStatusCode().value());
        assertEquals(204, exchange(HttpMethod.POST, teacherA, "/classes/" + emptyClassRId + "/hide").getStatusCode().value());

        // Teacher A default list is empty; includeHidden=true shows both with hidden=true and joinCode intact.
        assertEquals(0, getList(teacherA, "/classes").getBody().size());
        List<Map<String, Object>> teacherAll = getList(teacherA, "/classes?includeHidden=true").getBody();
        assertEquals(2, teacherAll.size());
        assertTrue(teacherAll.stream().allMatch(m -> Boolean.TRUE.equals(m.get("hidden"))));
        assertTrue(teacherAll.stream().allMatch(m -> m.get("joinCode") != null));

        // S1 is unaffected by Teacher A hiding Class A.
        List<Map<String, Object>> s1List = getList(s1, "/classes").getBody();
        assertEquals(1, s1List.size());
        assertEquals(classAId, ((Number) s1List.get(0).get("id")).longValue());
        assertEquals(Boolean.FALSE, s1List.get(0).get("hidden"));

        // PUT /classes/{R} on a hidden class preserves hidden=true in ClassResponse.
        ResponseEntity<Map> updated = rest.exchange(
                base() + "/classes/" + emptyClassRId,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("name", "Empty Class R Renamed", "description", "Updated"), bearerJson(teacherA)),
                Map.class);
        assertEquals(200, updated.getStatusCode().value());
        assertEquals(Boolean.TRUE, updated.getBody().get("hidden"));

        // Direct GET /classes/{R} still returns 200 while hidden.
        assertEquals(200, exchange(HttpMethod.GET, teacherA, "/classes/" + emptyClassRId).getStatusCode().value());

        // CL-05: Deleting the hidden empty class R succeeds with 200 OK and cascades user_hidden_class cleanly.
        assertEquals(1, userHiddenClassRepository.countByIdClassId(emptyClassRId));
        ResponseEntity<String> delRes = exchange(HttpMethod.DELETE, teacherA, "/classes/" + emptyClassRId);
        assertEquals(200, delRes.getStatusCode().value());
        assertTrue(delRes.getBody().contains("Đã xóa lớp học"), delRes.getBody());

        assertFalse(classRepository.existsById(emptyClassRId), "Deleted empty class must be gone from classes");
        assertEquals(0, userHiddenClassRepository.countByIdClassId(emptyClassRId),
                "ON DELETE CASCADE must remove user_hidden_class rows for deleted class");

        // Teacher A's remaining hidden class A stays untouched.
        assertEquals(1, userHiddenClassRepository.countByIdClassId(classAId));
        List<Map<String, Object>> teacherAfterDelete = getList(teacherA, "/classes?includeHidden=true").getBody();
        assertEquals(1, teacherAfterDelete.size());
        assertEquals(classAId, ((Number) teacherAfterDelete.get(0).get("id")).longValue());
    }

    @Test
    void func01_studentHidesClass_leaves_andRejoins_isVisibleImmediatelyAndNoStaleHiddenRow() {
        String teacher = registerAndLogin("teacher_f1a", Role.TEACHER, "Teacher F1A");
        String student = registerAndLogin("student_f1a", Role.STUDENT, "Student F1A");

        Map<String, Object> cls = teacherCreatesClass(teacher, "Software Engineering", "FUNC-01 leave rejoin");
        Long classId = classIdOf(cls);
        String code = joinCodeOf(cls);
        Long studentId = userId("student_f1a");

        studentJoins(student, code);
        assertEquals(204, exchange(HttpMethod.POST, student, "/classes/" + classId + "/hide").getStatusCode().value());
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId));
        assertEquals(0, getList(student, "/classes").getBody().size());

        // Student leaves class -> stale user_hidden_class row must be deleted in same transaction.
        ResponseEntity<String> leaveRes = exchange(HttpMethod.POST, student, "/classes/" + classId + "/leave");
        assertEquals(200, leaveRes.getStatusCode().value());
        assertFalse(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId),
                "leaveClass must remove student's stale user_hidden_class row");

        // Student rejoins with join code -> class appears immediately in default Active GET /classes.
        studentJoins(student, code);
        List<Map<String, Object>> activeList = getList(student, "/classes").getBody();
        assertNotNull(activeList);
        assertEquals(1, activeList.size());
        assertEquals(classId, ((Number) activeList.get(0).get("id")).longValue());
        assertEquals(Boolean.FALSE, activeList.get(0).get("hidden"));
        assertFalse(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId));
    }

    @Test
    void func01_studentHidesClass_removedByTeacher_andRejoins_isVisibleImmediatelyAndNoStaleHiddenRow() {
        String teacher = registerAndLogin("teacher_f1b", Role.TEACHER, "Teacher F1B");
        String student = registerAndLogin("student_f1b", Role.STUDENT, "Student F1B");

        Map<String, Object> cls = teacherCreatesClass(teacher, "Distributed Systems", "FUNC-01 remove rejoin");
        Long classId = classIdOf(cls);
        String code = joinCodeOf(cls);
        Long studentId = userId("student_f1b");

        studentJoins(student, code);
        assertEquals(204, exchange(HttpMethod.POST, student, "/classes/" + classId + "/hide").getStatusCode().value());
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId));

        // Teacher removes student -> stale user_hidden_class row must be deleted in same transaction.
        ResponseEntity<String> removeRes = exchange(
                HttpMethod.DELETE, teacher, "/classes/" + classId + "/members/" + studentId);
        assertEquals(200, removeRes.getStatusCode().value());
        assertFalse(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId),
                "removeMember must remove student's stale user_hidden_class row");

        // Student rejoins -> class appears immediately in default Active GET /classes.
        studentJoins(student, code);
        List<Map<String, Object>> activeList = getList(student, "/classes").getBody();
        assertNotNull(activeList);
        assertEquals(1, activeList.size());
        assertEquals(classId, ((Number) activeList.get(0).get("id")).longValue());
        assertEquals(Boolean.FALSE, activeList.get(0).get("hidden"));
        assertFalse(userHiddenClassRepository.existsByIdUserIdAndIdClassId(studentId, classId));
    }

    @Test
    void func01_leaveOrRemove409Rollback_preservesHiddenRow_andIsolatesOtherUsersHiddenState() {
        String teacher = registerAndLogin("teacher_f1c", Role.TEACHER, "Teacher F1C");
        String s1 = registerAndLogin("student_f1c1", Role.STUDENT, "Student F1C1");
        String s2 = registerAndLogin("student_f1c2", Role.STUDENT, "Student F1C2");

        Map<String, Object> cls = teacherCreatesClass(teacher, "Operating Systems", "FUNC-01 rollback & isolation");
        Long classId = classIdOf(cls);
        String code = joinCodeOf(cls);
        Long teacherId = userId("teacher_f1c");
        Long s1Id = userId("student_f1c1");
        Long s2Id = userId("student_f1c2");

        studentJoins(s1, code);
        studentJoins(s2, code);

        // Teacher, S1, and S2 all hide the class.
        assertEquals(204, exchange(HttpMethod.POST, teacher, "/classes/" + classId + "/hide").getStatusCode().value());
        assertEquals(204, exchange(HttpMethod.POST, s1, "/classes/" + classId + "/hide").getStatusCode().value());
        assertEquals(204, exchange(HttpMethod.POST, s2, "/classes/" + classId + "/hide").getStatusCode().value());
        assertEquals(3, userHiddenClassRepository.countByIdClassId(classId));

        // Give S1 an activity (quiz attempt) in this class so leave/remove must return 409 and roll back.
        Long quizId = jdbc.queryForObject(
                "INSERT INTO quiz (class_id, title, status, created_at) "
                        + "VALUES (?, 'Activity Quiz', 'PUBLISHED', clock_timestamp()) RETURNING id",
                Long.class, classId);
        jdbc.update(
                "INSERT INTO quiz_attempt (quiz_id, student_id, status, start_time, effective_end_time, presentation_order) "
                        + "VALUES (?, ?, 'IN_PROGRESS', clock_timestamp(), clock_timestamp() + interval '30 minutes', '[]'::jsonb)",
                quizId, s1Id);

        ResponseEntity<String> leave409 = exchange(HttpMethod.POST, s1, "/classes/" + classId + "/leave");
        assertEquals(409, leave409.getStatusCode().value());
        assertTrue(leave409.getBody().contains("MEMBER_HAS_ACTIVITY"), leave409.getBody());
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(s1Id, classId),
                "409 rollback on leaveClass must preserve S1 hidden row");

        ResponseEntity<String> remove409 = exchange(
                HttpMethod.DELETE, teacher, "/classes/" + classId + "/members/" + s1Id);
        assertEquals(409, remove409.getStatusCode().value());
        assertTrue(remove409.getBody().contains("MEMBER_HAS_ACTIVITY"), remove409.getBody());
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(s1Id, classId),
                "409 rollback on removeMember must preserve S1 hidden row");

        // S2 (no activity) leaves -> only S2's hidden row is removed; Teacher and S1 hidden rows stay untouched.
        assertEquals(200, exchange(HttpMethod.POST, s2, "/classes/" + classId + "/leave").getStatusCode().value());
        assertFalse(userHiddenClassRepository.existsByIdUserIdAndIdClassId(s2Id, classId),
                "S2 hidden row must be cleared on leave");
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(teacherId, classId),
                "Teacher hidden row must remain untouched when S2 leaves");
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(s1Id, classId),
                "S1 hidden row must remain untouched when S2 leaves");
        assertEquals(2, userHiddenClassRepository.countByIdClassId(classId));
    }

    @Test
    @SuppressWarnings("unchecked")
    void qa10_rejoinHiddenClass_returnsAlreadyJoinedTrueAndHiddenTrue_withoutUnhiding() {
        String teacher = registerAndLogin("teacher_qa10", Role.TEACHER, "Teacher QA10");
        String student = registerAndLogin("student_qa10", Role.STUDENT, "Student QA10");

        Map<String, Object> cls = teacherCreatesClass(teacher, "Hidden Rejoin Class", "QA-10 test");
        Long classId = classIdOf(cls);
        String code = joinCodeOf(cls);

        ResponseEntity<Map> firstJoin = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(student)), Map.class);
        assertEquals(200, firstJoin.getStatusCode().value());
        assertEquals(Boolean.FALSE, firstJoin.getBody().get("alreadyJoined"));
        assertEquals(Boolean.FALSE, firstJoin.getBody().get("hidden"));

        assertEquals(204, exchange(HttpMethod.POST, student, "/classes/" + classId + "/hide").getStatusCode().value());

        ResponseEntity<Map> hiddenRejoin = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(student)), Map.class);
        assertEquals(200, hiddenRejoin.getStatusCode().value());
        assertEquals(Boolean.TRUE, hiddenRejoin.getBody().get("alreadyJoined"));
        assertEquals(Boolean.TRUE, hiddenRejoin.getBody().get("hidden"));
        assertTrue(userHiddenClassRepository.existsByIdUserIdAndIdClassId(userId("student_qa10"), classId),
                "Rejoining a hidden class must keep it hidden");
    }
}
