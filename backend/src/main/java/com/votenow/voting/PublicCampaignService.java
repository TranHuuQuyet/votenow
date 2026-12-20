package com.votenow.voting;

import com.votenow.campaign.Campaign;
import com.votenow.campaign.CampaignRepository;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.CampaignStatusResolver;
import com.votenow.campaign.Category;
import com.votenow.campaign.CategoryRepository;
import com.votenow.campaign.Entry;
import com.votenow.campaign.EntryRepository;
import com.votenow.campaign.EntryStatus;
import com.votenow.common.ApiException;
import com.votenow.common.PageResponse;
import com.votenow.common.ValidationUtils;
import com.votenow.config.AuthenticatedUser;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PublicCampaignService {

    private final CampaignRepository campaignRepository;
    private final OrganizationRepository organizationRepository;
    private final CategoryRepository categoryRepository;
    private final EntryRepository entryRepository;
    private final VoteRepository voteRepository;
    private final CampaignStatusResolver statusResolver;

    public PublicCampaignService(
            CampaignRepository campaignRepository,
            OrganizationRepository organizationRepository,
            CategoryRepository categoryRepository,
            EntryRepository entryRepository,
            VoteRepository voteRepository,
            CampaignStatusResolver statusResolver
    ) {
        this.campaignRepository = campaignRepository;
        this.organizationRepository = organizationRepository;
        this.categoryRepository = categoryRepository;
        this.entryRepository = entryRepository;
        this.voteRepository = voteRepository;
        this.statusResolver = statusResolver;
    }

    @Transactional(readOnly = true)
    public PageResponse<VotingDtos.PublicCampaignSummary> listPublicCampaigns(String q, CampaignStatus statusFilter, int page, int size) {
        ValidationUtils.validatePagination(page, size);
        String query = ValidationUtils.validateSearchQuery(q);

        List<Campaign> publicCampaigns = campaignRepository.findByStatusNotOrderByCreatedAtDesc(CampaignStatus.DRAFT);
        Map<UUID, Organization> orgMap = organizationRepository.findAllById(
                publicCampaigns.stream().map(Campaign::getOrganizationId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Organization::getId, Function.identity()));

        List<VotingDtos.PublicCampaignSummary> filtered = publicCampaigns.stream()
                .map(c -> {
                    CampaignStatus effective = statusResolver.resolveEffectiveStatus(c);
                    String orgName = orgMap.containsKey(c.getOrganizationId()) ? orgMap.get(c.getOrganizationId()).getName() : "";
                    return new VotingDtos.PublicCampaignSummary(
                            c.getId(), c.getOrganizationId(), orgName, c.getTitle(), c.getSlug(), c.getDescription(),
                            c.getStartAt(), c.getEndAt(), c.getStatus(), effective, c.getResultVisibility()
                    );
                })
                .filter(c -> statusFilter == null || c.effectiveStatus() == statusFilter)
                .filter(c -> query == null
                        || c.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))
                        || (c.description() != null && c.description().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                        || c.organizationName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                .toList();

        return paginate(filtered, page, size);
    }

    @Transactional(readOnly = true)
    public VotingDtos.PublicCampaignDetail getPublicCampaign(UUID campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .filter(c -> c.getStatus() != CampaignStatus.DRAFT)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found"));

        Organization org = organizationRepository.findById(campaign.getOrganizationId()).orElse(null);
        List<VotingDtos.PublicCategorySummary> categories = categoryRepository
                .findByCampaignIdOrderByDisplayOrderAscNameAsc(campaignId)
                .stream()
                .map(cat -> new VotingDtos.PublicCategorySummary(cat.getId(), cat.getName(), cat.getDescription(), cat.getDisplayOrder()))
                .toList();

        return new VotingDtos.PublicCampaignDetail(
                campaign.getId(),
                campaign.getOrganizationId(),
                org != null ? org.getName() : "",
                campaign.getTitle(),
                campaign.getSlug(),
                campaign.getDescription(),
                campaign.getStartAt(),
                campaign.getEndAt(),
                campaign.getStatus(),
                statusResolver.resolveEffectiveStatus(campaign),
                campaign.getResultVisibility(),
                categories
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<VotingDtos.PublicEntryResponse> listPublicEntries(
            UUID campaignId,
            UUID categoryId,
            String q,
            int page,
            int size,
            AuthenticatedUser principal
    ) {
        ValidationUtils.validatePagination(page, size);
        String query = ValidationUtils.validateSearchQuery(q);

        campaignRepository.findById(campaignId)
                .filter(c -> c.getStatus() != CampaignStatus.DRAFT)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found"));

        if (categoryId != null && categoryRepository.findByIdAndCampaignId(categoryId, campaignId).isEmpty()) {
            throw ApiException.validation("categoryId", "Category does not belong to this campaign");
        }

        Map<UUID, String> categoryNames = categoryRepository.findByCampaignIdOrderByDisplayOrderAscNameAsc(campaignId)
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        Set<UUID> votedEntryIds = principal == null
                ? Set.of()
                : new HashSet<>(voteRepository.findVotedEntryIdsByUserAndCampaign(principal.userId(), campaignId));

        List<VotingDtos.PublicEntryResponse> items = entryRepository
                .findByCampaignIdAndStatusOrderByTitleAscIdAsc(campaignId, EntryStatus.PUBLISHED)
                .stream()
                .filter(e -> categoryId == null || categoryId.equals(e.getCategoryId()))
                .filter(e -> query == null
                        || e.getTitle().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))
                        || (e.getDescription() != null && e.getDescription().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))))
                .map(e -> new VotingDtos.PublicEntryResponse(
                        e.getId(),
                        e.getCampaignId(),
                        e.getCategoryId(),
                        e.getCategoryId() != null ? categoryNames.get(e.getCategoryId()) : null,
                        e.getTitle(),
                        e.getSlug(),
                        e.getDescription(),
                        e.getMediaUrl(),
                        votedEntryIds.contains(e.getId()),
                        e.getCreatedAt()
                ))
                .toList();

        return paginate(items, page, size);
    }

    @Transactional(readOnly = true)
    public VotingDtos.PublicEntryResponse getPublicEntry(UUID campaignId, UUID entryId, AuthenticatedUser principal) {
        campaignRepository.findById(campaignId)
                .filter(c -> c.getStatus() != CampaignStatus.DRAFT)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found"));

        Entry entry = entryRepository.findByIdAndCampaignId(entryId, campaignId)
                .filter(e -> e.getStatus() == EntryStatus.PUBLISHED)
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found"));

        String categoryName = entry.getCategoryId() == null ? null :
                categoryRepository.findById(entry.getCategoryId()).map(Category::getName).orElse(null);
        boolean voted = principal != null && voteRepository.existsByUserIdAndEntryId(principal.userId(), entry.getId());

        return new VotingDtos.PublicEntryResponse(
                entry.getId(),
                entry.getCampaignId(),
                entry.getCategoryId(),
                categoryName,
                entry.getTitle(),
                entry.getSlug(),
                entry.getDescription(),
                entry.getMediaUrl(),
                voted,
                entry.getCreatedAt()
        );
    }

    private static <T> PageResponse<T> paginate(List<T> all, int page, int size) {
        int start = Math.min((page - 1) * size, all.size());
        int end = Math.min(start + size, all.size());
        return PageResponse.of(all.subList(start, end), page, size, all.size());
    }
}
