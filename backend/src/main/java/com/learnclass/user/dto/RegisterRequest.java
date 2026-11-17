package com.learnclass.user.dto;

/**
 * POST /api/v1/auth/register request body — Spec AU-01, §5.1.
 */
public record RegisterRequest(
        String username,
        String password,
        String confirmPassword,
        String displayName,
        String role
) {}
