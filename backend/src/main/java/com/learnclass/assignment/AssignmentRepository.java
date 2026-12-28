package com.learnclass.assignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByClassIdOrderByCreatedAtDescIdDesc(Long classId);
    List<Assignment> findByClassIdAndStatusOrderByCreatedAtDescIdDesc(Long classId, AssignmentStatus status);
    Optional<Assignment> findByIdAndClassId(Long id, Long classId);
    @Query("SELECT a.classId FROM Assignment a WHERE a.id = :id")
    Optional<Long> findClassIdById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Assignment a WHERE a.id = :id")
    Optional<Assignment> lockById(@Param("id") Long id);
}
