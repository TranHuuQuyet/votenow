package com.votenow.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE EmailVerificationToken t SET t.invalidatedAt = :now WHERE t.userId = :userId AND t.usedAt IS NULL AND t.invalidatedAt IS NULL")
    int invalidateActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
}
