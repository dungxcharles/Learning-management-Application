package com.learnclass.classes;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClassRepository extends JpaRepository<Clazz, Long> {

    boolean existsByJoinCode(String joinCode);

    Optional<Clazz> findByJoinCode(String joinCode);

    List<Clazz> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);

    // CL-05: khóa dòng class (PESSIMISTIC_WRITE / SELECT FOR UPDATE) trong transaction
    // trước khi đếm lại 4 nhóm dữ liệu rồi xóa — cùng cơ chế DOC-01/QZ-01/AS-01 Sprint 2 dùng
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Clazz c WHERE c.id = :id")
    Optional<Clazz> lockById(@Param("id") Long id);
}
