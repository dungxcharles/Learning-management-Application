package com.learnclass.quiz;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;

    public QuizScoringService(QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository) {
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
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
}
