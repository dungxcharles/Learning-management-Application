package com.learnclass.common;

import java.time.Instant;
import java.util.Map;

/**
 * Unified error body — Spec §10.2.
 *
 * {
 *   "timestamp": "2026-11-09T11:45:00Z",
 *   "status": 400,
 *   "errorCode": "VALIDATION_ERROR",
 *   "message": "Dữ liệu đầu vào không hợp lệ",
 *   "fieldErrors": { "title": "..." }
 * }
 */
public record ApiError(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        Map<String, String> fieldErrors
) {
    public static ApiError of(int status, String errorCode, String message) {
        return new ApiError(Instant.now(), status, errorCode, message, null);
    }

    public static ApiError of(int status, String errorCode, String message, Map<String, String> fieldErrors) {
        return new ApiError(Instant.now(), status, errorCode, message, fieldErrors);
    }
}
