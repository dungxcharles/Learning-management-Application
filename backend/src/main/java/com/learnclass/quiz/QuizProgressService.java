package com.learnclass.quiz;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.common.BusinessException;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.common.CurrentUser;
import com.learnclass.progress.ProgressStatsCalculator;
import com.learnclass.progress.dto.ProgressStats;
import com.learnclass.quiz.dto.QuizProgressResponse;
import com.learnclass.quiz.dto.QuizResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuizProgressService {
    private final ClassRepository classes;
    private final QuizRepository quizzes;
    private final ClassMemberRepository members;
    private final UserRepository users;
    private final QuizAttemptRepository attempts;
    private final QuizResultService results;

    public QuizProgressService(ClassRepository classes, QuizRepository quizzes,
                               ClassMemberRepository members, UserRepository users,
                               QuizAttemptRepository attempts, QuizResultService results) {
        this.classes = classes;
        this.quizzes = quizzes;
        this.members = members;
        this.users = users;
        this.attempts = attempts;
        this.results = results;
    }

    /**
     * SUP-01: cố ý KHÔNG bọc `@Transactional`. Mỗi Student quá hạn có thể kích hoạt `tryAutoSubmitAttempt` (`REQUIRES_NEW`);
     * nếu bọc giao dịch bên ngoài, mỗi request giữ 2 connection và pool sẽ cạn khi cả lớp cùng hết giờ.
     */
    public QuizProgressResponse getProgress(Long classId, Long quizId) {
        return getProgressAt(classId, quizId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    QuizProgressResponse getProgressAt(Long classId, Long quizId, User user, Instant serverNow) {
        if (user == null) throw new BusinessException(401, "UNAUTHORIZED", "Vui lòng đăng nhập");
        var clazz = classes.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (user.getRole() != Role.TEACHER || !clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới được xem tiến độ");
        }
        // Scope the resource lookup to the already-authorized class, including for other owned classes.
        Quiz quiz = quizzes.findByIdAndClassId(quizId, classId)
                .filter(q -> q.getStatus() == QuizStatus.PUBLISHED)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz đã giao trong lớp"));
        List<ClassMember> eligible = members.findByClassIdOrderByJoinedAtAsc(classId).stream()
                .filter(m -> EligibilityPolicy.isEligible(m.getJoinedAt(), quiz.getDeadline()))
                .sorted(Comparator.comparing(ClassMember::getJoinedAt).thenComparing(ClassMember::getStudentId))
                .toList();
        Map<Long, User> byId = users.findAllById(eligible.stream().map(ClassMember::getStudentId).toList()).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, QuizAttempt> byStudent = attempts.findByQuizIdOrderByStartTimeDescIdDesc(quizId).stream()
                .collect(Collectors.toMap(QuizAttempt::getStudentId, a -> a));
        var rows = eligible.stream().filter(m -> byId.containsKey(m.getStudentId())).map(m -> {
            User student = byId.get(m.getStudentId());
            // Reuse QZ-07/QZ-10's locked auto-submit and QZ-01's state mapping.
            QuizAttempt latest = results.resolveLatestAttemptState(byStudent.get(student.getId()), serverNow);
            QuizResponse state = QuizResponse.forStudent(quiz, 0L, latest, serverNow);
            return new QuizProgressResponse.Student(student.getId(), student.getUsername(), student.getDisplayName(),
                    m.getJoinedAt(), state.studentStatus(), state.attemptId(), state.score(), state.effectiveEndTime(),
                    latest == null ? null : latest.getSubmitTime());
        }).toList();
        ProgressStats stats = ProgressStatsCalculator.forQuiz(rows);
        return new QuizProgressResponse(new QuizProgressResponse.Item(quiz.getId(), classId, quiz.getTitle(),
                "quiz", quiz.getDeadline()), serverNow, stats, rows);
    }
}
