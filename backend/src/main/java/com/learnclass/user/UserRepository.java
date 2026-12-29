package com.learnclass.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    /**
     * SUP-02: mọi thao tác sửa `users` phải khóa rồi sửa trên bản vừa đọc này. Không `save` lại principal của
     * JwtAuthFilter: bản đó đã cũ và sẽ ghi đè `token_version`/`password_hash` mà request khác vừa đổi.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> lockById(@Param("id") Long id);
}
