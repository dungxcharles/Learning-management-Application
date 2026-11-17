package com.learnclass.user.dto;

/**
 * AU-02 login request body: { "username": "...", "password": "..." } (docs/api.md).
 */
public record LoginRequest(String username, String password) {
}
