package com.votenow.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:action IS NULL OR a.action = :action)
              AND (:actorUserId IS NULL OR a.actorUserId = :actorUserId)
              AND (:fromTs IS NULL OR a.createdAt >= :fromTs)
              AND (:toTs IS NULL OR a.createdAt <= :toTs)
            ORDER BY a.createdAt DESC
            """)
    Page<AuditLog> searchAuditLogs(
            @Param("action") String action,
            @Param("actorUserId") UUID actorUserId,
            @Param("fromTs") Instant fromTs,
            @Param("toTs") Instant toTs,
            Pageable pageable
    );
}
