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
import com.votenow.campaign.ResultVisibility;
import com.votenow.common.ApiException;
import com.votenow.common.ValidationUtils;
import com.votenow.config.AuthenticatedUser;
import com.votenow.organization.OrganizationMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    private final CampaignRepository campaignRepository;
    private final CategoryRepository categoryRepository;
    private final EntryRepository entryRepository;
    private final VoteRepository voteRepository;
    private final OrganizationMemberRepository memberRepository;
    private final CampaignStatusResolver statusResolver;
    private final Clock clock;

    public LeaderboardService(
            CampaignRepository campaignRepository,
            CategoryRepository categoryRepository,
            EntryRepository entryRepository,
            VoteRepository voteRepository,
            OrganizationMemberRepository memberRepository,
            CampaignStatusResolver statusResolver,
            Clock clock
    ) {
        this.campaignRepository = campaignRepository;
        this.categoryRepository = categoryRepository;
        this.entryRepository = entryRepository;
        this.voteRepository = voteRepository;
        this.memberRepository = memberRepository;
        this.statusResolver = statusResolver;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public VotingDtos.LeaderboardResponse getPublicLeaderboard(
            UUID campaignId,
            UUID categoryId,
            int page,
            int size,
            AuthenticatedUser principal
    ) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .filter(c -> c.getStatus() != CampaignStatus.DRAFT)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found"));

        boolean isOrgMember = principal != null
                && memberRepository.existsByOrganizationIdAndUserId(campaign.getOrganizationId(), principal.userId());

        return buildLeaderboard(campaign, categoryId, page, size, isOrgMember);
    }

    @Transactional(readOnly = true)
    public VotingDtos.LeaderboardResponse getInternalLeaderboard(
            Campaign campaign,
            UUID categoryId,
            int page,
            int size
    ) {
        return buildLeaderboard(campaign, categoryId, page, size, true);
    }

    private VotingDtos.LeaderboardResponse buildLeaderboard(
            Campaign campaign,
            UUID categoryId,
            int page,
            int size,
            boolean internalAccess
    ) {
        ValidationUtils.validatePagination(page, size);

        if (categoryId != null && categoryRepository.findByIdAndCampaignId(categoryId, campaign.getId()).isEmpty()) {
            throw ApiException.validation("categoryId", "Category does not belong to this campaign");
        }

        Instant snapshotAtUtc = clock.instant();
        CampaignStatus effective = statusResolver.resolveEffectiveStatus(
                campaign.getStatus(), campaign.getStartAt(), campaign.getEndAt(), snapshotAtUtc
        );

        if (!internalAccess) {
            if (campaign.getResultVisibility() == ResultVisibility.HIDDEN) {
                throw ApiException.forbidden("RESULTS_HIDDEN", "Results are hidden for this campaign");
            }
            if (campaign.getResultVisibility() == ResultVisibility.AFTER_END
                    && effective != CampaignStatus.ENDED
                    && effective != CampaignStatus.ARCHIVED) {
                throw ApiException.forbidden("RESULTS_AFTER_END_ONLY", "Results will be visible after the campaign ends");
            }
        }

        Map<UUID, Long> voteCounts = new HashMap<>();
        for (Object[] row : voteRepository.countVotesByEntryForCampaign(campaign.getId())) {
            voteCounts.put((UUID) row[0], ((Number) row[1]).longValue());
        }

        Map<UUID, String> categoryNames = categoryRepository
                .findByCampaignIdOrderByDisplayOrderAscNameAsc(campaign.getId())
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        // BR-12 & BR-13: include Published entries plus any Unpublished entries that already received valid votes
        List<Entry> eligibleEntries = entryRepository.findByCampaignIdOrderByCreatedAtDesc(campaign.getId())
                .stream()
                .filter(e -> e.getStatus() == EntryStatus.PUBLISHED || voteCounts.getOrDefault(e.getId(), 0L) > 0)
                .filter(e -> categoryId == null || categoryId.equals(e.getCategoryId()))
                .sorted(Comparator
                        .comparingLong((Entry e) -> voteCounts.getOrDefault(e.getId(), 0L)).reversed()
                        .thenComparing(Entry::getTitle, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(e -> e.getId().toString()))
                .toList();

        // Standard competition ranking (shared ranks on ties, deterministic title/ID tie-break per FR-VOTE-07)
        List<VotingDtos.LeaderboardItem> ranked = new ArrayList<>(eligibleEntries.size());
        long previousVotes = -1L;
        int currentRank = 0;
        for (int i = 0; i < eligibleEntries.size(); i++) {
            Entry e = eligibleEntries.get(i);
            long count = voteCounts.getOrDefault(e.getId(), 0L);
            if (i == 0 || count != previousVotes) {
                currentRank = i + 1;
                previousVotes = count;
            }
            ranked.add(new VotingDtos.LeaderboardItem(
                    currentRank,
                    e.getId(),
                    e.getTitle(),
                    e.getSlug(),
                    e.getCategoryId(),
                    e.getCategoryId() != null ? categoryNames.get(e.getCategoryId()) : null,
                    count
            ));
        }

        int start = Math.min((page - 1) * size, ranked.size());
        int end = Math.min(start + size, ranked.size());
        int totalPages = ranked.isEmpty() ? 0 : (int) Math.ceil((double) ranked.size() / size);

        return new VotingDtos.LeaderboardResponse(
                campaign.getId(),
                effective,
                campaign.getResultVisibility(),
                snapshotAtUtc,
                ranked.subList(start, end),
                page,
                size,
                ranked.size(),
                totalPages
        );
    }
}
