package com.learnclass.quiz;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Shared Quiz scoring service — Spec §7.4 (QZ-09), AC-QZ-09, §5.1 (HALF_UP 2 decimals).
 * Single scoring entry point reused by both manual submit (QZ-08) and auto-submit (QZ-07).
 */
@Service
public class QuizScoringService {

    /**
     * QZ-09.01: Tập câu hỏi và khóa đáp án chuẩn ở backend cho một Quiz đã chốt.
     * Mọi câu hỏi trong `correctOptionIdByQuestionId` có trọng số bằng nhau; tổng số câu lấy trực tiếp
     * từ kích thước tập câu hỏi của đề đã chốt (`totalQuestions()`).
     */
    public record AnswerKey(Long quizId, Map<Long, Long> correctOptionIdByQuestionId) {
        public AnswerKey {
            if (quizId == null) {
                throw new IllegalArgumentException("quizId không được rỗng");
            }
            if (correctOptionIdByQuestionId == null || correctOptionIdByQuestionId.isEmpty()) {
                throw new IllegalStateException("Đề Quiz " + quizId + " phải có ít nhất 1 câu hỏi để chấm điểm");
            }
            correctOptionIdByQuestionId = Collections.unmodifiableMap(new LinkedHashMap<>(correctOptionIdByQuestionId));
        }

        public int totalQuestions() {
            return correctOptionIdByQuestionId.size();
        }

        public Long correctOptionIdFor(Long questionId) {
            return correctOptionIdByQuestionId.get(questionId);
        }
    }

    /**
     * QZ-09.03: Kết quả chấm điểm chuẩn dùng cho cả API response và lưu `quiz_attempt.score` (`NUMERIC(4,2)`).
     */
    public record ScoreResult(int correctCount, int totalQuestions, BigDecimal score) {
        public ScoreResult {
            if (totalQuestions <= 0) {
                throw new IllegalArgumentException("totalQuestions phải lớn hơn 0");
            }
            if (correctCount < 0 || correctCount > totalQuestions) {
                throw new IllegalArgumentException("correctCount không hợp lệ: " + correctCount + "/" + totalQuestions);
            }
            if (score == null) {
                throw new IllegalArgumentException("score không được rỗng");
            }
        }
    }

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizAnswerRepository quizAnswerRepository;

    public QuizScoringService(QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository,
                              QuizAnswerRepository quizAnswerRepository) {
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizAnswerRepository = quizAnswerRepository;
    }

    /**
     * QZ-09.04: Điểm chấm dùng chung duy nhất từ `quizId` và bộ đáp án (`questionId -> optionId`) —
     * dùng trực tiếp cho luồng nộp thủ công (`QZ-08`) và được `scorePersistedAttempt` (`QZ-07`) tái sử dụng.
     */
    @Transactional(readOnly = true)
    public ScoreResult scoreAnswers(Long quizId, Map<Long, Long> selectedOptionIdByQuestionId) {
        AnswerKey answerKey = loadAnswerKey(quizId);
        return evaluate(answerKey, selectedOptionIdByQuestionId);
    }

    /**
     * QZ-09.04: Chấm một Attempt từ các bản ghi `quiz_answer` đã autosave trên DB (`QZ-07` tự thu)
     * bằng cách quy về cùng một điểm chấm `scoreAnswers(quizId, ...)`.
     */
    @Transactional(readOnly = true)
    public ScoreResult scorePersistedAttempt(Long quizId, Long attemptId) {
        if (attemptId == null) {
            throw new IllegalArgumentException("attemptId không được rỗng");
        }
        List<QuizAnswer> savedAnswers = quizAnswerRepository.findByAttemptId(attemptId);
        Map<Long, Long> byQuestion = new LinkedHashMap<>(savedAnswers.size());
        for (QuizAnswer answer : savedAnswers) {
            if (answer.getQuestionId() != null && answer.getSelectedOptionId() != null) {
                byQuestion.put(answer.getQuestionId(), answer.getSelectedOptionId());
            }
        }
        return scoreAnswers(quizId, byQuestion);
    }

