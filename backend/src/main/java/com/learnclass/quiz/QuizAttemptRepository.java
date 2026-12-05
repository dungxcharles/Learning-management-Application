package com.learnclass.quiz;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findByQuizIdAndStudentId(Long quizId, Long studentId);

    boolean existsByQuizId(Long quizId);

    long countByQuizId(Long quizId);

    @Query("SELECT a.quizId, COUNT(a) FROM QuizAttempt a WHERE a.quizId IN :quizIds GROUP BY a.quizId")
    List<Object[]> countGroupedByQuizIds(@Param("quizIds") List<Long> quizIds);

    List<QuizAttempt> findByQuizIdInAndStudentId(List<Long> quizIds, Long studentId);

    List<QuizAttempt> findByQuizIdOrderByStartTimeDescIdDesc(Long quizId);

    List<QuizAttempt> findByQuizIdAndStatus(Long quizId, QuizAttemptStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM QuizAttempt a WHERE a.quizId = :quizId AND a.status = :status ORDER BY a.id")
    List<QuizAttempt> lockByQuizIdAndStatus(@Param("quizId") Long quizId, @Param("status") QuizAttemptStatus status);

    @Query("SELECT a FROM QuizAttempt a WHERE a.status = :status AND a.effectiveEndTime < :graceCutoff ORDER BY a.effectiveEndTime ASC, a.id ASC")
    List<QuizAttempt> findExpiredOpenAttempts(@Param("status") QuizAttemptStatus status,
                                              @Param("graceCutoff") Instant graceCutoff);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM QuizAttempt a WHERE a.id = :id")
    Optional<QuizAttempt> lockById(@Param("id") Long id);
}
