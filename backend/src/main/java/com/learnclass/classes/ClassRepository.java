package com.learnclass.classes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassRepository extends JpaRepository<Clazz, Long> {

    boolean existsByJoinCode(String joinCode);

    Optional<Clazz> findByJoinCode(String joinCode);

    List<Clazz> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
}
