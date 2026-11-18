package com.learnclass.classes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassMemberRepository extends JpaRepository<ClassMember, Long> {

    boolean existsByClassIdAndStudentId(Long classId, Long studentId);

    Optional<ClassMember> findByClassIdAndStudentId(Long classId, Long studentId);

    // CL-02.01: các lớp một Student đã tham gia (mới nhất trước theo joinedAt)
    List<ClassMember> findByStudentIdOrderByJoinedAtDesc(Long studentId);

    // CL-02.02: danh sách thành viên của một lớp (theo joinedAt tăng dần)
    List<ClassMember> findByClassIdOrderByJoinedAtAsc(Long classId);
}
