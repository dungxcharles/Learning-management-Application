package com.learnclass.assignment;

import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentPublishValidationTest {
    private final Instant now = Instant.parse("2026-11-30T12:00:00Z");
    private final Clazz clazz = new Clazz("Class A", null, "ABC123", 10L);

    private User user(long id, Role role) {
        User user = new User("testuser", "hash", "Test User", role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    @Test
    void missingFieldsAndBoundaryDeadlineFailWithoutChangingDraft() {
        Assignment draft = new Assignment(1L, " x ", "  ", now, null, null, null);
        BusinessException error = assertThrows(BusinessException.class,
                () -> AssignmentService.validateForPublish(draft, clazz, user(10, Role.TEACHER), now));
        assertEquals(400, error.status());
        assertEquals("VALIDATION_ERROR", error.errorCode());
        assertEquals(3, error.fieldErrors().size());
        assertTrue(error.fieldErrors().keySet().containsAll(java.util.Set.of("title", "instructions", "deadline")));
        assertEquals(AssignmentStatus.DRAFT, draft.getStatus());
    }

    @Test
    void onlyOwnerCanPublishAndAlreadyPublishedIsRejected() {
        Assignment draft = new Assignment(1L, "Ready", "Do work", now.plusSeconds(1), null, null, null);
        assertEquals(403, assertThrows(BusinessException.class,
                () -> AssignmentService.validateForPublish(draft, clazz, user(11, Role.TEACHER), now)).status());
        assertEquals(403, assertThrows(BusinessException.class,
                () -> AssignmentService.validateForPublish(draft, clazz, user(10, Role.STUDENT), now)).status());
        ReflectionTestUtils.setField(draft, "status", AssignmentStatus.PUBLISHED);
        assertEquals(409, assertThrows(BusinessException.class,
                () -> AssignmentService.validateForPublish(draft, clazz, user(10, Role.TEACHER), now)).status());
    }

    @Test
    void readyDraftNeedsNoAttachment() {
        Assignment draft = new Assignment(1L, "Ready", "Do work", now.plusSeconds(1), null, null, null);
        assertDoesNotThrow(() -> AssignmentService.validateForPublish(draft, clazz, user(10, Role.TEACHER), now));
        assertEquals(AssignmentStatus.DRAFT, draft.getStatus());
    }
}
