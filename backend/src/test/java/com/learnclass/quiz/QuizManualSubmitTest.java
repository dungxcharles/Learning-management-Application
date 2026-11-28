package com.learnclass.quiz;

import com.learnclass.common.BusinessException;
import com.learnclass.quiz.dto.SubmitAttemptRequest;
import com.learnclass.quiz.dto.SubmitAttemptRequest.AnswerItem;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-08 tests — Nộp thủ công theo đáp án trên màn hình (Spec QZ-08, AC-QZ-08, §5.2).
 * QZ-08.01: Chốt payload ảnh chụp toàn lượt và cách biểu diễn câu bỏ trống (`optionId == null` hoặc bỏ qua).
 */
class QuizManualSubmitTest {

    @Test
    void normalizeSubmitSnapshot_handlesSelectedExplicitNullBlankAndOmittedBlank_QZ0801() {
        // Full snapshot: Q10 selected 101, Q20 explicitly blank (null), Q30 omitted (blank)
        SubmitAttemptRequest req = new SubmitAttemptRequest(List.of(
                new AnswerItem(10L, 101L),
                new AnswerItem(20L, null)
        ));

        QuizAttemptService.SubmitSnapshot snapshot = QuizAttemptService.normalizeSubmitSnapshot(req);
        assertEquals(Set.of(10L, 20L), snapshot.seenQuestionIds(),
                "seenQuestionIds must preserve questionIds with optionId=null for quiz-belonging validation");
        assertEquals(Map.of(10L, 101L), snapshot.selectedByQuestion());
        assertFalse(snapshot.selectedByQuestion().containsKey(20L), "Explicit optionId=null must normalize as blank");
        assertFalse(snapshot.selectedByQuestion().containsKey(30L), "Omitted questionId represents blank");

        // All-blank snapshot via empty array []
        QuizAttemptService.SubmitSnapshot allBlank = QuizAttemptService.normalizeSubmitSnapshot(
                new SubmitAttemptRequest(List.of()));
        assertTrue(allBlank.seenQuestionIds().isEmpty());
        assertTrue(allBlank.selectedByQuestion().isEmpty());
    }

    @Test
    void normalizeSubmitSnapshot_rejectsMissingAnswersNullQuestionIdAndDuplicates_QZ0801() {
        // 1. Null request body or null answers list -> 400 VALIDATION_ERROR
        BusinessException nullBody = assertThrows(BusinessException.class,
                () -> QuizAttemptService.normalizeSubmitSnapshot(null));
        assertEquals(400, nullBody.status());
        assertEquals("VALIDATION_ERROR", nullBody.errorCode());
        assertTrue(nullBody.fieldErrors().containsKey("answers"));

        BusinessException nullList = assertThrows(BusinessException.class,
                () -> QuizAttemptService.normalizeSubmitSnapshot(new SubmitAttemptRequest(null)));
        assertEquals(400, nullList.status());
        assertEquals("VALIDATION_ERROR", nullList.errorCode());
        assertTrue(nullList.fieldErrors().containsKey("answers"));

        // 2. Null item or null questionId -> 400 VALIDATION_ERROR with indexed fieldErrors
        BusinessException nullQuestion = assertThrows(BusinessException.class,
                () -> QuizAttemptService.normalizeSubmitSnapshot(new SubmitAttemptRequest(Arrays.asList(
                        new AnswerItem(10L, 101L),
                        null,
                        new AnswerItem(null, 202L)
                ))));
        assertEquals(400, nullQuestion.status());
        assertEquals("VALIDATION_ERROR", nullQuestion.errorCode());
        assertTrue(nullQuestion.fieldErrors().containsKey("answers[1].questionId"));
        assertTrue(nullQuestion.fieldErrors().containsKey("answers[2].questionId"));

        // 3. Duplicate questionId (even if one is null) -> 400 VALIDATION_ERROR
        BusinessException dup = assertThrows(BusinessException.class,
                () -> QuizAttemptService.normalizeSubmitSnapshot(new SubmitAttemptRequest(List.of(
                        new AnswerItem(10L, 101L),
                        new AnswerItem(10L, null)
                ))));
        assertEquals(400, dup.status());
        assertEquals("VALIDATION_ERROR", dup.errorCode());
        assertTrue(dup.fieldErrors().containsKey("answers[1].questionId"));
    }
}
