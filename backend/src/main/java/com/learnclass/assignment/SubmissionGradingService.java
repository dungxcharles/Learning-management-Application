package com.learnclass.assignment;

import com.learnclass.common.BusinessException;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
class SubmissionGradingService {
    private final SubmissionGradeCoordinator coordinator;
    private final SubmissionRepository submissions;

    SubmissionGradingService(SubmissionGradeCoordinator coordinator, SubmissionRepository submissions) {
        this.coordinator = coordinator;
        this.submissions = submissions;
    }

    GradeResponse grade(Long id, User teacher, GradeRequest request) {
        SubmissionGradePolicy.validateRequest(request);
        return coordinator.withCurrentSubmission(id, teacher, request.fileVersion(), submission -> {
            if (submission.getScore() != null) {
                throw new BusinessException(409, "ALREADY_GRADED", "Bài nộp đã được chấm");
            }
            submission.grade(request.score(), request.feedback(), Instant.now());
            Submission saved = submissions.saveAndFlush(submission);
            return new GradeResponse(saved.getId(), saved.getScore(), saved.getFeedback(), saved.getGradedAt());
        });
    }
}
