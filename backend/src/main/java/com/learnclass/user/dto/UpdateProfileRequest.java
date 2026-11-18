package com.learnclass.user.dto;

/**
 * AU-05 update profile request. CHỈ displayName được áp dụng (AC-AU-05, TC-AU-05-02):
 * nếu payload chứa username/role thì Jackson bỏ qua (unknown properties ignored),
 * 2 trường này KHÔNG bao giờ được cập nhật qua API này.
 */
public record UpdateProfileRequest(String displayName) {
}
