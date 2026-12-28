package com.learnclass.quiz;

import com.learnclass.TestDbCleaner;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.quiz.QuizAutoSubmitService.EligibilityStatus;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-07.03: Kiểm tra logic điều kiện tự thu dùng chung cho job và API đọc (TC-QZ-07-02):
 *  - Không tự thu khi đã SUBMITTED.
 *  - Không tự thu trong cửa sổ ân hạn (kể cả đúng mốc Effective End Time + 5s).
 *  - Không tự thu khi vẫn còn request lưu/nộp đến đúng hạn đang xử lý dù đồng hồ đã qua +5s.
 *  - Request đến trễ sau +5s không chặn tự thu.
 */
@SpringBootTest
class QuizAutoSubmitEligibilityTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private ClassMemberRepository classMemberRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizAttemptInFlightTracker inFlightTracker;

    @Autowired
    private QuizAutoSubmitService quizAutoSubmitService;

    private Quiz quiz;
    private User student1;
    private User student2;
    private User student3;

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);

        authService.register(new RegisterRequest("qz0703_teacher", "Pass123!", "Pass123!", "Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz0703_s1", "Pass123!", "Pass123!", "Student 1", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz0703_s2", "Pass123!", "Pass123!", "Student 2", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz0703_s3", "Pass123!", "Pass123!", "Student 3", Role.STUDENT.name()));

        User teacher = userRepository.findByUsername("qz0703_teacher").orElseThrow();
        student1 = userRepository.findByUsername("qz0703_s1").orElseThrow();
        student2 = userRepository.findByUsername("qz0703_s2").orElseThrow();
        student3 = userRepository.findByUsername("qz0703_s3").orElseThrow();

        Clazz cls = classRepository.save(new Clazz("AutoSubmit Class", "Desc", "QZ0703", teacher.getId()));
        Instant joinedAt = Instant.now().minusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        classMemberRepository.save(new ClassMember(cls.getId(), student1.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(cls.getId(), student2.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(cls.getId(), student3.getId(), joinedAt));

        quiz = new Quiz(cls.getId(), "AutoSubmit Quiz", "Desc",
                Instant.now().plusSeconds(1800).truncatedTo(ChronoUnit.MICROS), 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);
    }

    @Test
    void evaluateEligibility_enforcesStatusGraceWindowAndTimelyInFlightRules_QZ0703() {
        Instant now = Instant.parse("2026-11-26T10:00:00Z");
        Instant end = now;

        QuizAttempt attempt = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), student1.getId(), end.minusSeconds(600), end, "[]"));

        // 1. Before Effective End Time -> STILL_WITHIN_GRACE_WINDOW
        assertEquals(EligibilityStatus.STILL_WITHIN_GRACE_WINDOW,
                quizAutoSubmitService.evaluateEligibility(attempt, end.minusSeconds(1)));
        // 2. Exact Effective End Time + 5s -> STILL_WITHIN_GRACE_WINDOW (boundary inclusive)
        assertEquals(EligibilityStatus.STILL_WITHIN_GRACE_WINDOW,
                quizAutoSubmitService.evaluateEligibility(attempt, end.plusSeconds(5)));

        Instant afterGrace = end.plusSeconds(5).plus(1, ChronoUnit.MICROS);

        // 3. Past grace window with timely in-flight request (receivedAt = end + 5s) -> TIMELY_REQUEST_IN_FLIGHT
        try (QuizAttemptInFlightTracker.Handle timely = inFlightTracker.track(attempt.getId(), end.plusSeconds(5))) {
            assertEquals(EligibilityStatus.TIMELY_REQUEST_IN_FLIGHT,
                    quizAutoSubmitService.evaluateEligibility(attempt, afterGrace));
            assertFalse(quizAutoSubmitService.isEligibleForAutoSubmit(attempt, afterGrace));
        }

        // 4. After timely request finishes -> ELIGIBLE
        assertEquals(EligibilityStatus.ELIGIBLE,
                quizAutoSubmitService.evaluateEligibility(attempt, afterGrace));
        assertTrue(quizAutoSubmitService.isEligibleForAutoSubmit(attempt, afterGrace));

        // 5. Late in-flight request (receivedAt = end + 6s) must NOT block eligibility
        try (QuizAttemptInFlightTracker.Handle late = inFlightTracker.track(attempt.getId(), end.plusSeconds(6))) {
            assertEquals(EligibilityStatus.ELIGIBLE,
                    quizAutoSubmitService.evaluateEligibility(attempt, end.plusSeconds(6)));
        }

        // 6. Already SUBMITTED -> ALREADY_SUBMITTED
        attempt.setStatus(QuizAttemptStatus.SUBMITTED);
        attempt.setSubmitTime(end);
        attempt.setScore(new BigDecimal("10.00"));
        assertEquals(EligibilityStatus.ALREADY_SUBMITTED,
                quizAutoSubmitService.evaluateEligibility(attempt, afterGrace));
    }

    @Test
    void jobAndReadPath_shareEligibilityAndDeferUntilTimelyRequestFinishes_TC_QZ_07_02() {
        Instant serverNow = Instant.now().truncatedTo(ChronoUnit.MICROS);

        // Attempt 1: expired past grace (effectiveEnd = now - 10s), IN_PROGRESS
        QuizAttempt expiredOpen = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), student1.getId(), serverNow.minusSeconds(610), serverNow.minusSeconds(10), "[]"));

        // Attempt 2: expired ONLY 5s ago (exact grace boundary: effectiveEnd + 5s == serverNow), IN_PROGRESS -> must NOT be picked up
        QuizAttempt atExactGraceBoundary = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), student2.getId(), serverNow.minusSeconds(605), serverNow.minusSeconds(5), "[]"));

        // Attempt 3: expired past grace, but already SUBMITTED -> must NOT be picked up
        QuizAttempt alreadySubmitted = new QuizAttempt(quiz.getId(), student3.getId(),
                serverNow.minusSeconds(620), serverNow.minusSeconds(20), "[]");
        alreadySubmitted.setStatus(QuizAttemptStatus.SUBMITTED);
        alreadySubmitted.setSubmitTime(serverNow.minusSeconds(20));
        alreadySubmitted.setScore(new BigDecimal("5.00"));
        alreadySubmitted = quizAttemptRepository.saveAndFlush(alreadySubmitted);

        // Simulate timely autosave still in flight past grace for Attempt 1 (receivedAt = effectiveEnd + 4s)
        try (QuizAttemptInFlightTracker.Handle timelyAutosave =
                     inFlightTracker.track(expiredOpen.getId(), expiredOpen.getEffectiveEndTime().plusSeconds(4))) {

            // Neither job nor read API may auto-submit while timely request is in flight
            assertTrue(quizAutoSubmitService.findEligibleAttemptsForJob(serverNow).isEmpty(),
                    "Job must not select attempt with in-flight timely request or within grace");
            assertFalse(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(expiredOpen, serverNow),
                    "Read API must not auto-submit while timely request is in flight");
            assertFalse(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(atExactGraceBoundary, serverNow),
                    "Read API must not auto-submit at exact +5s grace boundary");
            assertFalse(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(alreadySubmitted, serverNow));
        }

        // Once timely autosave completes, BOTH job and read API agree that ONLY expiredOpen is eligible
        List<QuizAttempt> jobCandidates = quizAutoSubmitService.findEligibleAttemptsForJob(serverNow);
        assertEquals(1, jobCandidates.size());
        assertEquals(expiredOpen.getId(), jobCandidates.get(0).getId());
        assertTrue(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(expiredOpen, serverNow));
        assertFalse(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(atExactGraceBoundary, serverNow));
        assertFalse(quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(alreadySubmitted, serverNow));
    }
}
