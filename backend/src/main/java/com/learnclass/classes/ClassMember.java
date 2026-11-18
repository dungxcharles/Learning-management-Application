package com.learnclass.classes;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * ClassMember entity — maps to `class_member` table (schema.sql, Spec §8.1).
 *
 * UNIQUE(class_id, student_id) — uq_class_member chặn tạo bản ghi trùng khi
 * 2 request join đồng thời (§11 case 1, CL-03.03). joined_at là giờ server.
 */
@Entity
@Table(name = "class_member",
        uniqueConstraints = @UniqueConstraint(name = "uq_class_member", columnNames = {"class_id", "student_id"}))
public class ClassMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected ClassMember() {}

    public ClassMember(Long classId, Long studentId, Instant joinedAt) {
        this.classId = classId;
        this.studentId = studentId;
        this.joinedAt = joinedAt;
    }

    public Long getId() { return id; }
    public Long getClassId() { return classId; }
    public Long getStudentId() { return studentId; }
    public Instant getJoinedAt() { return joinedAt; }
}
