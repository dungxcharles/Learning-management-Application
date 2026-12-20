package com.learnclass.quiz;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByClassIdOrderByCreatedAtDescIdDesc(Long classId);

    List<Quiz> findByClassIdAndStatusOrderByCreatedAtDescIdDesc(Long classId, QuizStatus status);

    Optional<Quiz> findByIdAndClassId(Long id, Long classId);

    long countByClassId(Long classId);

    @Query("SELECT q.classId FROM Quiz q WHERE q.id = :id")
    Optional<Long> findClassIdById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM Quiz q WHERE q.id = :id")
    Optional<Quiz> lockById(@Param("id") Long id);
}
