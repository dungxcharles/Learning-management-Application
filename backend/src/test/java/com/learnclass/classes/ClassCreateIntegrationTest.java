package com.learnclass.classes;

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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CL-01 backend tests — AC-CL-01, TC-CL-01-01. Server thật RANDOM_PORT.
 * Teacher tạo lớp → 201 + joinCode ^[A-Z0-9]{6}$ duy nhất, teacherId từ phiên;
 * Student → 403; validation §5.1; không token → 401.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassCreateIntegrationTest {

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

    String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        classRepository.deleteAll();
        userRepository.deleteAll();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void tearDown() {
        // Dọn cả sau test cuối để không để row classes mồ côi làm hỏng các test class khác ở lần chạy sau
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

    private ResponseEntity<Map> createClass(String token, String name, String description) {
        return rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name == null ? "" : name,
                        "description", description == null ? "" : description), bearerJson(token)),
                Map.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void teacherCreatesTwoClasses_distinctValidJoinCodes_teacherFromSession() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        Long teacherId = userRepository.findByUsername("teacher1").orElseThrow().getId();

        ResponseEntity<Map> r1 = createClass(teacherToken, "Lop Mot", "Mo ta 1");
        ResponseEntity<Map> r2 = createClass(teacherToken, "Lop Hai", null);

        assertEquals(201, r1.getStatusCode().value());
        assertEquals(201, r2.getStatusCode().value());

        String code1 = (String) r1.getBody().get("joinCode");
        String code2 = (String) r2.getBody().get("joinCode");
        assertTrue(JOIN_CODE.matcher(code1).matches(), "joinCode phải khớp ^[A-Z0-9]{6}$: " + code1);
        assertTrue(JOIN_CODE.matcher(code2).matches(), "joinCode phải khớp ^[A-Z0-9]{6}$: " + code2);
        assertNotEquals(code1, code2, "hai lớp phải có mã khác nhau");

        // teacherId từ phiên, không từ payload
        assertEquals(teacherId, ((Number) r1.getBody().get("teacherId")).longValue());
        assertEquals(teacherId, ((Number) r2.getBody().get("teacherId")).longValue());
        assertEquals("Lop Mot", r1.getBody().get("name"));
        assertEquals(2, classRepository.count());
    }

    /** KT-008: mô tả toàn khoảng trắng lưu NULL khi tạo và sửa, như Quiz và Document. */
    @Test
    void blankDescriptionIsStoredAsNullOnCreateAndUpdate() {
        String token = registerAndLogin("teacher1", Role.TEACHER);
        ResponseEntity<Map> created = createClass(token, "Lop Mot", " \n\t ");
        assertEquals(201, created.getStatusCode().value());
        assertNull(created.getBody().get("description"));

        String url = base() + "/classes/" + created.getBody().get("id");
        ResponseEntity<Map> kept = rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(
                Map.of("name", "Lop Mot", "description", "  Dong 1\n\tDong 2 "), bearerJson(token)), Map.class);
        assertEquals("Dong 1\n\tDong 2", kept.getBody().get("description"));
        ResponseEntity<Map> cleared = rest.exchange(url, HttpMethod.PUT, new HttpEntity<>(
                Map.of("name", "Lop Mot", "description", "   "), bearerJson(token)), Map.class);
        assertEquals(200, cleared.getStatusCode().value());
        assertNull(cleared.getBody().get("description"));
        assertNull(classRepository.findAll().get(0).getDescription());
    }

    @Test
    void studentCannotCreateClass_403_andNoClassCreated() {
        String studentToken = registerAndLogin("student1", Role.STUDENT);
        ResponseEntity<String> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", "Lop Cua Student"), bearerJson(studentToken)), String.class);
        assertEquals(403, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"errorCode\":\"FORBIDDEN\""), res.getBody());
        assertEquals(0, classRepository.count(), "Student tạo lớp thì không được lưu gì");
    }

    @Test
    void invalidNameReturns400FieldErrors() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        assertName400(teacherToken, "");          // rỗng
        assertName400(teacherToken, "ab");        // 2 ký tự
        assertName400(teacherToken, "   ");       // chỉ space
        assertName400(teacherToken, "x".repeat(151)); // 151 ký tự
        assertEquals(0, classRepository.count());
    }

    private void assertName400(String token, String name) {
        ResponseEntity<String> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", name), bearerJson(token)), String.class);
        assertEquals(400, res.getStatusCode().value(), "name=" + (name.length() > 20 ? name.length() + " chars" : name));
        assertTrue(res.getBody().contains("\"name\""), res.getBody());
    }

    @Test
    void descriptionTooLongReturns400() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        ResponseEntity<String> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", "Lop OK", "description", "d".repeat(5001)), bearerJson(teacherToken)),
                String.class);
        assertEquals(400, res.getStatusCode().value());
        assertTrue(res.getBody().contains("\"description\""), res.getBody());
    }

    @Test
    void createWithoutTokenReturns401() {
        ResponseEntity<String> res = rest.exchange(base() + "/classes", HttpMethod.POST,
                new HttpEntity<>(Map.of("name", "Lop Bat Ky"), bearerJson(null)), String.class);
        assertEquals(401, res.getStatusCode().value());
        assertTrue(res.getBody().contains("UNAUTHORIZED"), res.getBody());
    }

    @Test
    @SuppressWarnings("unchecked")
    void nameTrimmedBeforeSave() {
        String teacherToken = registerAndLogin("teacher1", Role.TEACHER);
        ResponseEntity<Map> res = createClass(teacherToken, "  Lop Co Space  ", null);
        assertEquals(201, res.getStatusCode().value());
        assertEquals("Lop Co Space", res.getBody().get("name"), "name phải được trim trước khi lưu");
        Clazz saved = classRepository.findAll().get(0);
        assertEquals("Lop Co Space", saved.getName());
    }
}
