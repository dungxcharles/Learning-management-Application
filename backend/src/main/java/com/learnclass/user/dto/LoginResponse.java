package com.learnclass.user.dto;

/**
 * AU-02 login response (200): { "accessToken": "<jwt>", "user": {...} }.
 * The user object reuses UserResponse — never contains password/hash (NFR-01).
 */
public record LoginResponse(String accessToken, UserResponse user) {
}
