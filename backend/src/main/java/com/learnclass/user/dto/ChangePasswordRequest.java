package com.learnclass.user.dto;

/**
 * AU-06 change password request (Spec AU-06, docs/api.md PUT /users/me/password):
 * { currentPassword, newPassword, confirmPassword }.
 */
public record ChangePasswordRequest(String currentPassword, String newPassword, String confirmPassword) {
}
