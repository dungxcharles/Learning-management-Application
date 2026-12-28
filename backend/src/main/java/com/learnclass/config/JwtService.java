package com.learnclass.config;

import com.learnclass.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;

/**
 * JWT signing/parsing — AU-02.03 (Spec AU-02, docs/api.md).
 *
 * HS256 with secret from app.jwt.secret (>= 256 bits / 32 UTF-8 bytes, NFR-01); expiration from
 * app.jwt.expiration-ms (default 24h). When app.jwt.secret is blank/unset, generates a 256-bit
 * ephemeral key via SecureRandom for the current JVM run without logging the key value.
 * Claims: userId, username, role, tokenVersion taken from the CURRENT DB row, so tokenVersion
 * bumps (AU-03/AU-06) invalidate old tokens.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${app.jwt.secret:}") String secret,
                      @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        byte[] keyBytes;
        if (secret == null || secret.isBlank()) {
            keyBytes = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(keyBytes);
            log.warn("JWT_SECRET is not set; generated an ephemeral 256-bit in-memory signing key for this JVM session. "
                    + "Set environment variable JWT_SECRET (>= 32 bytes) to preserve sessions across restarts.");
        } else {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < MIN_SECRET_BYTES) {
                throw new IllegalStateException(
                        "app.jwt.secret must be at least " + MIN_SECRET_BYTES + " bytes (256 bits) for HS256");
            }
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    /** Issue a signed JWT for the given user (claims reflect current DB state). */
    public String issueToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("username", user.getUsername())
                .claim("role", user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** Parse and verify a token; throws on invalid/expired signature. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
