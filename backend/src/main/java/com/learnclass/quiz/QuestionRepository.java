package com.learnclass.quiz;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizIdOrderByOrderIndexAscIdAsc(Long quizId);

    long countByQuizId(Long quizId);

    @Query("SELECT q.quizId, COUNT(q) FROM Question q WHERE q.quizId IN :quizIds GROUP BY q.quizId")
    List<Object[]> countGroupedByQuizIds(@Param("quizIds") Collection<Long> quizIds);

    void deleteByQuizId(Long quizId);
}
