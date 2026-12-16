package com.votenow.campaign;

import com.votenow.admin.AuditService;
import com.votenow.common.ApiException;
import com.votenow.common.PageResponse;
import com.votenow.common.ValidationUtils;
import com.votenow.config.AuthenticatedUser;
import com.votenow.voting.VoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CampaignLifecycleService {

    public static class PersistedEndOnResumeException extends ApiException {
        public PersistedEndOnResumeException(String message) {
            super(HttpStatus.CONFLICT, "CAMPAIGN_ENDED", message);
        }
    }

    private final CampaignRepository campaignRepository;
    private final CategoryRepository categoryRepository;
    private final EntryRepository entryRepository;
    private final VoteRepository voteRepository;
    private final CampaignStatusResolver statusResolver;
    private final CategoryService categoryService;
    private final EntryService entryService;
    private final AuditService auditService;
    private final Clock clock;

    public CampaignLifecycleService(
            CampaignRepository campaignRepository,
            CategoryRepository categoryRepository,
            EntryRepository entryRepository,
            VoteRepository voteRepository,
            CampaignStatusResolver statusResolver,
            CategoryService categoryService,
            EntryService entryService,
            AuditService auditService,
            Clock clock
    ) {
        this.campaignRepository = campaignRepository;
        this.categoryRepository = categoryRepository;
        this.entryRepository = entryRepository;
        this.voteRepository = voteRepository;
        this.statusResolver = statusResolver;
        this.categoryService = categoryService;
        this.entryService = entryService;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<CampaignDtos.CampaignResponse> listOrgCampaigns(UUID orgId, CampaignStatus statusFilter, int page, int size) {
        ValidationUtils.validatePagination(page, size);
        List<CampaignDtos.CampaignResponse> all = campaignRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream()
                .map(this::toResponse)
                .filter(c -> statusFilter == null || c.effectiveStatus() == statusFilter)
                .toList();

        int start = Math.min((page - 1) * size, all.size());
        int end = Math.min(start + size, all.size());
        return PageResponse.of(all.subList(start, end), page, size, all.size());
    }

    @Transactional(readOnly = true)
    public CampaignDtos.CampaignDetailResponse getCampaignDetail(UUID orgId, UUID campaignId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        List<CampaignDtos.CategoryResponse> categories = categoryRepository
                .findByCampaignIdOrderByDisplayOrderAscNameAsc(campaignId)
                .stream()
                .map(categoryService::toResponse)
                .toList();
        List<CampaignDtos.EntryResponse> entries = entryRepository
                .findByCampaignIdOrderByCreatedAtDesc(campaignId)
                .stream()
                .map(entryService::toResponse)
                .toList();
        return new CampaignDtos.CampaignDetailResponse(toResponse(campaign), categories, entries);
    }

    @Transactional
    public CampaignDtos.CampaignResponse createCampaign(UUID orgId, CampaignDtos.CreateCampaignRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String title = ValidationUtils.validateRequiredText("title", request.title(), 3, 120);
        String slug = ValidationUtils.validateSlug(request.slug());
        String description = ValidationUtils.validateOptionalText("description", request.description(), 5000);
        Instant startAt = ValidationUtils.parseRequiredUtcTimestamp("startAt", request.startAt());
        Instant endAt = ValidationUtils.parseRequiredUtcTimestamp("endAt", request.endAt());
        if (!endAt.isAfter(startAt)) {
            throw ApiException.validation("endAt", "endAt must be strictly after startAt");
        }
        if (campaignRepository.existsByOrganizationIdAndSlug(orgId, slug)) {
            throw ApiException.conflict("CAMPAIGN_SLUG_EXISTS", "Campaign slug already exists in this organization");
        }

        Instant now = clock.instant();
        Campaign campaign = new Campaign();
        campaign.setId(UUID.randomUUID());
        campaign.setOrganizationId(orgId);
        campaign.setTitle(title);
        campaign.setSlug(slug);
        campaign.setDescription(description);
        campaign.setStartAt(startAt);
        campaign.setEndAt(endAt);
        campaign.setStatus(CampaignStatus.DRAFT);
        campaign.setResultVisibility(request.resultVisibility() == null ? ResultVisibility.LIVE : request.resultVisibility());
        campaign.setCreatedAt(now);
        campaign.setUpdatedAt(now);
        campaignRepository.save(campaign);
        return toResponse(campaign);
    }

    @Transactional
    public CampaignDtos.CampaignResponse updateDraftCampaign(UUID orgId, UUID campaignId, CampaignDtos.UpdateCampaignRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        // FR-CAM-01: configuration edits allowed ONLY while in DRAFT
        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw ApiException.conflict("CAMPAIGN_NOT_DRAFT", "Campaign configuration can only be edited while in DRAFT status");
        }

        if (request.title() != null) {
            campaign.setTitle(ValidationUtils.validateRequiredText("title", request.title(), 3, 120));
        }
        if (request.slug() != null) {
            String slug = ValidationUtils.validateSlug(request.slug());
            if (campaignRepository.existsByOrganizationIdAndSlugAndIdNot(orgId, slug, campaignId)) {
                throw ApiException.conflict("CAMPAIGN_SLUG_EXISTS", "Campaign slug already exists in this organization");
            }
            campaign.setSlug(slug);
        }
        if (request.description() != null) {
            campaign.setDescription(ValidationUtils.validateOptionalText("description", request.description(), 5000));
        }
        Instant newStart = request.startAt() != null
                ? ValidationUtils.parseRequiredUtcTimestamp("startAt", request.startAt())
                : campaign.getStartAt();
        Instant newEnd = request.endAt() != null
                ? ValidationUtils.parseRequiredUtcTimestamp("endAt", request.endAt())
                : campaign.getEndAt();
        if (!newEnd.isAfter(newStart)) {
            throw ApiException.validation("endAt", "endAt must be strictly after startAt");
        }
        campaign.setStartAt(newStart);
        campaign.setEndAt(newEnd);
        if (request.resultVisibility() != null) {
            campaign.setResultVisibility(request.resultVisibility());
        }
        campaign.setUpdatedAt(clock.instant());
        campaignRepository.save(campaign);
        return toResponse(campaign);
    }

    @Transactional(noRollbackFor = PersistedEndOnResumeException.class)
    public CampaignDtos.CampaignResponse executeLifecycleCommand(
            AuthenticatedUser principal,
            UUID orgId,
            UUID campaignId,
            CampaignDtos.LifecycleCommandRequest request
    ) {
        if (request == null || request.command() == null || request.command().trim().isEmpty()) {
            throw ApiException.validation("command", "Lifecycle command must be one of: publish, pause, resume, end, archive");
        }
        String cmd = request.command().trim().toLowerCase(Locale.ROOT);
        String reason = null;
        if (request.reason() != null && !request.reason().trim().isEmpty()) {
            reason = ValidationUtils.validateRequiredText("reason", request.reason(), 10, 500);
        }

        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        Instant nowUtc = clock.instant();
        CampaignStatus effectiveBefore = statusResolver.resolveEffectiveStatus(
                campaign.getStatus(), campaign.getStartAt(), campaign.getEndAt(), nowUtc
        );

        CampaignStatus targetStatus;
        String auditAction;

        switch (cmd) {
            case "publish" -> {
                if (campaign.getStatus() != CampaignStatus.DRAFT) {
                    throw ApiException.conflict("INVALID_TRANSITION", "Only DRAFT campaigns can be published");
                }
                if (!campaign.getEndAt().isAfter(nowUtc)) {
                    throw ApiException.conflict("CAMPAIGN_END_IN_PAST", "Cannot publish a campaign whose endAt is in the past");
                }
                long publishedCount = entryRepository.countByCampaignIdAndStatus(campaignId, EntryStatus.PUBLISHED);
                if (publishedCount < 1) {
                    throw ApiException.conflict("NO_PUBLISHED_ENTRIES", "Campaign must have at least one PUBLISHED entry before publishing");
                }
                targetStatus = campaign.getStartAt().isAfter(nowUtc) ? CampaignStatus.SCHEDULED : CampaignStatus.ACTIVE;
                auditAction = "CAMPAIGN_PUBLISH";
            }
            case "pause" -> {
                if (effectiveBefore != CampaignStatus.SCHEDULED && effectiveBefore != CampaignStatus.ACTIVE) {
                    throw ApiException.conflict("INVALID_TRANSITION", "Only SCHEDULED or ACTIVE campaigns can be paused");
                }
                targetStatus = CampaignStatus.PAUSED;
                auditAction = "CAMPAIGN_PAUSE";
            }
            case "resume" -> {
                if (campaign.getStatus() != CampaignStatus.PAUSED) {
                    throw ApiException.conflict("INVALID_TRANSITION", "Only PAUSED campaigns can be resumed");
                }
                // FR-CAM-07 2b & BR-14: resuming PAUSED when now_UTC >= EndAt persists ENDED, never reopens ACTIVE
                if (!nowUtc.isBefore(campaign.getEndAt())) {
                    campaign.setStatus(CampaignStatus.ENDED);
                    campaign.setUpdatedAt(nowUtc);
                    campaignRepository.saveAndFlush(campaign);
                    auditService.recordSuccess(
                            principal.userId(),
                            "CAMPAIGN_END",
                            "CAMPAIGN",
                            campaignId,
                            reason,
                            "{\"fromStatus\":\"PAUSED\",\"toStatus\":\"ENDED\",\"trigger\":\"resume_after_end\"}"
                    );
                    throw new PersistedEndOnResumeException("Campaign end time has passed; status transitioned to ENDED and cannot resume");
                }
                targetStatus = campaign.getStartAt().isAfter(nowUtc) ? CampaignStatus.SCHEDULED : CampaignStatus.ACTIVE;
                auditAction = "CAMPAIGN_RESUME";
            }
            case "end" -> {
                if (effectiveBefore != CampaignStatus.SCHEDULED
                        && effectiveBefore != CampaignStatus.ACTIVE
                        && effectiveBefore != CampaignStatus.PAUSED) {
                    throw ApiException.conflict("INVALID_TRANSITION", "Only SCHEDULED, ACTIVE, or PAUSED campaigns can be ended");
                }
                targetStatus = CampaignStatus.ENDED;
                auditAction = "CAMPAIGN_END";
            }
            case "archive" -> {
                if (effectiveBefore != CampaignStatus.ENDED) {
                    throw ApiException.conflict("INVALID_TRANSITION", "Only ENDED campaigns can be archived");
                }
                targetStatus = CampaignStatus.ARCHIVED;
                auditAction = "CAMPAIGN_ARCHIVE";
            }
            default -> throw ApiException.validation("command", "Lifecycle command must be one of: publish, pause, resume, end, archive");
        }

        CampaignStatus previousStored = campaign.getStatus();
        campaign.setStatus(targetStatus);
        campaign.setUpdatedAt(nowUtc);
        campaignRepository.saveAndFlush(campaign);

        auditService.recordSuccess(
                principal.userId(),
                auditAction,
                "CAMPAIGN",
                campaignId,
                reason,
                "{\"fromStatus\":\"" + previousStored + "\",\"toStatus\":\"" + targetStatus + "\"}"
        );

        return toResponse(campaign);
    }

    @Transactional(readOnly = true)
    public CampaignDtos.CampaignStatsResponse getCampaignStats(UUID orgId, UUID campaignId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        long totalEntries = entryRepository.countByCampaignId(campaignId);
        long publishedEntries = entryRepository.countByCampaignIdAndStatus(campaignId, EntryStatus.PUBLISHED);
        long totalVotes = voteRepository.countTotalVotesForCampaign(campaignId);
        long uniqueVoters = voteRepository.countUniqueVotersForCampaign(campaignId);
        return new CampaignDtos.CampaignStatsResponse(
                campaignId,
                statusResolver.resolveEffectiveStatus(campaign),
                totalEntries,
                publishedEntries,
                totalVotes,
                uniqueVoters,
                clock.instant()
        );
    }

    public Campaign requireOrgCampaign(UUID orgId, UUID campaignId) {
        return campaignRepository.findByIdAndOrganizationId(campaignId, orgId)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found in this organization"));
    }

    public CampaignDtos.CampaignResponse toResponse(Campaign c) {
        return new CampaignDtos.CampaignResponse(
                c.getId(),
                c.getOrganizationId(),
                c.getTitle(),
                c.getSlug(),
                c.getDescription(),
                c.getStartAt(),
                c.getEndAt(),
                c.getStatus(),
                statusResolver.resolveEffectiveStatus(c),
                c.getResultVisibility(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
