package com.learnclass.notification;

import com.learnclass.common.BusinessException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Opaque keyset pagination cursor for {@code GET /api/v1/notifications},
 * ordered by {@code occurred_at DESC, notification.id DESC}.
 *
 * <p>The cursor never encodes recipient identity; the server always scopes
 * queries to the authenticated session user.</p>
 */
public record NotificationCursor(Instant occurredAt, Long id) {

    private static final String VERSION = "v1";
    private static final int MAX_RAW_LENGTH = 256;
    private static final Pattern BASE64URL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");
    private static final long MIN_EPOCH_SECOND = 0L; // 1970-01-01T00:00:00Z
    private static final long MAX_EPOCH_SECOND = 253402300799L; // 9999-12-31T23:59:59Z

    public static String encode(Instant occurredAt, Long id) {
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Notification id must be positive");
        }
        String payload = VERSION + ":" + occurredAt.getEpochSecond() + ":" + occurredAt.getNano() + ":" + id;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    public static NotificationCursor decode(String rawCursor) {
        if (rawCursor == null || rawCursor.isEmpty() || rawCursor.length() > MAX_RAW_LENGTH
                || !BASE64URL_PATTERN.matcher(rawCursor).matches()) {
            throw invalidCursor();
        }
        final byte[] decodedBytes;
        try {
            decodedBytes = Base64.getUrlDecoder().decode(rawCursor);
        } catch (IllegalArgumentException ex) {
            throw invalidCursor();
        }
        // Reject non-canonical trailing bits
        if (!Base64.getUrlEncoder().withoutPadding().encodeToString(decodedBytes).equals(rawCursor)) {
            throw invalidCursor();
        }
        String payload = new String(decodedBytes, StandardCharsets.UTF_8);
        String[] parts = payload.split(":", -1);
        if (parts.length != 4 || !VERSION.equals(parts[0])) {
            throw invalidCursor();
        }
        try {
            long epochSecond = Long.parseLong(parts[1]);
            int nano = Integer.parseInt(parts[2]);
            long id = Long.parseLong(parts[3]);
            if (!Long.toString(epochSecond).equals(parts[1])
                    || !Integer.toString(nano).equals(parts[2])
                    || !Long.toString(id).equals(parts[3])) {
                throw invalidCursor();
            }
            if (epochSecond < MIN_EPOCH_SECOND || epochSecond > MAX_EPOCH_SECOND
                    || nano < 0 || nano > 999_999_999 || id <= 0) {
                throw invalidCursor();
            }
            return new NotificationCursor(Instant.ofEpochSecond(epochSecond, nano), id);
        } catch (NumberFormatException ex) {
            throw invalidCursor();
        }
    }

    private static BusinessException invalidCursor() {
        return new BusinessException(
                400,
                "VALIDATION_ERROR",
                "Dữ liệu đầu vào không hợp lệ",
                Map.of("cursor", "Cursor phân trang không hợp lệ")
        );
    }
}
