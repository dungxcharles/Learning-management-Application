package com.learnclass.assignment;

import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.storage.StoredFile;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Instant;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class SubmissionGradePolicyTest {
    private final Instant deadline = Instant.parse("2026-12-01T10:00:00Z");
    private final Assignment assignment = new Assignment(1L, "Test", "Instructions", deadline, null, null, null);
    private final Clazz clazz = new Clazz("Class A", null, "ABC123", 10L);
    private final Submission submission = new Submission(1L, 20L,
            new StoredFile("file-a", "answer.pdf", 1, "application/pdf"), deadline.minusSeconds(1));

    private User user(long id, Role role) {
        User user = new User("testuser", "hash", "Test User", role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    @Test void onlyOwnerCanGradeAnExistingSubmissionAfterDeadline() {
        assertEquals(404, assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.requireEligible(null, assignment, clazz, user(10, Role.TEACHER), deadline.plusNanos(1))).status());
        assertEquals(403, assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.requireEligible(submission, assignment, clazz, user(11, Role.TEACHER), deadline.plusNanos(1))).status());
        assertEquals(403, assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.requireEligible(submission, assignment, clazz, user(10, Role.STUDENT), deadline.plusNanos(1))).status());
        assertEquals(400, assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.requireEligible(submission, assignment, clazz, user(10, Role.TEACHER), deadline.minusNanos(1))).status());
        assertEquals(400, assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.requireEligible(submission, assignment, clazz, user(10, Role.TEACHER), deadline)).status());
        assertDoesNotThrow(() -> SubmissionGradePolicy.requireEligible(submission, assignment, clazz, user(10, Role.TEACHER), deadline.plusNanos(1)));
        assertNull(submission.getScore());
        assertNull(submission.getFeedback());
    }

    @Test void validatesDecimalRangeScaleAndOptionalFeedbackWithoutRounding() {
        String version = "a".repeat(64);
        for (String value : new String[]{"0", "10", "7.12"}) {
            assertDoesNotThrow(() -> SubmissionGradePolicy.validateRequest(new GradeRequest(version, new BigDecimal(value), null)));
        }
        assertDoesNotThrow(() -> SubmissionGradePolicy.validateRequest(new GradeRequest(version, BigDecimal.ZERO, "x".repeat(5000))));
        for (String value : new String[]{"7.125", "-0.01", "10.01"}) {
            BusinessException error = assertThrows(BusinessException.class, () ->
                    SubmissionGradePolicy.validateRequest(new GradeRequest(version, new BigDecimal(value), null)));
            assertEquals(400, error.status());
            assertEquals("VALIDATION_ERROR", error.errorCode());
            assertTrue(error.fieldErrors().containsKey("score"));
        }
        BusinessException error = assertThrows(BusinessException.class, () ->
                SubmissionGradePolicy.validateRequest(new GradeRequest("bad", null, "x".repeat(5001))));
        assertTrue(error.fieldErrors().keySet().containsAll(java.util.Set.of("fileVersion", "score", "feedback")));
    }
}
