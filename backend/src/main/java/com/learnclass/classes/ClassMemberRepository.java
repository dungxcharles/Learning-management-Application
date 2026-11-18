package com.learnclass.classes;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClassMemberRepository extends JpaRepository<ClassMember, Long> {

    boolean existsByClassIdAndStudentId(Long classId, Long studentId);

    Optional<ClassMember> findByClassIdAndStudentId(Long classId, Long studentId);

    // CL-02.01: các lớp một Student đã tham gia (mới nhất trước theo joinedAt)
    List<ClassMember> findByStudentIdOrderByJoinedAtDesc(Long studentId);

    // CL-02.02: danh sách thành viên của một lớp (theo joinedAt tăng dần)
    List<ClassMember> findByClassIdOrderByJoinedAtAsc(Long classId);

    // CL-05.02: đếm thành viên của lớp để kiểm điều kiện xóa lớp rỗng
    long countByClassId(Long classId);

    // CL-04.03: khóa dòng membership (PESSIMISTIC_WRITE / SELECT FOR UPDATE) trong
    // transaction trước khi kiểm điều kiện và xóa — cùng cơ chế QZ-04/AS-03 Sprint 2 dùng
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM ClassMember m WHERE m.classId = :classId AND m.studentId = :studentId")
    Optional<ClassMember> lockByClassIdAndStudentId(@Param("classId") Long classId, @Param("studentId") Long studentId);
}
