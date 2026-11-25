package com.learnclass.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizIdOrderByOrderIndexAscIdAsc(Long quizId);

    long countByQuizId(Long quizId);

    void deleteByQuizId(Long quizId);
}
