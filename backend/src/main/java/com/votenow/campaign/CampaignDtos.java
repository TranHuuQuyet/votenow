package com.votenow.campaign;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CampaignDtos {

    private CampaignDtos() {
    }

    public record CreateCampaignRequest(
            String title,
            String slug,
            String description,
            String startAt,
            String endAt,
            ResultVisibility resultVisibility
    ) {
    }

    public record UpdateCampaignRequest(
            String title,
            String slug,
            String description,
            String startAt,
            String endAt,
            ResultVisibility resultVisibility
    ) {
    }

    public record LifecycleCommandRequest(String command, String reason) {
    }

    public record CategoryRequest(String name, String description, Integer displayOrder) {
    }

    public record EntryRequest(
            String title,
            String slug,
            String description,
            String mediaUrl,
            UUID categoryId
    ) {
    }

    public record CategoryResponse(
            UUID id,
            UUID campaignId,
            String name,
            String description,
            int displayOrder,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record EntryResponse(
            UUID id,
            UUID campaignId,
            UUID categoryId,
            String title,
            String slug,
            String description,
            String mediaUrl,
            EntryStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record CampaignResponse(
            UUID id,
            UUID organizationId,
            String title,
            String slug,
            String description,
            Instant startAt,
            Instant endAt,
            CampaignStatus storedStatus,
            CampaignStatus effectiveStatus,
            ResultVisibility resultVisibility,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record CampaignDetailResponse(
            CampaignResponse campaign,
            List<CategoryResponse> categories,
            List<EntryResponse> entries
    ) {
    }

    public record CampaignStatsResponse(
            UUID campaignId,
            CampaignStatus effectiveStatus,
            long totalEntries,
            long publishedEntries,
            long totalVotes,
            long uniqueVoters,
            Instant computedAtUtc
    ) {
    }
}
