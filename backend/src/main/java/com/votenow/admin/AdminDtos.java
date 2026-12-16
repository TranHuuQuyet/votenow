package com.votenow.admin;

import com.votenow.auth.PlatformRole;
import com.votenow.auth.UserStatus;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.ResultVisibility;

import java.time.Instant;
import java.util.UUID;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record UpdateUserStatusRequest(String status, String reason) {
    }

    public record UpdateUserStatusResponse(
            UUID userId,
            UserStatus status,
            boolean changed,
            String message
    ) {
    }

    public record AdminUserSummary(
            UUID id,
            String email,
            String displayName,
            PlatformRole platformRole,
            UserStatus status,
            Instant emailVerifiedAt,
            Instant createdAt
    ) {
    }

    public record AdminOrganizationSummary(
            UUID id,
            String name,
            String description,
            UUID createdBy,
            long memberCount,
            Instant createdAt
    ) {
    }

    public record AdminCampaignSummary(
            UUID id,
            UUID organizationId,
            String organizationName,
            String title,
            String slug,
            CampaignStatus storedStatus,
            CampaignStatus effectiveStatus,
            ResultVisibility resultVisibility,
            Instant startAt,
            Instant endAt,
            Instant createdAt
    ) {
    }

    public record AuditLogResponse(
            UUID id,
            UUID actorUserId,
            String action,
            String targetType,
            UUID targetId,
            String outcome,
            String reason,
            String metadataJson,
            Instant createdAt
    ) {
    }
}
