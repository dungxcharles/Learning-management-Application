package com.learnclass.classes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

/**
 * Repository for `user_hidden_class` (PB-04 / G08).
 */
public interface UserHiddenClassRepository extends JpaRepository<UserHiddenClass, UserHiddenClassId> {

    @Query("SELECT h.id.classId FROM UserHiddenClass h WHERE h.id.userId = :userId")
    Set<Long> findHiddenClassIdsByUserId(@Param("userId") Long userId);

    boolean existsByIdUserIdAndIdClassId(Long userId, Long classId);

    long countByIdClassId(Long classId);

    @Modifying
    @Query(
            value = "INSERT INTO user_hidden_class (user_id, class_id, hidden_at) "
                    + "VALUES (:userId, :classId, clock_timestamp()) "
                    + "ON CONFLICT (user_id, class_id) DO NOTHING",
            nativeQuery = true
    )
    int insertIgnore(@Param("userId") Long userId, @Param("classId") Long classId);

    @Modifying
    @Query("DELETE FROM UserHiddenClass h WHERE h.id.userId = :userId AND h.id.classId = :classId")
    int deleteByUserIdAndClassId(@Param("userId") Long userId, @Param("classId") Long classId);
}
