package com.learnclass.assignment;

import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.common.BusinessException;
import com.learnclass.storage.AllowedType;
import com.learnclass.storage.FileValidator;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@Component
class SubmissionAccessPolicy {
    private final ClassMemberRepository members;
    private final FileValidator fileValidator;

    SubmissionAccessPolicy(ClassMemberRepository members, FileValidator fileValidator) {
        this.members = members;
        this.fileValidator = fileValidator;
    }

    void validate(Assignment assignment, User user, MultipartFile file, SubmissionReceipt receipt) {
        if (user.getRole() != Role.STUDENT || !members.existsByClassIdAndStudentId(assignment.getClassId(), user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student thuộc lớp mới được nộp bài");
        }
        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập đã giao");
        }
        // CL-06.04: không cần cổng joined_at riêng — joined_at > deadline kéo theo deadline < now,
        // nên requireOnTime (deadline null hoặc đã qua) đã từ chối bằng 400 DEADLINE_EXCEEDED.
        receipt.requireOnTime(assignment.getDeadline());
        if (file != null && file.getOriginalFilename() != null && file.getOriginalFilename().length() > 255) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", Map.of("file", "Tên file tối đa 255 ký tự"));
        }
        fileValidator.validate(file, AllowedType.AS);
    }
}
