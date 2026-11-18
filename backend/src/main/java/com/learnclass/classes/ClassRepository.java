package com.learnclass.classes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassRepository extends JpaRepository<Clazz, Long> {

    boolean existsByJoinCode(String joinCode);

    List<Clazz> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
}
