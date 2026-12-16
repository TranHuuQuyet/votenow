package com.votenow.campaign;

import com.votenow.common.PageResponse;
import com.votenow.config.AuthenticatedUser;
import com.votenow.organization.OrganizationService;
import com.votenow.voting.LeaderboardService;
import com.votenow.voting.VotingDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{orgId}/campaigns")
@Tag(name = "Campaign / Category / Entry", description = "Organization-scoped campaign lifecycle, categories, entries, stats, and internal leaderboard")
public class OrgCampaignController {

    private final OrganizationService organizationService;
    private final CampaignLifecycleService lifecycleService;
    private final CategoryService categoryService;
    private final EntryService entryService;
    private final LeaderboardService leaderboardService;

    public OrgCampaignController(
            OrganizationService organizationService,
            CampaignLifecycleService lifecycleService,
            CategoryService categoryService,
            EntryService entryService,
            LeaderboardService leaderboardService
    ) {
        this.organizationService = organizationService;
        this.lifecycleService = lifecycleService;
        this.categoryService = categoryService;
        this.entryService = entryService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    @Operation(summary = "List campaigns in an organization")
    public ResponseEntity<PageResponse<CampaignDtos.CampaignResponse>> listCampaigns(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(lifecycleService.listOrgCampaigns(orgId, status, page, size));
    }

    @PostMapping
    @Operation(summary = "Create a new DRAFT campaign")
    public ResponseEntity<CampaignDtos.CampaignResponse> createCampaign(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @RequestBody CampaignDtos.CreateCampaignRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(lifecycleService.createCampaign(orgId, request));
    }

    @GetMapping("/{campaignId}")
    @Operation(summary = "Get campaign detail including categories and all entries")
    public ResponseEntity<CampaignDtos.CampaignDetailResponse> getCampaign(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(lifecycleService.getCampaignDetail(orgId, campaignId));
    }

    @PatchMapping("/{campaignId}")
    @Operation(summary = "Edit campaign configuration (allowed only in DRAFT)")
    public ResponseEntity<CampaignDtos.CampaignResponse> updateCampaign(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestBody CampaignDtos.UpdateCampaignRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(lifecycleService.updateDraftCampaign(orgId, campaignId, request));
    }

    @PostMapping("/{campaignId}/lifecycle")
    @Operation(summary = "Execute explicit campaign lifecycle command (publish, pause, resume, end, archive)")
    public ResponseEntity<CampaignDtos.CampaignResponse> lifecycle(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestBody CampaignDtos.LifecycleCommandRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(lifecycleService.executeLifecycleCommand(principal, orgId, campaignId, request));
    }

    @GetMapping("/{campaignId}/stats")
    @Operation(summary = "Get campaign aggregate statistics (UC_Stats)")
    public ResponseEntity<CampaignDtos.CampaignStatsResponse> stats(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(lifecycleService.getCampaignStats(orgId, campaignId));
    }

    @GetMapping("/{campaignId}/leaderboard")
    @Operation(summary = "Get internal campaign leaderboard (always accessible to org members)")
    public ResponseEntity<VotingDtos.LeaderboardResponse> internalLeaderboard(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        Campaign campaign = lifecycleService.requireOrgCampaign(orgId, campaignId);
        return ResponseEntity.ok(leaderboardService.getInternalLeaderboard(campaign, categoryId, page, size));
    }

    @GetMapping("/{campaignId}/categories")
    @Operation(summary = "List categories in a campaign")
    public ResponseEntity<List<CampaignDtos.CategoryResponse>> listCategories(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(categoryService.listCategories(orgId, campaignId));
    }

    @PostMapping("/{campaignId}/categories")
    @Operation(summary = "Create a category inside a campaign")
    public ResponseEntity<CampaignDtos.CategoryResponse> createCategory(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestBody CampaignDtos.CategoryRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(orgId, campaignId, request));
    }

    @PatchMapping("/{campaignId}/categories/{categoryId}")
    @Operation(summary = "Update a category")
    public ResponseEntity<CampaignDtos.CategoryResponse> updateCategory(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID categoryId,
            @RequestBody CampaignDtos.CategoryRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(categoryService.updateCategory(orgId, campaignId, categoryId, request));
    }

    @DeleteMapping("/{campaignId}/categories/{categoryId}")
    @Operation(summary = "Delete an unreferenced category")
    public ResponseEntity<Void> deleteCategory(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID categoryId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        categoryService.deleteCategory(orgId, campaignId, categoryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{campaignId}/entries")
    @Operation(summary = "List all entries (Draft/Published/Unpublished) in a campaign")
    public ResponseEntity<List<CampaignDtos.EntryResponse>> listEntries(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) EntryStatus status
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(entryService.listEntries(orgId, campaignId, categoryId, status));
    }

    @PostMapping("/{campaignId}/entries")
    @Operation(summary = "Create a new DRAFT entry in a campaign")
    public ResponseEntity<CampaignDtos.EntryResponse> createEntry(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @RequestBody CampaignDtos.EntryRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(entryService.createEntry(orgId, campaignId, request));
    }

    @PatchMapping("/{campaignId}/entries/{entryId}")
    @Operation(summary = "Update an entry")
    public ResponseEntity<CampaignDtos.EntryResponse> updateEntry(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID entryId,
            @RequestBody CampaignDtos.EntryRequest request
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(entryService.updateEntry(orgId, campaignId, entryId, request));
    }

    @DeleteMapping("/{campaignId}/entries/{entryId}")
    @Operation(summary = "Delete an entry with no votes")
    public ResponseEntity<Void> deleteEntry(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID entryId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        entryService.deleteEntry(orgId, campaignId, entryId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{campaignId}/entries/{entryId}/publish")
    @Operation(summary = "Publish an entry so it can receive votes")
    public ResponseEntity<CampaignDtos.EntryResponse> publishEntry(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID entryId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(entryService.publishEntry(orgId, campaignId, entryId));
    }

    @PostMapping("/{campaignId}/entries/{entryId}/unpublish")
    @Operation(summary = "Unpublish an entry while preserving existing votes")
    public ResponseEntity<CampaignDtos.EntryResponse> unpublishEntry(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @PathVariable UUID entryId
    ) {
        organizationService.requireMembership(orgId, principal.userId());
        return ResponseEntity.ok(entryService.unpublishEntry(orgId, campaignId, entryId));
    }
}
