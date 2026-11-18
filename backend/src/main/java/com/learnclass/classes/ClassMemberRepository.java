package com.learnclass.classes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClassMemberRepository extends JpaRepository<ClassMember, Long> {

    boolean existsByClassIdAndStudentId(Long classId, Long studentId);

    Optional<ClassMember> findByClassIdAndStudentId(Long classId, Long studentId);
}
