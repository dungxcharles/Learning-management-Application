package com.learnclass.config;

import com.learnclass.user.Role;
import com.learnclass.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AUD-02: Verifies JwtService ephemeral key generation when JWT_SECRET is blank/unset,
 * rejection of legacy hardcoded secret tokens and cross-instance tokens, and >= 32-byte validation.
 */
class JwtServiceTest {

    private static final String LEGACY_HARDCODED_SECRET =
            "dev-only-change-me-0123456789abcdef0123456789abcdef";

    private User sampleUser() {
        return new User("alice", "$2a$10$dummyhashvalue123456789012345678901234567890123456", "Alice", Role.STUDENT);
    }

    @Test
    void blankSecret_generatesEphemeralKey_acceptsOwnToken_andRejectsLegacyOrOtherInstanceTokens() {
        JwtService serviceA = new JwtService("", 86_400_000L);
        JwtService serviceB = new JwtService("   ", 86_400_000L);
        User user = sampleUser();

        String ownToken = serviceA.issueToken(user);
        Claims claims = serviceA.parse(ownToken);
        assertEquals("alice", claims.getSubject());
        assertEquals("STUDENT", claims.get("role"));
        assertEquals(1, claims.get("tokenVersion", Integer.class));

        // Token signed with the removed legacy default secret must be rejected
        String legacyToken = Jwts.builder()
                .subject("alice")
                .claim("username", "alice")
                .claim("role", "TEACHER")
                .claim("tokenVersion", 1)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(Keys.hmacShaKeyFor(LEGACY_HARDCODED_SECRET.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        assertThrows(JwtException.class, () -> serviceA.parse(legacyToken));

        // Token signed by a separate random-key JwtService instance must be rejected
        String otherInstanceToken = serviceB.issueToken(user);
        assertThrows(JwtException.class, () -> serviceA.parse(otherInstanceToken));
    }

    @Test
    void shortConfiguredSecret_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class,
                () -> new JwtService("too-short-secret-under-32-bytes", 86_400_000L));
    }

    @Test
    void configuredSecret32BytesOrMore_verifiesAcrossInstances() {
        String configured = "configured-production-jwt-secret-key-32-bytes-minimum";
        JwtService issuer = new JwtService(configured, 86_400_000L);
        JwtService verifier = new JwtService(configured, 86_400_000L);

        String token = issuer.issueToken(sampleUser());
        Claims claims = verifier.parse(token);
        assertEquals("alice", claims.getSubject());
        assertEquals("STUDENT", claims.get("role"));
    }
}
