package com.learnclass.classes.dto;

/**
 * CL-03 join request (docs/api.md POST /classes/join): { "joinCode": "..." }.
 * Mã được chuẩn hóa trim + UPPERCASE ở server (Student gõ "abc123" vẫn vào được).
 */
public record JoinClassRequest(String joinCode) {
}
