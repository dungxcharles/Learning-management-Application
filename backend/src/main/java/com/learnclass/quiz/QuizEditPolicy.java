package com.learnclass.quiz;

import com.learnclass.common.BusinessException;
import com.learnclass.quiz.dto.CreateQuizRequest;
import java.time.Instant;
import java.util.Objects;

final class QuizEditPolicy {
    private QuizEditPolicy() {}

    static void requireUnchangedStructure(Quiz quiz, CreateQuizRequest body) {
        if ((body.timeLimit() != null && !Objects.equals(body.timeLimit(), quiz.getTimeLimit()))
                || (body.shuffleQuestions() != null && body.shuffleQuestions() != quiz.isShuffleQuestions())
                || (body.shuffleOptions() != null && body.shuffleOptions() != quiz.isShuffleOptions())) {
            throw new BusinessException(409, "QUIZ_LOCKED", "Quiz đã có lượt làm, không thể đổi cấu trúc hoặc cấu hình");
        }
    }

    static void requireAllowedExtension(Instant oldDeadline, Instant newDeadline, Instant serverNow) {
        if (Objects.equals(oldDeadline, newDeadline)) return;
        if (oldDeadline == null || serverNow.isAfter(oldDeadline)) {
            throw new BusinessException(409, "QUIZ_DEADLINE_CLOSED", "Không thể gia hạn Quiz đã hết hạn và có lượt làm");
        }
        if (newDeadline == null || !newDeadline.isAfter(oldDeadline)) {
            throw new BusinessException(409, "QUIZ_DEADLINE_NOT_EXTENDED", "Hạn mới phải lớn hơn hạn hiện hành");
        }
    }
}
