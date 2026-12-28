package com.learnclass.user;

import com.learnclass.TestDbCleaner;
import com.learnclass.common.BusinessException;
import com.learnclass.config.JwtService;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.LoginResponse;
import com.learnclass.user.dto.RegisterRequest;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AU-02 login — AC-AU-02, Spec AU-02, §5.1, §10.2.
 *
 * Requires DB (@SpringBootTest with real datasource from application.yml).
 */
@SpringBootTest
class AuthServiceLoginTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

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

    private void seedUser() {
        authService.register(new RegisterRequest("testuser", "secret123", "secret123", "Test User", "STUDENT"));
    }

    @Test
    void loginSuccessReturnsTokenWithClaimsMatchingDb() {
        seedUser();
        LoginResponse res = authService.login(new LoginRequest("testuser", "secret123"));

        assertNotNull(res.accessToken());
        assertEquals("testuser", res.user().username());
        // Response must not expose hash — UserResponse record has no such field.

        Claims claims = jwtService.parse(res.accessToken());
        User u = userRepository.findByUsername("testuser").orElseThrow();
        assertEquals(u.getId(), ((Number) claims.get("userId")).longValue());
        assertEquals("testuser", claims.get("username", String.class));
        assertEquals("STUDENT", claims.get("role", String.class));
        assertEquals(u.getTokenVersion(), ((Number) claims.get("tokenVersion")).intValue());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(new Date()), "token must not be expired");
    }

    @Test
    void loginWithUppercaseAndPaddedUsernameStillWorks() {
        seedUser(); // stores "testuser"
        LoginResponse res = authService.login(new LoginRequest("  TESTUSER ", "secret123"));
        assertNotNull(res.accessToken());
        assertEquals("testuser", res.user().username());
    }

    @Test
    void wrongPasswordRejected401() {
        seedUser();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("testuser", "wrongpass")));
        assertEquals(401, ex.status());
        assertEquals("AUTH_INVALID", ex.errorCode());
    }

    @Test
    void unknownUserRejected401_sameMessageAsWrongPassword() {
        seedUser();
        BusinessException unknown = assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("nouser", "secret123")));
        BusinessException wrongPw = assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("testuser", "wrongpass")));

        assertEquals(401, unknown.status());
        assertEquals("AUTH_INVALID", unknown.errorCode());
        // Must NOT reveal whether the account exists — identical message both cases
        assertEquals(wrongPw.getMessage(), unknown.getMessage());
    }

    @Test
    void missingFieldsRejected400WithFieldErrors() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("", "")));
        assertEquals(400, ex.status());
        assertEquals("VALIDATION_ERROR", ex.errorCode());
        assertTrue(ex.fieldErrors().containsKey("username"));
        assertTrue(ex.fieldErrors().containsKey("password"));
    }

    @Test
    void tokenVersionClaimReflectsCurrentDbValue() {
        seedUser();
        User u = userRepository.findByUsername("testuser").orElseThrow();
        u.bumpTokenVersion(); // simulate AU-03/AU-06 logout/password change
        userRepository.save(u);

        LoginResponse res = authService.login(new LoginRequest("testuser", "secret123"));
        Claims claims = jwtService.parse(res.accessToken());
        assertEquals(2, ((Number) claims.get("tokenVersion")).intValue());
    }
}