    /**
     * QZ-09.01: Tải tập câu hỏi và khóa đáp án đúng (1 `optionId` đúng/câu) của đề từ DB bằng 2 truy vấn batch (không N+1).
     */
    @Transactional(readOnly = true)
    public AnswerKey loadAnswerKey(Long quizId) {
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quizId);
        if (questions.isEmpty()) {
            throw new IllegalStateException("Đề Quiz " + quizId + " không có câu hỏi để chấm điểm");
        }
        List<Long> questionIds = questions.stream().map(Question::getId).toList();
        List<QuestionOption> options = questionOptionRepository.findByQuestionIdInOrderByIdAsc(questionIds);
        return buildAnswerKey(quizId, questions, options);
    }

    /**
     * Pure builder for deterministic unit testing and reuse: validates every question in the locked quiz
     * has exactly 1 correct option and preserves the locked question set (equal weight per question).
     */
    static AnswerKey buildAnswerKey(Long quizId, List<Question> questions, List<QuestionOption> options) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalStateException("Đề Quiz " + quizId + " không có câu hỏi để chấm điểm");
        }

        Map<Long, List<QuestionOption>> optionsByQuestion = (options == null ? List.<QuestionOption>of() : options)
                .stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        Map<Long, Long> correctByQuestion = new LinkedHashMap<>(questions.size());
        for (Question q : questions) {
            if (q == null || q.getId() == null) {
                throw new IllegalStateException("Câu hỏi không hợp lệ trong đề Quiz " + quizId);
            }
            if (correctByQuestion.containsKey(q.getId())) {
                throw new IllegalStateException("Trùng câu hỏi " + q.getId() + " trong đề Quiz " + quizId);
            }
            List<QuestionOption> qOptions = optionsByQuestion.getOrDefault(q.getId(), List.of());
            List<QuestionOption> correctOptions = qOptions.stream()
                    .filter(QuestionOption::isCorrect)
                    .toList();
            if (correctOptions.size() != 1 || correctOptions.get(0).getId() == null) {
                throw new IllegalStateException(
                        "Câu hỏi " + q.getId() + " phải có đúng 1 đáp án đúng, thực tế: " + correctOptions.size());
            }
            correctByQuestion.put(q.getId(), correctOptions.get(0).getId());
        }

        return new AnswerKey(quizId, correctByQuestion);
    }

    /**
     * QZ-09.02: So sánh `optionId` thực tế được chọn với khóa đáp án chuẩn cho từng câu hỏi của đề.
     * Thứ tự hiển thị (kể cả khi bật trộn câu/trộn lựa chọn) và nhãn A/B/C/D không ảnh hưởng kết quả;
     * câu bỏ trống (`null`/thiếu), đáp án sai hoặc `questionId` ngoài đề đều không được tính điểm.
     */
    public static int countCorrectAnswers(AnswerKey answerKey, Map<Long, Long> selectedOptionIdByQuestionId) {
        if (answerKey == null) {
            throw new IllegalArgumentException("answerKey không được rỗng");
        }
        if (selectedOptionIdByQuestionId == null || selectedOptionIdByQuestionId.isEmpty()) {
            return 0;
        }
        int correctCount = 0;
        for (Map.Entry<Long, Long> entry : answerKey.correctOptionIdByQuestionId().entrySet()) {
            Long selectedOptionId = selectedOptionIdByQuestionId.get(entry.getKey());
            if (selectedOptionId != null && entry.getValue().equals(selectedOptionId)) {
                correctCount++;
            }
        }
        return correctCount;
    }

    /**
     * QZ-09.02: Overload nhận trực tiếp danh sách `QuizAnswer` đã lưu trong DB.
     */
    public static int countCorrectAnswers(AnswerKey answerKey, List<QuizAnswer> savedAnswers) {
        if (answerKey == null) {
            throw new IllegalArgumentException("answerKey không được rỗng");
        }
        if (savedAnswers == null || savedAnswers.isEmpty()) {
            return 0;
        }
        Map<Long, Long> byQuestion = new LinkedHashMap<>(savedAnswers.size());
        for (QuizAnswer answer : savedAnswers) {
            if (answer != null && answer.getQuestionId() != null && answer.getSelectedOptionId() != null) {
                byQuestion.put(answer.getQuestionId(), answer.getSelectedOptionId());
            }
        }
        return countCorrectAnswers(answerKey, byQuestion);
    }

    /**
     * QZ-09.03: Tính điểm thang 10 làm tròn `HALF_UP` đến 2 chữ số thập phân (`Spec.md` §5.1, QZ-09, AC-QZ-09).
     */
    public static ScoreResult calculateScore(int correctCount, int totalQuestions) {
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("totalQuestions phải lớn hơn 0");
        }
        if (correctCount < 0 || correctCount > totalQuestions) {
            throw new IllegalArgumentException("correctCount không hợp lệ: " + correctCount + "/" + totalQuestions);
        }
        BigDecimal score = BigDecimal.valueOf(correctCount)
                .multiply(BigDecimal.TEN)
                .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
        return new ScoreResult(correctCount, totalQuestions, score);
    }

    /** QZ-09.03: Chấm trọn vẹn từ `AnswerKey` và map đáp án (`questionId -> optionId`). */
    public static ScoreResult evaluate(AnswerKey answerKey, Map<Long, Long> selectedOptionIdByQuestionId) {
        int correctCount = countCorrectAnswers(answerKey, selectedOptionIdByQuestionId);
        return calculateScore(correctCount, answerKey.totalQuestions());
    }

    /** QZ-09.03: Chấm trọn vẹn từ `AnswerKey` và danh sách `QuizAnswer` trong DB. */
    public static ScoreResult evaluate(AnswerKey answerKey, List<QuizAnswer> savedAnswers) {
        int correctCount = countCorrectAnswers(answerKey, savedAnswers);
        return calculateScore(correctCount, answerKey.totalQuestions());
    }
}
