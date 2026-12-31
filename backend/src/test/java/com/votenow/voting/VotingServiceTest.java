package com.votenow.voting;

import com.votenow.auth.PlatformRole;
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
import com.votenow.voting.VotingDtos.CastVoteRequest;
import com.votenow.voting.VotingDtos.VoteResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class VotingServiceTest {

    private static final UUID USER_ID = new UUID(0, 1);
    private static final UUID OTHER_USER_ID = new UUID(0, 2);
    private static final UUID ENTRY_ID = new UUID(0, 3);
    private static final UUID CAMPAIGN_ID = new UUID(0, 4);
    private static final UUID OTHER_CAMPAIGN_ID = new UUID(0, 5);
    private static final UUID SESSION_ID = new UUID(0, 6);

    private static final Instant START = Instant.parse("2026-12-30T09:00:00Z");
    private static final Instant NOW = Instant.parse("2026-12-30T10:00:00Z");
    private static final Instant END = Instant.parse("2026-12-30T11:00:00Z");
    private static final AuthenticatedUser PRINCIPAL = new AuthenticatedUser(
            USER_ID, SESSION_ID, "voter@example.test", PlatformRole.USER
    );
    private static final CastVoteRequest REQUEST =
            new CastVoteRequest(ENTRY_ID, USER_ID, CAMPAIGN_ID);

    @Mock private VoteRepository votes;
    @Mock private EntryRepository entries;
    @Mock private CampaignRepository campaigns;
    @Mock private UserRepository users;
    @Mock private RateLimiterService rateLimiter;
    private VotingService service;

    @BeforeEach
    void setUp() {
        useRealResolverAt(NOW);
    }

    private void useRealResolverAt(Instant instant) {
        Clock clock = Clock.fixed(instant, ZoneOffset.UTC);
        service = newService(clock, new CampaignStatusResolver(clock));
    }

    private VotingService newService(Clock clock, CampaignStatusResolver resolver) {
        return new VotingService(votes, entries, campaigns, users, resolver, rateLimiter, clock);
    }

    private void givenVoter(UserStatus status, Instant verifiedAt) {
        User voter = new User();
        voter.setId(USER_ID);
        voter.setStatus(status);
        voter.setEmailVerifiedAt(verifiedAt);
        when(users.findById(USER_ID)).thenReturn(Optional.of(voter));
    }

    private void givenEligibleVoter() {
        givenVoter(UserStatus.ACTIVE, START.minusSeconds(60));
    }

    private void givenEntry(EntryStatus status) {
        Entry entry = new Entry();
        entry.setId(ENTRY_ID);
        entry.setCampaignId(CAMPAIGN_ID);
        entry.setStatus(status);
        when(entries.findById(ENTRY_ID)).thenReturn(Optional.of(entry));
    }

    private void givenVotingContext(CampaignStatus storedStatus) {
        givenEligibleVoter();
        givenEntry(EntryStatus.PUBLISHED);
        Campaign campaign = new Campaign();
        campaign.setId(CAMPAIGN_ID);
        campaign.setStatus(storedStatus);
        campaign.setStartAt(START);
        campaign.setEndAt(END);
        when(campaigns.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
    }

    private ApiException assertRejected(CastVoteRequest request, HttpStatus status, String code) {
        ApiException error = assertThrows(ApiException.class, () -> service.castVote(PRINCIPAL, request));
        assertEquals(status, error.getStatus());
        assertEquals(code, error.getCode());
        return error;
    }

    private void assertInvalidEntryId(CastVoteRequest request) {
        ApiException error = assertRejected(request, BAD_REQUEST, "VALIDATION_ERROR");
        assertEquals("entryId is required", error.getFieldErrors().get("entryId"));
        verifyNoInteractions(rateLimiter, users, entries, campaigns, votes);
    }

    private void assertVoteSaved(VoteResponse response, Instant expectedTime) {
        ArgumentCaptor<Vote> captor = ArgumentCaptor.forClass(Vote.class);
        verify(votes).existsByUserIdAndEntryId(USER_ID, ENTRY_ID);
        verify(votes).saveAndFlush(captor.capture());
        verifyNoMoreInteractions(votes);

        Vote saved = captor.getValue();
        assertAll(
                () -> assertNotNull(saved.getId()),
                () -> assertEquals(USER_ID, saved.getUserId()),
                () -> assertEquals(ENTRY_ID, saved.getEntryId()),
                () -> assertEquals(expectedTime, saved.getCreatedAt()),
                () -> assertEquals(saved.getId(), response.voteId()),
                () -> assertEquals(CAMPAIGN_ID, response.campaignId()),
                () -> assertEquals(ENTRY_ID, response.entryId()),
                () -> assertEquals(expectedTime, response.votedAtUtc())
        );
    }

    @Test
    void bp00_atStart_savesVoteAndReturnsStoredValues() {
        useRealResolverAt(START);
        givenVotingContext(CampaignStatus.SCHEDULED);

        VoteResponse response = service.castVote(PRINCIPAL, REQUEST);

        assertVoteSaved(response, START);
    }

    @Test
    void bp01_nullRequest_rejectsBeforeRateLimit() {
        assertInvalidEntryId(null);
    }

    @Test
    void bp02_missingEntryId_rejectsBeforeRateLimit() {
        assertInvalidEntryId(new CastVoteRequest(null, USER_ID, CAMPAIGN_ID));
    }

    @Test
    void bp03_omittedUserId_savesVoteForSessionUser() {
        givenVotingContext(CampaignStatus.ACTIVE);
        CastVoteRequest request = new CastVoteRequest(ENTRY_ID, null, CAMPAIGN_ID);

        VoteResponse response = service.castVote(PRINCIPAL, request);

        assertVoteSaved(response, NOW);
    }

    @Test
    void bp04_differentUserId_rejectsBeforeRateLimit() {
        CastVoteRequest request = new CastVoteRequest(ENTRY_ID, OTHER_USER_ID, CAMPAIGN_ID);

        assertRejected(request, FORBIDDEN, "IDENTITY_MISMATCH");

        verifyNoInteractions(rateLimiter, users, entries, campaigns, votes);
    }

    @Test
    void bp05_rateLimited_preservesRetryAfterAndSkipsUserLookup() {
        ApiException limited = ApiException.tooManyRequests(
                "VOTE_RATE_LIMITED", "Too many voting requests", 15L);
        doThrow(limited).when(rateLimiter).checkAndRecordVoteRequest(USER_ID.toString());

        ApiException error = assertRejected(REQUEST, TOO_MANY_REQUESTS, "VOTE_RATE_LIMITED");

        assertEquals(Long.valueOf(15), error.getRetryAfterSeconds());
        verifyNoInteractions(users, entries, campaigns, votes);
    }

    @Test
    void bp06_missingSessionUser_rejectsBeforeEntryLookup() {
        when(users.findById(USER_ID)).thenReturn(Optional.empty());

        assertRejected(REQUEST, UNAUTHORIZED, "UNAUTHORIZED");

        verify(users).findById(USER_ID);
        verifyNoInteractions(entries, campaigns, votes);
    }

    @Test
    void bp07_suspendedVerifiedUser_cannotVote() {
        givenVoter(UserStatus.SUSPENDED, START);

        assertRejected(REQUEST, FORBIDDEN, "VOTER_NOT_ELIGIBLE");

        verifyNoInteractions(entries, campaigns, votes);
    }

    @Test
    void bp08_activeUserWithoutVerifiedEmail_cannotVote() {
        givenVoter(UserStatus.ACTIVE, null);

        assertRejected(REQUEST, FORBIDDEN, "VOTER_NOT_ELIGIBLE");

        verifyNoInteractions(entries, campaigns, votes);
    }

    @Test
    void bp09_missingEntry_rejectsBeforeCampaignLookup() {
        givenEligibleVoter();
        when(entries.findById(ENTRY_ID)).thenReturn(Optional.empty());

        assertRejected(REQUEST, NOT_FOUND, "ENTRY_NOT_FOUND");

        verify(entries).findById(ENTRY_ID);
        verifyNoInteractions(campaigns, votes);
    }

    @Test
    void bp10_omittedCampaignId_usesCampaignFromEntry() {
        givenVotingContext(CampaignStatus.ACTIVE);
        CastVoteRequest request = new CastVoteRequest(ENTRY_ID, USER_ID, null);

        VoteResponse response = service.castVote(PRINCIPAL, request);

        verify(campaigns).findById(CAMPAIGN_ID);
        assertVoteSaved(response, NOW);
    }

    @Test
    void bp11_mismatchedCampaign_rejectsBeforeCampaignLookup() {
        givenEligibleVoter();
        givenEntry(EntryStatus.PUBLISHED);
        CastVoteRequest request = new CastVoteRequest(ENTRY_ID, USER_ID, OTHER_CAMPAIGN_ID);

        assertRejected(request, BAD_REQUEST, "CAMPAIGN_ENTRY_MISMATCH");

        verifyNoInteractions(campaigns, votes);
    }

    @Test
    void bp12_draftEntry_rejectsBeforeCampaignLookup() {
        givenEligibleVoter();
        givenEntry(EntryStatus.DRAFT);

        assertRejected(REQUEST, CONFLICT, "ENTRY_NOT_PUBLISHED");

        verifyNoInteractions(campaigns, votes);
    }

    @Test
    void bp13_missingCampaignOfPublishedEntry_rejectsBeforeVoteLookup() {
        givenEligibleVoter();
        givenEntry(EntryStatus.PUBLISHED);
        when(campaigns.findById(CAMPAIGN_ID)).thenReturn(Optional.empty());

        assertRejected(REQUEST, NOT_FOUND, "CAMPAIGN_NOT_FOUND");

        verify(campaigns).findById(CAMPAIGN_ID);
        verifyNoInteractions(votes);
    }

    @ParameterizedTest(name = "BP-14: storedStatus={0}, nowUtc={1}")
    @CsvSource({
            "ACTIVE, 2026-12-30T11:00:00Z",
            "PAUSED, 2026-12-30T10:00:00Z"
    })
    void bp14_campaignNotEffectivelyActive_rejectsBeforeVoteLookup(
            CampaignStatus storedStatus, String nowUtc) {
        useRealResolverAt(Instant.parse(nowUtc));
        givenVotingContext(storedStatus);

        assertRejected(REQUEST, CONFLICT, "CAMPAIGN_NOT_OPEN");

        verifyNoInteractions(votes);
    }

    @Test
    void bp15_beforeStart_storedActiveCampaignStillRejectsVote() {
        useRealResolverAt(START.minusSeconds(1));
        givenVotingContext(CampaignStatus.ACTIVE);

        assertRejected(REQUEST, CONFLICT, "CAMPAIGN_NOT_OPEN");

        verifyNoInteractions(votes);
    }

    @Test
    void bp16_atEnd_timeGuardRejectsEvenIfResolverReportsActive() {
        Clock clock = Clock.fixed(END, ZoneOffset.UTC);
        CampaignStatusResolver resolver = mock(CampaignStatusResolver.class);
        when(resolver.resolveEffectiveStatus(CampaignStatus.ACTIVE, START, END, END))
                .thenReturn(CampaignStatus.ACTIVE);
        service = newService(clock, resolver);
        givenVotingContext(CampaignStatus.ACTIVE);

        assertRejected(REQUEST, CONFLICT, "CAMPAIGN_NOT_OPEN");

        verify(resolver).resolveEffectiveStatus(CampaignStatus.ACTIVE, START, END, END);
        verifyNoInteractions(votes);
    }

    @Test
    void bp17_existingVote_rejectsWithoutWriting() {
        givenVotingContext(CampaignStatus.ACTIVE);
        when(votes.existsByUserIdAndEntryId(USER_ID, ENTRY_ID)).thenReturn(true);

        assertRejected(REQUEST, CONFLICT, "VOTE_ALREADY_EXISTS");

        verify(votes).existsByUserIdAndEntryId(USER_ID, ENTRY_ID);
        verify(votes, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    void bp18_conflictDuringFlush_mapsToDuplicateAfterOneWriteAttempt() {
        givenVotingContext(CampaignStatus.ACTIVE);
        when(votes.existsByUserIdAndEntryId(USER_ID, ENTRY_ID)).thenReturn(false);
        when(votes.saveAndFlush(any(Vote.class)))
                .thenThrow(new DataIntegrityViolationException("uq_vote_user_entry"));

        assertRejected(REQUEST, CONFLICT, "VOTE_ALREADY_EXISTS");

        InOrder order = inOrder(votes);
        order.verify(votes).existsByUserIdAndEntryId(USER_ID, ENTRY_ID);
        order.verify(votes).saveAndFlush(any(Vote.class));
        verifyNoMoreInteractions(votes);
    }
}
