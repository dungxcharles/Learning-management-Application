package com.learnclass.assignment;

import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.common.BusinessException;
import com.learnclass.storage.FileStorageException;
import com.learnclass.storage.FileValidator;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionAccessPolicyTest {
    private final ClassMemberRepository members = mock(ClassMemberRepository.class);
    private final SubmissionAccessPolicy policy = new SubmissionAccessPolicy(members, new FileValidator());
    private final Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
    private final SubmissionReceipt receipt = new SubmissionReceipt(deadline);

    private User user(Role role) {
        User user = new User("student_test", "hash", "Student Test", role);
        ReflectionTestUtils.setField(user, "id", 7L);
        return user;
    }

    private Assignment assignment(boolean published) {
        Assignment assignment = new Assignment(42L, "Homework", "Instructions", deadline, null, null, null);
        if (published) assignment.publish();
        return assignment;
    }

    @Test
    void onlyStudentMemberCanSubmitToPublishedAssignment() {
        MockMultipartFile pdf = new MockMultipartFile("file", "work.pdf", "application/pdf", new byte[]{1});
        when(members.existsByClassIdAndStudentId(42L, 7L)).thenReturn(true);
        assertDoesNotThrow(() -> policy.validate(assignment(true), user(Role.STUDENT), pdf, receipt));
        assertEquals(403, assertThrows(BusinessException.class, () -> policy.validate(assignment(true), user(Role.TEACHER), pdf, receipt)).status());
        assertEquals(404, assertThrows(BusinessException.class, () -> policy.validate(assignment(false), user(Role.STUDENT), pdf, receipt)).status());
        when(members.existsByClassIdAndStudentId(42L, 7L)).thenReturn(false);
        assertEquals(403, assertThrows(BusinessException.class, () -> policy.validate(assignment(true), user(Role.STUDENT), pdf, receipt)).status());
    }

    @Test
    void onlyNonemptyPdfAndDocxWithinLimitAreAccepted() {
        when(members.existsByClassIdAndStudentId(42L, 7L)).thenReturn(true);
        User student = user(Role.STUDENT);
        Assignment assignment = assignment(true);
        assertDoesNotThrow(() -> policy.validate(assignment, student, new MockMultipartFile("file", "work.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", new byte[]{1}), receipt));
        assertEquals(400, assertThrows(FileStorageException.class, () -> policy.validate(assignment, student, new MockMultipartFile("file", "work.txt", "text/plain", new byte[]{1}), receipt)).status());
        assertEquals(400, assertThrows(FileStorageException.class, () -> policy.validate(assignment, student, new MockMultipartFile("file", "work.pdf", "application/pdf", new byte[0]), receipt)).status());
        assertEquals(413, assertThrows(FileStorageException.class, () -> policy.validate(assignment, student, new MockMultipartFile("file", "work.pdf", "application/pdf", new byte[10 * 1024 * 1024 + 1]), receipt)).status());
    }
}
