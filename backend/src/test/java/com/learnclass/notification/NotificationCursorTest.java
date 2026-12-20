package com.learnclass.notification;

import com.learnclass.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class NotificationCursorTest {

    @Test
    void encodeDecodeRoundTripPreservesMicrosecondInstantAndId() {
        Instant occurredAt = Instant.parse("2026-12-19T08:20:00.222222Z");
        String token = NotificationCursor.encode(occurredAt, 42L);

        assertFalse(token.contains("="));
        assertFalse(token.contains("+"));
        assertFalse(token.contains("/"));

        NotificationCursor decoded = NotificationCursor.decode(token);
        assertEquals(occurredAt, decoded.occurredAt());
        assertEquals(42L, decoded.id());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            " ",
            "not-valid-base64!!!",
            "====",
            "e30", // "{}"
            "djE6MTAwOjA6MA", // id=0
            "djE6MTAwOjA6LTE", // id=-1
            "djE6LTE6MDox", // negative epoch
            "djE6MTAwOjEwMDAwMDAwMDA6MQ", // nano out of range
            "djI6MTAwOjA6MQ", // wrong version v2
            "djE6MDAxMDA6MDox", // non-canonical leading zeros
            "djE6MTAwOjA6MTpleHRyYQ" // extra field
    })
    void decodeRejectsMalformedOrInvalidCursorsWith400ValidationError(String badCursor) {
        BusinessException ex = assertThrows(BusinessException.class, () -> NotificationCursor.decode(badCursor));
        assertEquals(400, ex.status());
        assertEquals("VALIDATION_ERROR", ex.errorCode());
        assertNotNull(ex.fieldErrors());
        assertTrue(ex.fieldErrors().containsKey("cursor"));
    }

    @Test
    void decodeRejectsOverlongCursor() {
        String huge = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("v1:1700000000:0:1".repeat(30).getBytes(StandardCharsets.UTF_8));
        BusinessException ex = assertThrows(BusinessException.class, () -> NotificationCursor.decode(huge));
        assertEquals(400, ex.status());
        assertEquals("VALIDATION_ERROR", ex.errorCode());
    }
}
