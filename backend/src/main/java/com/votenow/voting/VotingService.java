package com.votenow.voting;

import com.votenow.auth.User;
import com.votenow.auth.UserRepository;
import com.votenow.auth.UserStatus;
import com.votenow.campaign.Campaign;
import com.votenow.campaign.CampaignRepository;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.CampaignStatusResolver;
import com.votenow.campaign.Entry;
import com.votenow.campaign.EntryRepository;
import com.votenow.campaign.EntryStatus;
import com.votenow.common.ApiException;
import com.votenow.common.RateLimiterService;
import com.votenow.config.AuthenticatedUser;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class VotingService {

    private final VoteRepository voteRepository;
    private final EntryRepository entryRepository;
    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final CampaignStatusResolver statusResolver;
    private final RateLimiterService rateLimiter;
    private final Clock clock;

    public VotingService(
            VoteRepository voteRepository,
            EntryRepository entryRepository,
            CampaignRepository campaignRepository,
            UserRepository userRepository,
            CampaignStatusResolver statusResolver,
            RateLimiterService rateLimiter,
            Clock clock
    ) {
        this.voteRepository = voteRepository;
        this.entryRepository = entryRepository;
        this.campaignRepository = campaignRepository;
        this.userRepository = userRepository;
        this.statusResolver = statusResolver;
        this.rateLimiter = rateLimiter;
        this.clock = clock;
    }

    @Transactional
    public VotingDtos.VoteResponse castVote(AuthenticatedUser principal, VotingDtos.CastVoteRequest request) {
        if (request == null || request.entryId() == null) {
            throw ApiException.validation("entryId", "entryId is required");
        }

        // FR-VOTE-01: reject spoofed userId; always use authenticated session identity
        if (request.userId() != null && !request.userId().equals(principal.userId())) {
            throw ApiException.forbidden("IDENTITY_MISMATCH", "Cannot cast a vote on behalf of another user");
        }

        rateLimiter.checkAndRecordVoteRequest(principal.userId().toString());

        User voter = userRepository.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("UNAUTHORIZED", "Account not found"));
        if (voter.getStatus() != UserStatus.ACTIVE || voter.getEmailVerifiedAt() == null) {
            throw ApiException.forbidden("VOTER_NOT_ELIGIBLE", "Only active, email-verified accounts may vote");
        }

        Entry entry = entryRepository.findById(request.entryId())
                .orElseThrow(() -> ApiException.notFound("ENTRY_NOT_FOUND", "Entry not found"));

        // FR-VOTE-02 / FR-VOTE-05: derive campaign from stored entry; reject mismatched client campaignId
        if (request.campaignId() != null && !request.campaignId().equals(entry.getCampaignId())) {
            throw ApiException.badRequest("CAMPAIGN_ENTRY_MISMATCH", "Entry does not belong to the specified campaign");
        }

        if (entry.getStatus() != EntryStatus.PUBLISHED) {
            throw ApiException.conflict("ENTRY_NOT_PUBLISHED", "Entry is not published and cannot receive votes");
        }

        Campaign campaign = campaignRepository.findById(entry.getCampaignId())
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found"));

        Instant nowUtc = clock.instant();
        CampaignStatus effectiveStatus = statusResolver.resolveEffectiveStatus(
                campaign.getStatus(), campaign.getStartAt(), campaign.getEndAt(), nowUtc
        );

        // BR-05: must be ACTIVE and StartAt <= now_UTC < EndAt
        if (effectiveStatus != CampaignStatus.ACTIVE
                || nowUtc.isBefore(campaign.getStartAt())
                || !nowUtc.isBefore(campaign.getEndAt())) {
            throw ApiException.conflict("CAMPAIGN_NOT_OPEN", "Campaign is not currently open for voting");
        }

        if (voteRepository.existsByUserIdAndEntryId(principal.userId(), entry.getId())) {
            throw ApiException.conflict("VOTE_ALREADY_EXISTS", "You have already voted for this entry");
        }

        Vote vote = new Vote();
        vote.setId(UUID.randomUUID());
        vote.setUserId(principal.userId());
        vote.setEntryId(entry.getId());
        vote.setCreatedAt(nowUtc);

        try {
            voteRepository.saveAndFlush(vote);
        } catch (DataIntegrityViolationException ex) {
            // BR-09 / FR-VOTE-08: DB UNIQUE (user_id, entry_id) is final concurrency guard
            throw ApiException.conflict("VOTE_ALREADY_EXISTS", "You have already voted for this entry");
        }

        return new VotingDtos.VoteResponse(vote.getId(), entry.getCampaignId(), entry.getId(), vote.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<VotingDtos.VoteResponse> listMyVotes(AuthenticatedUser principal, UUID campaignId) {
        return voteRepository.findUserVotesWithCampaign(principal.userId(), campaignId)
                .stream()
                .map(row -> {
                    Vote vote = (Vote) row[0];
                    UUID cid = (UUID) row[1];
                    return new VotingDtos.VoteResponse(vote.getId(), cid, vote.getEntryId(), vote.getCreatedAt());
                })
                .toList();
    }
}
