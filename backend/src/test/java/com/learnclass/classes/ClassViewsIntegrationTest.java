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

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-02 backend tests — AC-CL-02, TC-CL-02-01 + TC-AU-04-01 (403 thật với lớp).
 * Server thật RANDOM_PORT. Danh sách/chi tiết theo vai trò, members chỉ Teacher,
 * PUT chỉ chủ lớp, lớp không tồn tại 404, không token 401.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassViewsIntegrationTest {

    private static final Pattern JOIN_CODE = Pattern.compile("^[A-Z0-9]{6}$");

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

    String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
        classRepository.deleteAll();
        userRepository.deleteAll();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void tearDown() {
        // Dọn cả sau test cuối để không để row mồ côi làm hỏng các test class khác ở lần chạy sau
        memberRepository.deleteAll();
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role, String displayName) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", displayName, role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private HttpHeaders bearerJson(String token) {
        HttpHeaders h = new HttpHeaders();
        if (token != null) h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    /** Teacher tạo lớp qua API thật, trả về body (chứa id + joinCode). */
    @SuppressWarnings("unchecked")
    private Map<String, Object> teacherCreatesClass(String teacherToken, String name) {
        ResponseEntity<Map> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name, "description", "mo ta lop"), bearerJson(teacherToken)),
                Map.class);
        assertEquals(201, res.getStatusCode().value());
        return res.getBody();
    }

    private Long classIdOf(Map<String, Object> created) {
        return ((Number) created.get("id")).longValue();
    }

    private String joinCodeOf(Map<String, Object> created) {
        return (String) created.get("joinCode");
    }

    private ResponseEntity<String> get(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.GET, new HttpEntity<>(bearerJson(token)), String.class);
    }

    @SuppressWarnings("unchecked")
    private ResponseEntity<List<Map<String, Object>>> getList(String token, String path) {
        return rest.exchange(base() + path, HttpMethod.GET, new HttpEntity<>(bearerJson(token)),
                (Class<List<Map<String, Object>>>) (Class<?>) List.class);
    }

    private ResponseEntity<String> put(String token, String path, Object body) {
        return rest.exchange(base() + path, HttpMethod.PUT, new HttpEntity<>(body, bearerJson(token)), String.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void teacherListShowsOnlyOwnedClasses_withJoinCode() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String teacherB = registerAndLogin("teacherb", Role.TEACHER, "Teacher B");
        teacherCreatesClass(teacherA, "Lop Mot");
        teacherCreatesClass(teacherA, "Lop Hai");
        teacherCreatesClass(teacherB, "Lop Cua B");

        ResponseEntity<List<Map<String, Object>>> res = getList(teacherA, "/classes");
        assertEquals(200, res.getStatusCode().value());
        List<Map<String, Object>> list = res.getBody();
        assertNotNull(list);
        assertEquals(2, list.size(), "Teacher chỉ thấy lớp mình sở hữu");
        for (Map<String, Object> item : list) {
            assertTrue(JOIN_CODE.matcher((String) item.get("joinCode")).matches());
            assertFalse(item.containsKey("joinedAt"));
        }

        ResponseEntity<List<Map<String, Object>>> resB = getList(teacherB, "/classes");
        assertEquals(1, resB.getBody().size());
        assertEquals("Lop Cua B", resB.getBody().get(0).get("name"));
    }

    @Test
    void studentListShowsJoinedClasses_withJoinedAt_noJoinCode() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER, "Teacher One");
        String student = registerAndLogin("student1", Role.STUDENT, "Student One");
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Ma");
        String code = joinCodeOf(created);
        rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(student)), Map.class);

        // Raw string để khẳng định KHÔNG có key joinCode trong JSON (U-14)
        ResponseEntity<String> res = get(student, "/classes");
        assertEquals(200, res.getStatusCode().value());
        String body = res.getBody();
        assertNotNull(body);
        assertTrue(body.contains("\"joinedAt\""), body);
        assertFalse(body.contains("joinCode"), "Student không được nhận joinCode (U-14): " + body);
        assertTrue(body.contains("Lop Co Ma"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void ownerDetailIsFull_memberDetailIsLimited() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER, "Cô Giáo A");
        String student = registerAndLogin("student1", Role.STUDENT, "Học Sinh S");
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Chi Tiet");
        Long classId = classIdOf(created);
        String code = joinCodeOf(created);
        rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(student)), Map.class);

        // Teacher chủ lớp: đủ trường incl joinCode + teacherName
        ResponseEntity<String> ownerRes = get(teacher, "/classes/" + classId);
        assertEquals(200, ownerRes.getStatusCode().value());
        String ownerBody = ownerRes.getBody();
        assertTrue(ownerBody.contains("\"joinCode\":\"" + code + "\""), ownerBody);
        assertTrue(ownerBody.contains("\"teacherName\":\"Cô Giáo A\""), ownerBody);
        assertTrue(ownerBody.contains("\"teacherId\""), ownerBody);

        // Student thành viên: thông tin chung + teacherName, KHÔNG joinCode
        ResponseEntity<String> memberRes = get(student, "/classes/" + classId);
        assertEquals(200, memberRes.getStatusCode().value());
        String memberBody = memberRes.getBody();
        assertTrue(memberBody.contains("Lop Chi Tiet"), memberBody);
        assertTrue(memberBody.contains("\"teacherName\":\"Cô Giáo A\""), memberBody);
        assertFalse(memberBody.contains("joinCode"), "Student không thấy joinCode (U-14): " + memberBody);
    }

    @Test
    @SuppressWarnings("unchecked")
    void membersList_teacherOwnerOnly_withStudentInfo() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER, "Teacher One");
        String studentS = registerAndLogin("students", Role.STUDENT, "Student S");
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Co Member");
        Long classId = classIdOf(created);
        rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", joinCodeOf(created)), bearerJson(studentS)), Map.class);

        // Teacher chủ lớp: 200, danh sách có S + joinedAt
        ResponseEntity<List<Map<String, Object>>> res = getList(teacher, "/classes/" + classId + "/members");
        assertEquals(200, res.getStatusCode().value());
        List<Map<String, Object>> members = res.getBody();
        assertEquals(1, members.size());
        assertEquals("students", members.get(0).get("username"));
        assertEquals("Student S", members.get(0).get("displayName"));
        assertNotNull(members.get(0).get("joinedAt"));

        // Student (kể cả thành viên) → 403 (U-14)
        ResponseEntity<String> studentRes = get(studentS, "/classes/" + classId + "/members");
        assertEquals(403, studentRes.getStatusCode().value());
        assertTrue(studentRes.getBody().contains("FORBIDDEN"), studentRes.getBody());
    }

    @Test
    @SuppressWarnings("unchecked")
    void updateByOwnerWorks_othersForbidden_andPersisted() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String teacherB = registerAndLogin("teacherb", Role.TEACHER, "Teacher B");
        String student = registerAndLogin("student1", Role.STUDENT, "Student One");
        Map<String, Object> created = teacherCreatesClass(teacherA, "Ten Cu");
        Long classId = classIdOf(created);
        rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", joinCodeOf(created)), bearerJson(student)), Map.class);

        // Chủ lớp sửa → 200 + ClassResponse mới
        ResponseEntity<String> ok = put(teacherA, "/classes/" + classId,
                Map.of("name", "Ten Moi", "description", "mo ta moi"));
        assertEquals(200, ok.getStatusCode().value());
        assertTrue(ok.getBody().contains("Ten Moi"), ok.getBody());

        // GET lại phản ánh thông tin mới
        ResponseEntity<String> after = get(teacherA, "/classes/" + classId);
        assertTrue(after.getBody().contains("Ten Moi"), after.getBody());
        assertTrue(after.getBody().contains("mo ta moi"), after.getBody());

        // Teacher khác → 403, Student → 403
        assertEquals(403, put(teacherB, "/classes/" + classId, Map.of("name", "Hack", "description", "x")).getStatusCode().value());
        assertEquals(403, put(student, "/classes/" + classId, Map.of("name", "Hack", "description", "x")).getStatusCode().value());
        // DB không đổi
        ResponseEntity<String> afterForbidden = get(teacherA, "/classes/" + classId);
        assertTrue(afterForbidden.getBody().contains("Ten Moi"), afterForbidden.getBody());
    }

    @Test
    void outsiderGets403_andNoClassData_TC_AU_04_01() {
        String teacherA = registerAndLogin("teachera", Role.TEACHER, "Teacher A");
        String teacherB = registerAndLogin("teacherb", Role.TEACHER, "Teacher B");
        String studentIn = registerAndLogin("studentin", Role.STUDENT, "Student In");
        String studentOut = registerAndLogin("studentout", Role.STUDENT, "Student Out");
        Map<String, Object> created = teacherCreatesClass(teacherA, "Lop Bi Mat");
        Long classId = classIdOf(created);
        String code = joinCodeOf(created);
        rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(studentIn)), Map.class);

        // TC-AU-04-01: Teacher ngoài lớp → 403, body KHÔNG chứa dữ liệu lớp nào
        ResponseEntity<String> r1 = get(teacherB, "/classes/" + classId);
        assertEquals(403, r1.getStatusCode().value());
        assertTrue(r1.getBody().contains("FORBIDDEN"), r1.getBody());
        assertFalse(r1.getBody().contains("Lop Bi Mat"), r1.getBody());
        assertFalse(r1.getBody().contains(code), r1.getBody());

        // Student ngoài lớp → 403; Teacher ngoài lớp PUT/members → 403
        assertEquals(403, get(studentOut, "/classes/" + classId).getStatusCode().value());
        assertEquals(403, put(teacherB, "/classes/" + classId, Map.of("name", "Hack", "description", "x")).getStatusCode().value());
        assertEquals(403, get(teacherB, "/classes/" + classId + "/members").getStatusCode().value());
        assertEquals(403, get(studentIn, "/classes/" + classId + "/members").getStatusCode().value());
    }

    @Test
    void updateValidation_400_fieldErrors_name() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER, "Teacher One");
        Map<String, Object> created = teacherCreatesClass(teacher, "Lop Validate");
        Long classId = classIdOf(created);

        for (String bad : new String[]{"", "ab", "   "}) {
            ResponseEntity<String> res = put(teacher, "/classes/" + classId, Map.of("name", bad, "description", "x"));
            assertEquals(400, res.getStatusCode().value(), "name=" + bad);
            assertTrue(res.getBody().contains("\"name\""), res.getBody());
        }
    }

    @Test
    void getNonExistentClass_404() {
        String teacher = registerAndLogin("teacher1", Role.TEACHER, "Teacher One");
        ResponseEntity<String> res = get(teacher, "/classes/999999");
        assertEquals(404, res.getStatusCode().value());
        assertTrue(res.getBody().contains("NOT_FOUND"), res.getBody());
    }

    @Test
    void noToken_401() {
        assertEquals(401, get(null, "/classes").getStatusCode().value());
        assertEquals(401, get(null, "/classes/1").getStatusCode().value());
        assertEquals(401, get(null, "/classes/1/members").getStatusCode().value());
        assertEquals(401, put(null, "/classes/1", Map.of("name", "abc", "description", "x")).getStatusCode().value());
    }
}
