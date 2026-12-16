package com.votenow.organization;

import com.votenow.auth.UserStatus;

import java.time.Instant;
import java.util.UUID;

public final class OrganizationDtos {

    private OrganizationDtos() {
    }

    public record CreateOrganizationRequest(String name, String description) {
    }

    public record UpdateOrganizationRequest(String name, String description) {
    }

    public record AddMemberRequest(UUID userId, String email, OrgRole role) {
    }

    public record UpdateMemberRoleRequest(OrgRole role) {
    }

    public record OrganizationResponse(
            UUID id,
            String name,
            String description,
            UUID createdBy,
            OrgRole currentUserRole,
            long memberCount,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record MemberResponse(
            UUID userId,
            String email,
            String displayName,
            OrgRole role,
            UserStatus userStatus,
            Instant joinedAt
    ) {
    }

    public record OrganizationStatsResponse(
            UUID organizationId,
            long totalCampaigns,
            long activeCampaigns,
            long totalEntries,
            long publishedEntries,
            long totalVotes,
            Instant computedAtUtc
    ) {
    }
}
