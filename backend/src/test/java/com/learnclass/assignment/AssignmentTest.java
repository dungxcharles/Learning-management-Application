package com.learnclass.assignment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest {
    @Test
    void newAssignmentBelongsToClassAndStartsAsDraft() {
        Assignment assignment = new Assignment(42L, "Draft title", null, null, null, null, null);
        assertEquals(42L, assignment.getClassId());
        assertEquals(AssignmentStatus.DRAFT, assignment.getStatus());
        assertNull(assignment.getDeadline());
        assertNull(assignment.getAttachmentStoredPath());
        assertNotNull(assignment.getCreatedAt());
    }
}
