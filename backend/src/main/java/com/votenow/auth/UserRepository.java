package com.votenow.auth;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByPlatformRoleAndStatus(PlatformRole platformRole, UserStatus status);

    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<User> findByStatusOrderByCreatedAtDesc(UserStatus status, Pageable pageable);

    @Query("""
            SELECT u FROM User u
            WHERE LOWER(u.email) LIKE :pattern
               OR LOWER(u.displayName) LIKE :pattern
            ORDER BY u.createdAt DESC
            """)
    Page<User> searchByPattern(@Param("pattern") String pattern, Pageable pageable);

    @Query("""
            SELECT u FROM User u
            WHERE u.status = :status
              AND (LOWER(u.email) LIKE :pattern
                   OR LOWER(u.displayName) LIKE :pattern)
            ORDER BY u.createdAt DESC
            """)
    Page<User> searchByPatternAndStatus(
            @Param("pattern") String pattern,
            @Param("status") UserStatus status,
            Pageable pageable
    );
}
