package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.common.BusinessException;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import com.learnclass.user.dto.UserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AU-01 register — AC-AU-01, Spec §5.1, NFR-01.
 *
 * Requires DB (uses @SpringBootTest with real datasource from application.yml).
 */
@SpringBootTest
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanUp() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    private RegisterRequest validReq() {
        return new RegisterRequest("testuser", "secret123", "secret123", "Test User", "STUDENT");
    }

    @Test
    void registerValidReturns201Data_noPasswordHash() {
        UserResponse res = authService.register(validReq());
        assertNotNull(res.id());
        assertEquals("testuser", res.username()); // lowercased
        assertEquals("Test User", res.displayName());
        assertEquals(Role.STUDENT, res.role());
        assertEquals(1, res.tokenVersion());
        // Response must NOT contain password/hash — record has no such field, verified by type
    }

    @Test
    void registerStoresLowercaseUsernameAndBCryptHash() {
        authService.register(new RegisterRequest("MixedCase", "secret123", "secret123", "Test", "TEACHER"));
        User u = userRepository.findByUsername("mixedcase").orElseThrow();
        assertEquals("mixedcase", u.getUsername());
        assertTrue(u.getPasswordHash().startsWith("$2"), "BCrypt hash expected, got: " + u.getPasswordHash());
        assertNotEquals("secret123", u.getPasswordHash());
        assertEquals(Role.TEACHER, u.getRole());
    }

    /** SUP-21: BCrypt chỉ dùng 72 byte đầu; phần dư bị bỏ âm thầm nên phải chặn theo byte UTF-8. */
    @Test
    void passwordOver72Utf8Bytes_rejected_exactly72BytesAccepted() {
        String bytes72 = "ậ".repeat(24);
        String bytes75 = "ậ".repeat(25);
        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(
                new RegisterRequest("unicodepw", bytes75, bytes75, "Unicode", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("password"));

        authService.register(new RegisterRequest("unicodepw", bytes72, bytes72, "Unicode", "STUDENT"));
        assertNotNull(authService.login(new LoginRequest("unicodepw", bytes72)).accessToken());
    }

    @Test
    void duplicateUsernameRejected400() {
        authService.register(validReq());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(validReq()));
        assertEquals(400, ex.status());
        assertNotNull(ex.fieldErrors().get("username"));
    }

    @Test
    void duplicateUsernameDifferentCaseRejected() {
        authService.register(validReq()); // testuser
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("TESTUSER", "secret123", "secret123", "Other", "STUDENT")));
        assertEquals(400, ex.status());
    }

    @Test
    void invalidRoleRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("validuser", "secret123", "secret123", "Test", "ADMIN")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("role"));
    }

    @Test
    void confirmPasswordMismatchRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("validuser", "secret123", "different", "Test", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("confirmPassword"));
    }

    @Test
    void missingFieldsRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("", "", "", "", "")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("username"));
        assertTrue(ex.fieldErrors().containsKey("password"));
        assertTrue(ex.fieldErrors().containsKey("displayName"));
        assertTrue(ex.fieldErrors().containsKey("role"));
    }

    @Test
    void usernameTooShortRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("ab", "secret123", "secret123", "Test", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("username"));
    }

    @Test
    void usernameInvalidCharsRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("user@name", "secret123", "secret123", "Test", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("username"));
    }

    @Test
    void passwordTooShortRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("validuser", "12345", "12345", "Test", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("password"));
    }

    @Test
    void passwordWithLeadingSpaceRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(new RegisterRequest("validuser", " secret123", " secret123", "Test", "STUDENT")));
        assertEquals(400, ex.status());
        assertTrue(ex.fieldErrors().containsKey("password"));
    }

    @Test
    void usernameWithSpacesTrimmedBeforeSave() {
        UserResponse res = authService.register(
                new RegisterRequest("  spaceduser  ", "secret123", "secret123", "Space User", "STUDENT"));
        assertEquals("spaceduser", res.username());
        assertTrue(userRepository.findByUsername("spaceduser").isPresent(),
                "Username phải được trim trước khi lưu");
    }
}
