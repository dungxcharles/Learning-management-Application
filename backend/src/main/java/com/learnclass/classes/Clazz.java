package com.learnclass.classes;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

/**
 * Class entity — maps to `classes` table (schema.sql, Spec §8.1).
 * ("Class" là keyword Java nên dùng tên Clazz.)
 *
 * Columns: id, name (3–150, trimmed), description (≤5000, nullable),
 * join_code CHAR(6) UNIQUE ^[A-Z0-9]{6}$ (system-generated, CL-01),
 * teacher_id FK users, created_at.
 */
@Entity
@Table(name = "classes",
        uniqueConstraints = @UniqueConstraint(name = "uq_classes_join_code", columnNames = "join_code"))
public class Clazz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 5000)
    private String description;

    // CHAR(6) trong schema là bpchar — cần JdbcTypeCode(CHAR) để ddl-auto: validate khớp
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "join_code", nullable = false, length = 6, columnDefinition = "char(6)")
    private String joinCode;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Clazz() {}

    public Clazz(String name, String description, String joinCode, Long teacherId) {
        this.name = name;
        this.description = description;
        this.joinCode = joinCode;
        this.teacherId = teacherId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getJoinCode() { return joinCode; }
    public Long getTeacherId() { return teacherId; }
    public Instant getCreatedAt() { return createdAt; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
}
