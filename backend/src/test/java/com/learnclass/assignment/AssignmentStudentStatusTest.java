package com.learnclass.assignment;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentStudentStatusTest {
    @Test void missingRequiresEligibilityDeadlineAndNoOnTimeProcessing() {
        Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
        Instant joined = deadline.minusSeconds(60);
        assertEquals("NOT_SUBMITTED", AssignmentStudentStatus.resolve(joined, deadline, deadline, null, false));
        assertEquals("MISSING", AssignmentStudentStatus.resolve(joined, deadline, deadline.plusNanos(1), null, false));
        assertEquals("PROCESSING", AssignmentStudentStatus.resolve(joined, deadline, deadline.plusSeconds(1), null, true));
        assertNull(AssignmentStudentStatus.resolve(deadline.plusNanos(1), deadline, deadline.plusSeconds(1), null, false));
        assertEquals("MISSING", AssignmentStudentStatus.resolve(deadline, deadline, deadline.plusSeconds(1), null, false));
    }

    @Test void savedSubmissionTakesPrecedenceOverPendingAndDeadline() {
        Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
        Submission submission = new Submission();
        assertEquals("SUBMITTED", AssignmentStudentStatus.resolve(deadline, deadline, deadline.plusSeconds(1), submission, true));
        ReflectionTestUtils.setField(submission, "score", BigDecimal.ZERO);
        assertEquals("GRADED", AssignmentStudentStatus.resolve(deadline, deadline, deadline.plusSeconds(1), submission, false));
    }
}
