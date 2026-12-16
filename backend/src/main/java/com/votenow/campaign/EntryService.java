package com.votenow.campaign;

import com.votenow.common.ApiException;
import com.votenow.common.ValidationUtils;
import com.votenow.voting.VoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EntryService {

    private final EntryRepository entryRepository;
    private final CategoryRepository categoryRepository;
    private final CampaignRepository campaignRepository;
    private final VoteRepository voteRepository;
    private final Clock clock;

    public EntryService(
            EntryRepository entryRepository,
            CategoryRepository categoryRepository,
            CampaignRepository campaignRepository,
            VoteRepository voteRepository,
            Clock clock
    ) {
        this.entryRepository = entryRepository;
        this.categoryRepository = categoryRepository;
        this.campaignRepository = campaignRepository;
        this.voteRepository = voteRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<CampaignDtos.EntryResponse> listEntries(UUID orgId, UUID campaignId, UUID categoryId, EntryStatus status) {
        requireOrgCampaign(orgId, campaignId);
        return entryRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId)
                .stream()
                .filter(e -> categoryId == null || categoryId.equals(e.getCategoryId()))
                .filter(e -> status == null || e.getStatus() == status)
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CampaignDtos.EntryResponse createEntry(UUID orgId, UUID campaignId, CampaignDtos.EntryRequest request) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String title = ValidationUtils.validateRequiredText("title", request.title(), 3, 150);
        String slug = ValidationUtils.validateSlug(request.slug());
        String description = ValidationUtils.validateOptionalText("description", request.description(), 5000);
        String mediaUrl = ValidationUtils.validateOptionalHttpsUrl("mediaUrl", request.mediaUrl(), 2048);

        if (entryRepository.existsByCampaignIdAndSlug(campaignId, slug)) {
            throw ApiException.conflict("ENTRY_SLUG_EXISTS", "Entry slug already exists in this campaign");
        }
        validateCategoryBelongsToCampaign(campaignId, request.categoryId());

        Instant now = clock.instant();
        Entry entry = new Entry();
        entry.setId(UUID.randomUUID());
        entry.setCampaignId(campaignId);
        entry.setCategoryId(request.categoryId());
        entry.setTitle(title);
        entry.setSlug(slug);
        entry.setDescription(description);
        entry.setMediaUrl(mediaUrl);
        entry.setStatus(EntryStatus.DRAFT); // FR-CAM-04: defaults to DRAFT
        entry.setCreatedAt(now);
        entry.setUpdatedAt(now);
        entryRepository.save(entry);
        return toResponse(entry);
    }

    @Transactional
    public CampaignDtos.EntryResponse updateEntry(UUID orgId, UUID campaignId, UUID entryId, CampaignDtos.EntryRequest request) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        Entry entry = entryRepository.findByIdAndCampaignId(entryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found in this campaign"));

        if (request.title() != null) {
            entry.setTitle(ValidationUtils.validateRequiredText("title", request.title(), 3, 150));
        }
        if (request.slug() != null) {
            String slug = ValidationUtils.validateSlug(request.slug());
            if (entryRepository.existsByCampaignIdAndSlugAndIdNot(campaignId, slug, entryId)) {
                throw ApiException.conflict("ENTRY_SLUG_EXISTS", "Entry slug already exists in this campaign");
            }
            entry.setSlug(slug);
        }
        if (request.description() != null) {
            entry.setDescription(ValidationUtils.validateOptionalText("description", request.description(), 5000));
        }
        if (request.mediaUrl() != null) {
            entry.setMediaUrl(ValidationUtils.validateOptionalHttpsUrl("mediaUrl", request.mediaUrl(), 2048));
        }
        validateCategoryBelongsToCampaign(campaignId, request.categoryId());
        entry.setCategoryId(request.categoryId());
        entry.setUpdatedAt(clock.instant());
        entryRepository.save(entry);
        return toResponse(entry);
    }

    @Transactional
    public void deleteEntry(UUID orgId, UUID campaignId, UUID entryId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        Entry entry = entryRepository.findByIdAndCampaignId(entryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found in this campaign"));

        // FR-CAM-04 2c: prevent hard delete once entry has received votes
        if (voteRepository.existsByEntryId(entryId)) {
            throw ApiException.conflict("ENTRY_HAS_VOTES", "Entries with existing votes cannot be deleted; unpublish instead");
        }
        entryRepository.delete(entry);
    }

    @Transactional
    public CampaignDtos.EntryResponse publishEntry(UUID orgId, UUID campaignId, UUID entryId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        Entry entry = entryRepository.findByIdAndCampaignId(entryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found in this campaign"));

        if (entry.getTitle() == null || entry.getTitle().trim().length() < 3) {
            throw ApiException.badRequest("ENTRY_INCOMPLETE", "Entry must have a valid title before publishing");
        }
        entry.setStatus(EntryStatus.PUBLISHED);
        entry.setUpdatedAt(clock.instant());
        entryRepository.save(entry);
        return toResponse(entry);
    }

    @Transactional
    public CampaignDtos.EntryResponse unpublishEntry(UUID orgId, UUID campaignId, UUID entryId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        Entry entry = entryRepository.findByIdAndCampaignId(entryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found in this campaign"));

        // BR-13: unpublishing preserves all previously recorded votes
        entry.setStatus(EntryStatus.UNPUBLISHED);
        entry.setUpdatedAt(clock.instant());
        entryRepository.save(entry);
        return toResponse(entry);
    }

    public CampaignDtos.EntryResponse toResponse(Entry e) {
        return new CampaignDtos.EntryResponse(
                e.getId(), e.getCampaignId(), e.getCategoryId(), e.getTitle(), e.getSlug(),
                e.getDescription(), e.getMediaUrl(), e.getStatus(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private Campaign requireOrgCampaign(UUID orgId, UUID campaignId) {
        return campaignRepository.findByIdAndOrganizationId(campaignId, orgId)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found in this organization"));
    }

    private void ensureNotArchived(Campaign campaign) {
        if (campaign.getStatus() == CampaignStatus.ARCHIVED) {
            throw ApiException.conflict("CAMPAIGN_ARCHIVED", "Archived campaigns cannot be modified");
        }
    }

    private void validateCategoryBelongsToCampaign(UUID campaignId, UUID categoryId) {
        if (categoryId != null && categoryRepository.findByIdAndCampaignId(categoryId, campaignId).isEmpty()) {
            throw ApiException.validation("categoryId", "Category does not belong to this campaign");
        }
    }
}
