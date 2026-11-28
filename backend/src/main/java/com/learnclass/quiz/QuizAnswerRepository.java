package com.learnclass.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    Optional<QuizAnswer> findByAttemptIdAndQuestionId(Long attemptId, Long questionId);

    List<QuizAnswer> findByAttemptId(Long attemptId);
}
