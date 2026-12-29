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

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-03 backend tests — AC-CL-03, TC-CL-03-01/02, §11 case 1. Server thật RANDOM_PORT.
 * Student join bằng mã (trim+uppercase), idempotent khi join lặp, đúng 1 bản ghi khi
 * đồng thời; mã sai định dạng 400, mã không tồn tại 404, Teacher 403, không token 401.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassJoinIntegrationTest {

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
        // Dọn cả sau test cuối để không để row classes/class_member mồ côi làm hỏng các test class khác ở lần chạy sau
        memberRepository.deleteAll();
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", username + " name", role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private HttpHeaders bearerJson(String token) {
        HttpHeaders h = new HttpHeaders();
        if (token != null) h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    /** Teacher tạo lớp qua API thật, trả về joinCode của lớp. */
    private String teacherCreatesClass(String teacherToken) {
        ResponseEntity<Map> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", "Lop Co Ma", "description", "mo ta"), bearerJson(teacherToken)),
                Map.class);
        assertEquals(201, res.getStatusCode().value());
        return (String) res.getBody().get("joinCode");
    }

    private ResponseEntity<Map> join(String token, String code) {
        return rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(token)), Map.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void studentJoinsWithLowercaseCode_200_andMembershipSaved() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        String code = teacherCreatesClass(teacherToken);

        // Student gõ mã thường → server tự uppercase (§5.1)
        ResponseEntity<Map> res = join(studentToken, "  " + code.toLowerCase() + "  ");
        assertEquals(200, res.getStatusCode().value());
        Map<String, Object> body = res.getBody();
        assertNotNull(body);
        assertEquals(code, body.get("joinCode"));
        assertEquals("Lop Co Ma", body.get("name"));
        assertNotNull(body.get("joinedAt"), "joinedAt phải có (giờ server)");
        assertNotNull(body.get("teacherId"));
        assertEquals(false, body.get("alreadyJoined"));
        assertEquals(false, body.get("hidden"));

        assertEquals(1, memberRepository.count());
        ClassMember m = memberRepository.findAll().get(0);
        assertNotNull(m.getJoinedAt());
        Long studentId = userRepository.findByUsername("student1").orElseThrow().getId();
        assertEquals(studentId, m.getStudentId());
    }

    @Test
    @SuppressWarnings("unchecked")
    void joinTwiceIsIdempotent_singleMembership_originalJoinedAtKept() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        String code = teacherCreatesClass(teacherToken);

        ResponseEntity<Map> r1 = join(studentToken, code);
        ResponseEntity<Map> r2 = join(studentToken, code.toLowerCase());

        assertEquals(200, r1.getStatusCode().value());
        assertEquals(200, r2.getStatusCode().value(), "join lặp phải trả 200 idempotent");
        assertEquals(false, r1.getBody().get("alreadyJoined"));
        assertEquals(false, r1.getBody().get("hidden"));
        assertEquals(true, r2.getBody().get("alreadyJoined"));
        assertEquals(false, r2.getBody().get("hidden"));
        assertEquals(1, memberRepository.count(), "không được tạo bản ghi trùng");
        // joinedAt trả về ở lần 2 phải đúng bằng bản ghi gốc trong DB (so qua Instant, không so chuỗi JSON vì DB làm tròn micro giây)
        ClassMember original = memberRepository.findAll().get(0);
        assertEquals(original.getJoinedAt(), java.time.Instant.parse((String) r2.getBody().get("joinedAt")),
                "joinedAt phải giữ nguyên bản ghi gốc");
    }

    @Test
    void concurrentJoin_twoRequestsExactlyOneMembership() throws Exception {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        String code = teacherCreatesClass(teacherToken);

        // §11 case 1: 2 request đồng thời (mã thường + mã hoa)
        ExecutorService ex = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> f1 = ex.submit(() -> join(studentToken, code.toLowerCase()));
            Future<ResponseEntity<Map>> f2 = ex.submit(() -> join(studentToken, code.toUpperCase()));
            ResponseEntity<Map> r1 = f1.get(15, TimeUnit.SECONDS);
            ResponseEntity<Map> r2 = f2.get(15, TimeUnit.SECONDS);
            assertEquals(200, r1.getStatusCode().value());
            assertEquals(200, r2.getStatusCode().value());
            assertNotEquals(r1.getBody().get("alreadyJoined"), r2.getBody().get("alreadyJoined"),
                    "đúng một request là lần tham gia mới");
        } finally {
            ex.shutdownNow();
        }
        assertEquals(1, memberRepository.count(), "đồng thời join vẫn chỉ tạo đúng 1 membership (uq_class_member)");
    }

    @Test
    void badFormatCodeReturns400_noMembership() {
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        teacherCreatesClass(teacherToken);

        for (String bad : new String[]{"", "abc12", "ABC12!", "ABCDEFG"}) {
            ResponseEntity<String> res = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                    new HttpEntity<>(Map.of("joinCode", bad), bearerJson(studentToken)), String.class);
            assertEquals(400, res.getStatusCode().value(), "code=" + bad);
            assertTrue(res.getBody().contains("\"joinCode\""), res.getBody());
        }
        assertEquals(0, memberRepository.count());
    }

    @Test
    void validFormatButNotExistsReturns404_noMembership() {
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        ResponseEntity<String> res = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", "ZZZZZZ"), bearerJson(studentToken)), String.class);
        assertEquals(404, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"NOT_FOUND\""), res.getBody());
        assertEquals(0, memberRepository.count());
    }

    @Test
    void teacherCannotJoin_403_noMembership() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        String otherTeacherToken = registerAndLogin("teacher2", Role.TEACHER);
        String code = teacherCreatesClass(teacherToken);

        ResponseEntity<String> res = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", code), bearerJson(otherTeacherToken)), String.class);
        assertEquals(403, res.getStatusCode().value(), "ma trận §4.2: Teacher không được join lớp");
        assertTrue(res.getBody().contains("\"FORBIDDEN\""), res.getBody());
        assertEquals(0, memberRepository.count());
    }

    @Test
    void joinWithoutTokenReturns401() {
        ResponseEntity<String> res = rest.exchange(base() + "/classes/join", HttpMethod.POST,
                new HttpEntity<>(Map.of("joinCode", "ABC123"), bearerJson(null)), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }
}
