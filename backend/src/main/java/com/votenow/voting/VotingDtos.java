package com.votenow.voting;

import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.ResultVisibility;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class VotingDtos {

    private VotingDtos() {
    }

    public record CastVoteRequest(UUID entryId, UUID userId, UUID campaignId) {
    }

    public record VoteResponse(
            UUID voteId,
            UUID campaignId,
            UUID entryId,
            Instant votedAtUtc
    ) {
    }

    public record PublicCategorySummary(
            UUID id,
            String name,
            String description,
            int displayOrder
    ) {
    }

    public record PublicCampaignSummary(
            UUID id,
            UUID organizationId,
            String organizationName,
            String title,
            String slug,
            String description,
            Instant startAt,
            Instant endAt,
            CampaignStatus storedStatus,
            CampaignStatus effectiveStatus,
            ResultVisibility resultVisibility
    ) {
    }

    public record PublicCampaignDetail(
            UUID id,
            UUID organizationId,
            String organizationName,
            String title,
            String slug,
            String description,
            Instant startAt,
            Instant endAt,
            CampaignStatus storedStatus,
            CampaignStatus effectiveStatus,
            ResultVisibility resultVisibility,
            List<PublicCategorySummary> categories
    ) {
    }

    public record PublicEntryResponse(
            UUID id,
            UUID campaignId,
            UUID categoryId,
            String categoryName,
            String title,
            String slug,
            String description,
            String mediaUrl,
            boolean votedByCurrentUser,
            Instant createdAt
    ) {
    }

    public record LeaderboardItem(
            int rank,
            UUID entryId,
            String title,
            String slug,
            UUID categoryId,
            String categoryName,
            long voteCount
    ) {
    }

    public record LeaderboardResponse(
            UUID campaignId,
            CampaignStatus effectiveStatus,
            ResultVisibility resultVisibility,
            Instant snapshotAtUtc,
            List<LeaderboardItem> items,
            int page,
            int size,
            long totalItems,
            int totalPages
    ) {
    }
}
