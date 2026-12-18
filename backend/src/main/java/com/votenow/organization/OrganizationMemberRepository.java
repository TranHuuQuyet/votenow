package com.votenow.organization;

import com.votenow.auth.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, UUID> {

    List<OrganizationMember> findByUserId(UUID userId);

    List<OrganizationMember> findByOrganizationIdOrderByCreatedAtAsc(UUID organizationId);

    Optional<OrganizationMember> findByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    boolean existsByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    long countByOrganizationId(UUID organizationId);

    @Query("""
            SELECT COUNT(m) FROM OrganizationMember m
            JOIN com.votenow.auth.User u ON u.id = m.userId
            WHERE m.organizationId = :orgId AND m.role = com.votenow.organization.OrgRole.OWNER
              AND u.status = :activeStatus
            """)
    long countActiveOwners(@Param("orgId") UUID orgId, @Param("activeStatus") UserStatus activeStatus);

    @Query("""
            SELECT m.organizationId FROM OrganizationMember m
            WHERE m.userId = :userId AND m.role = com.votenow.organization.OrgRole.OWNER
            """)
    List<UUID> findOwnedOrganizationIdsByUserId(@Param("userId") UUID userId);
}
