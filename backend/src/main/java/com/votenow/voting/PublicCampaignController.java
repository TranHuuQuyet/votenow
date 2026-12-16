package com.votenow.voting;

import com.votenow.campaign.CampaignStatus;
import com.votenow.common.PageResponse;
import com.votenow.config.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/campaigns")
@Tag(name = "Public / Voting", description = "Public campaign browsing, entries, voting, and leaderboard")
public class PublicCampaignController {

    private final PublicCampaignService publicCampaignService;
    private final LeaderboardService leaderboardService;

    public PublicCampaignController(PublicCampaignService publicCampaignService, LeaderboardService leaderboardService) {
        this.publicCampaignService = publicCampaignService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    @Operation(summary = "Browse and search public campaigns")
    public ResponseEntity<PageResponse<VotingDtos.PublicCampaignSummary>> listCampaigns(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(publicCampaignService.listPublicCampaigns(q, status, page, size));
    }

    @GetMapping("/{campaignId}")
    @Operation(summary = "Get public campaign details and categories")
    public ResponseEntity<VotingDtos.PublicCampaignDetail> getCampaign(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(publicCampaignService.getPublicCampaign(campaignId));
    }

    @GetMapping("/{campaignId}/entries")
    @Operation(summary = "List published entries for a public campaign")
    public ResponseEntity<PageResponse<VotingDtos.PublicEntryResponse>> listEntries(
            @PathVariable UUID campaignId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(publicCampaignService.listPublicEntries(campaignId, categoryId, q, page, size, principal));
    }

    @GetMapping("/{campaignId}/entries/{entryId}")
    @Operation(summary = "Get a single published entry detail")
    public ResponseEntity<VotingDtos.PublicEntryResponse> getEntry(
            @PathVariable UUID campaignId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(publicCampaignService.getPublicEntry(campaignId, entryId, principal));
    }

    @GetMapping("/{campaignId}/leaderboard")
    @Operation(summary = "Get campaign leaderboard respecting visibility settings (Live / AfterEnd / Hidden)")
    public ResponseEntity<VotingDtos.LeaderboardResponse> getLeaderboard(
            @PathVariable UUID campaignId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(leaderboardService.getPublicLeaderboard(campaignId, categoryId, page, size, principal));
    }
}
