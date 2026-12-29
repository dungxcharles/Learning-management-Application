package com.learnclass.assignment;

import com.learnclass.notification.NotificationProducer;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Instant;

@Service
class SubmissionGradingService {
    private final SubmissionGradeCoordinator coordinator;
    private final SubmissionRepository submissions;
    private final NotificationProducer notificationProducer;

    SubmissionGradingService(SubmissionGradeCoordinator coordinator,
                             SubmissionRepository submissions,
                             NotificationProducer notificationProducer) {
        this.coordinator = coordinator;
        this.submissions = submissions;
        this.notificationProducer = notificationProducer;
    }

    GradeResponse grade(Long id, User teacher, GradeRequest request) {
        SubmissionGradePolicy.validateRequest(request);
        return coordinator.withCurrentSubmission(id, teacher, request.fileVersion(), (submission, assignment) -> {
            BigDecimal oldScore = submission.getScore();
            BigDecimal newScore = request.score();
            boolean scoreChanged = oldScore == null || oldScore.compareTo(newScore) != 0;
            submission.grade(newScore, SubmissionGradePolicy.normalizeFeedback(request.feedback()), Instant.now());
            if (scoreChanged) {
                submission.incrementGradeRevision();
            }
            Submission saved = submissions.saveAndFlush(submission);
            if (scoreChanged) {
                notificationProducer.onSubmissionGraded(saved, assignment, teacher.getId(), oldScore, newScore);
            }
            return new GradeResponse(saved.getId(), saved.getScore(), saved.getFeedback(), saved.getGradedAt());
        });
    }
}
