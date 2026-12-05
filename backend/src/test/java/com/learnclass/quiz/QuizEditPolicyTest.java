package com.learnclass.quiz;

import com.learnclass.common.BusinessException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class QuizEditPolicyTest {
    @Test void extensionUsesInclusiveOldDeadlineAndRejectsShorteningOrReopening() {
        Instant old = Instant.parse("2026-12-05T13:30:00Z");
        Instant extended = old.plusSeconds(60);
        assertDoesNotThrow(() -> QuizEditPolicy.requireAllowedExtension(old, extended, old));
        assertDoesNotThrow(() -> QuizEditPolicy.requireAllowedExtension(old, old, old.plusSeconds(60)));
        BusinessException closed = assertThrows(BusinessException.class,
                () -> QuizEditPolicy.requireAllowedExtension(old, extended, old.plusNanos(1)));
        assertEquals(409, closed.status());
        assertEquals("QUIZ_DEADLINE_CLOSED", closed.errorCode());
        for (Instant invalid : new Instant[]{old.minusSeconds(1), null}) {
            BusinessException shortened = assertThrows(BusinessException.class,
                    () -> QuizEditPolicy.requireAllowedExtension(old, invalid, old.minusSeconds(1)));
            assertEquals(409, shortened.status());
            assertEquals("QUIZ_DEADLINE_NOT_EXTENDED", shortened.errorCode());
        }
    }
}
