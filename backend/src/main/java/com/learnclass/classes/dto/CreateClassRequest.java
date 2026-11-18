package com.learnclass.classes.dto;

/**
 * CL-01 create class request (docs/api.md POST /classes):
 * { "name": "...", "description": "..." } — description tùy chọn.
 * teacherId KHÔNG nhận từ payload (lấy từ phiên, CL-01.02).
 */
public record CreateClassRequest(String name, String description) {
}
