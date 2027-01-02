package com.votenow.campaign;

import com.votenow.admin.AuditService;
import com.votenow.common.ApiException;
import com.votenow.config.AuthenticatedUser;
import com.votenow.voting.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * VoteNow White-Box Unit Test Template.
 * Targets: createCampaign(...) plus publish/resume command paths in executeLifecycleCommand(...).
 *
 * See docs/WHITEBOX-TESTING-GUIDE.md and
 * docs/WHITEBOX-TESTING-CAMPAIGN-SERVICE.md for CFGs and V(G) path mapping.
 *
 * Classification convention:
 *   [N] = Normal   (happy path / expected business behavior)
 *   [A] = Abnormal (invalid input, null, conflict, exception path)
 *   [B] = Boundary (exact edge values, e.g., endAt == startAt)
 */
// @ExtendWith(MockitoExtension.class) activates @Mock and strict stubbing
// without booting Spring or PostgreSQL so unit tests run in milliseconds.
@ExtendWith(MockitoExtension.class)
class CampaignLifecycleServiceTest {

    // Clock.fixed(...) freezes "now" at a deterministic UTC instant
    // so assertions on createdAt and updatedAt never flake.
    private static final Instant FIXED_NOW = Instant.parse("2026-12-28T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
    private static final UUID ORG_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID CAMPAIGN_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final AuthenticatedUser PRINCIPAL = new AuthenticatedUser(USER_ID, null, null, null);

    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private EntryRepository entryRepository;
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private CampaignStatusResolver statusResolver;
    @Mock
    private CategoryService categoryService;
    @Mock
    private EntryService entryService;
    @Mock
    private AuditService auditService;

    private CampaignLifecycleService service;

    // Constructing the service in @BeforeEach with FIXED_CLOCK avoids spying
    // Java's final FixedClock class and stays portable across JVM/Mockito versions.
    @BeforeEach
    void setUp() {
        service = new CampaignLifecycleService(
                campaignRepository,
                categoryRepository,
                entryRepository,
                voteRepository,
                statusResolver,
                categoryService,
                entryService,
                auditService,
                FIXED_CLOCK
        );
    }

    // Path 1 [N] Normal: request != null -> endAt > startAt -> slug unique -> resultVisibility != null
    @Test
    @DisplayName("[N] createCampaign - valid request with explicit visibility saves DRAFT campaign with fixed UTC clock")
    void createCampaign_validRequestWithExplicitVisibility_savesAndReturnsDraft() {
        var request = new CampaignDtos.CreateCampaignRequest(
                "Spring Awards 2026",
                "spring-awards-2026",
                "Annual community vote",
                "2026-12-29T00:00:00Z",
                "2026-12-31T23:59:59Z",
                ResultVisibility.AFTER_END
        );
        when(campaignRepository.existsByOrganizationIdAndSlug(ORG_ID, "spring-awards-2026"))
                .thenReturn(false);
        when(statusResolver.resolveEffectiveStatus(any(Campaign.class)))
                .thenReturn(CampaignStatus.DRAFT);

        CampaignDtos.CampaignResponse response = service.createCampaign(ORG_ID, request);

        ArgumentCaptor<Campaign> captor = ArgumentCaptor.forClass(Campaign.class);
        verify(campaignRepository).save(captor.capture());
        Campaign saved = captor.getValue();

        assertEquals(ORG_ID, saved.getOrganizationId());
        assertEquals(CampaignStatus.DRAFT, saved.getStatus());
        assertEquals(ResultVisibility.AFTER_END, saved.getResultVisibility());
        assertEquals(FIXED_NOW, saved.getCreatedAt());
        assertEquals(FIXED_NOW, saved.getUpdatedAt());
        assertEquals(CampaignStatus.DRAFT, response.effectiveStatus());
    }

    // Path 2 [N] Normal: request != null -> endAt > startAt -> slug unique -> resultVisibility == null (defaults to LIVE)
    @Test
    @DisplayName("[N] createCampaign - null resultVisibility defaults to ResultVisibility.LIVE")
    void createCampaign_validRequestWithNullVisibility_defaultsToLive() {
        var request = new CampaignDtos.CreateCampaignRequest(
                "Winter Poll",
                "winter-poll",
                null,
                "2026-12-29T00:00:00Z",
                "2026-12-30T00:00:00Z",
                null
        );
        when(campaignRepository.existsByOrganizationIdAndSlug(ORG_ID, "winter-poll"))
                .thenReturn(false);
        when(statusResolver.resolveEffectiveStatus(any(Campaign.class)))
                .thenReturn(CampaignStatus.DRAFT);

        CampaignDtos.CampaignResponse response = service.createCampaign(ORG_ID, request);

        assertEquals(ResultVisibility.LIVE, response.resultVisibility());
        verify(campaignRepository).save(any(Campaign.class));
    }

    // Path 3 [A] Abnormal: P1 (request == null) is TRUE -> 400 VALIDATION_ERROR
    @Test
    @DisplayName("[A] createCampaign - null request throws 400 VALIDATION_ERROR")
    void createCampaign_nullRequest_throwsBadRequest() {
        ApiException ex = assertThrows(ApiException.class,
                () -> service.createCampaign(ORG_ID, null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(campaignRepository);
    }

    // Path 4 [A] Abnormal: P3 (existsByOrganizationIdAndSlug) is TRUE -> 409 CAMPAIGN_SLUG_EXISTS
    @Test
    @DisplayName("[A] createCampaign - duplicate slug throws 409 CAMPAIGN_SLUG_EXISTS")
    void createCampaign_duplicateSlug_throwsConflict() {
        var request = new CampaignDtos.CreateCampaignRequest(
                "Duplicate Slug Campaign",
                "existing-slug",
                null,
                "2026-12-29T00:00:00Z",
                "2026-12-30T00:00:00Z",
                ResultVisibility.LIVE
        );
        when(campaignRepository.existsByOrganizationIdAndSlug(ORG_ID, "existing-slug"))
                .thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.createCampaign(ORG_ID, request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("CAMPAIGN_SLUG_EXISTS", ex.getCode());
        verify(campaignRepository, never()).save(any());
    }

    // Path 5 [B] Boundary: P2 (!endAt.isAfter(startAt)) is TRUE right on the equality boundary (endAt == startAt)
    @Test
    @DisplayName("[B] createCampaign - endAt equal to startAt throws 400 VALIDATION_ERROR on endAt")
    void createCampaign_endAtEqualsStartAt_throwsValidationError() {
        var request = new CampaignDtos.CreateCampaignRequest(
                "Boundary Time Campaign",
                "boundary-time",
                null,
                "2026-12-29T00:00:00Z",
                "2026-12-29T00:00:00Z",
                ResultVisibility.LIVE
        );

        ApiException ex = assertThrows(ApiException.class,
                () -> service.createCampaign(ORG_ID, request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        assertTrue(ex.getFieldErrors().containsKey("endAt"));
        verifyNoInteractions(campaignRepository);
    }

    // Publish CFG paths: stored DRAFT, endAt > now, at least one published entry,
    // and startAt > now select the scheduled/active result.
    @Test
    @DisplayName("[A] publish - non-DRAFT campaign is rejected without saving")
    void publish_nonDraftCampaign_throwsInvalidTransition() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.PAUSED, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("publish", null)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("INVALID_TRANSITION", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[B] publish - endAt equal to fixed now is rejected")
    void publish_endAtEqualsNow_throwsCampaignEndInPast() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW.minusSeconds(3600), FIXED_NOW);
        stubLifecycleLookup(campaign);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("publish", null)));

        assertEquals("CAMPAIGN_END_IN_PAST", ex.getCode());
        verify(entryRepository, never()).countByCampaignIdAndStatus(any(), any());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[A] publish - no published entry is rejected")
    void publish_withoutPublishedEntry_throwsNoPublishedEntries() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW.minusSeconds(3600), FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        when(entryRepository.countByCampaignIdAndStatus(CAMPAIGN_ID, EntryStatus.PUBLISHED)).thenReturn(0L);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("publish", null)));

        assertEquals("NO_PUBLISHED_ENTRIES", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[N] publish - valid future campaign becomes SCHEDULED")
    void publish_validCampaignBeforeStart_becomesScheduled() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);
        when(entryRepository.countByCampaignIdAndStatus(CAMPAIGN_ID, EntryStatus.PUBLISHED)).thenReturn(1L);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("publish", null));

        assertEquals(CampaignStatus.SCHEDULED, campaign.getStatus());
        assertEquals(CampaignStatus.SCHEDULED, response.storedStatus());
        assertEquals(FIXED_NOW, campaign.getUpdatedAt());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_PUBLISH", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"DRAFT\",\"toStatus\":\"SCHEDULED\"}");
    }

    @Test
    @DisplayName("[N] publish - valid campaign at startAt becomes ACTIVE")
    void publish_validCampaignAtStart_becomesActive() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW, FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        when(entryRepository.countByCampaignIdAndStatus(CAMPAIGN_ID, EntryStatus.PUBLISHED)).thenReturn(1L);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("publish", null));

        assertEquals(CampaignStatus.ACTIVE, campaign.getStatus());
        assertEquals(CampaignStatus.ACTIVE, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_PUBLISH", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"DRAFT\",\"toStatus\":\"ACTIVE\"}");
    }

    // Resume CFG paths: stored PAUSED guard, now >= endAt persisted-end exception,
    // and startAt comparison for SCHEDULED versus ACTIVE.
    @Test
    @DisplayName("[A] resume - non-PAUSED campaign is rejected without saving")
    void resume_nonPausedCampaign_throwsInvalidTransition() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.ACTIVE, FIXED_NOW.minusSeconds(3600), FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("resume", null)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("INVALID_TRANSITION", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[A] resume - after endAt persists ENDED, audits end, then throws")
    void resume_afterEndAt_persistsEndedAndThrows() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.PAUSED, FIXED_NOW.minusSeconds(7200), FIXED_NOW.minusSeconds(1));
        stubLifecycleLookup(campaign);

        CampaignLifecycleService.PersistedEndOnResumeException ex = assertThrows(
                CampaignLifecycleService.PersistedEndOnResumeException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("resume", null)));

        assertEquals("CAMPAIGN_ENDED", ex.getCode());
        assertEquals(CampaignStatus.ENDED, campaign.getStatus());
        assertEquals(FIXED_NOW, campaign.getUpdatedAt());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_END", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"PAUSED\",\"toStatus\":\"ENDED\",\"trigger\":\"resume_after_end\"}");
    }

    @Test
    @DisplayName("[B] resume - exactly at endAt persists ENDED, audits end, then throws")
    void resume_atEndAt_persistsEndedAndThrows() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.PAUSED, FIXED_NOW.minusSeconds(3600), FIXED_NOW);
        stubLifecycleLookup(campaign);

        assertThrows(CampaignLifecycleService.PersistedEndOnResumeException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("resume", null)));

        assertEquals(CampaignStatus.ENDED, campaign.getStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_END", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"PAUSED\",\"toStatus\":\"ENDED\",\"trigger\":\"resume_after_end\"}");
    }

    @Test
    @DisplayName("[N] resume - before startAt becomes SCHEDULED")
    void resume_beforeStart_becomesScheduled() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.PAUSED, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("resume", null));

        assertEquals(CampaignStatus.SCHEDULED, campaign.getStatus());
        assertEquals(CampaignStatus.SCHEDULED, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_RESUME", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"PAUSED\",\"toStatus\":\"SCHEDULED\"}");
    }

    @Test
    @DisplayName("[N] resume - at startAt becomes ACTIVE")
    void resume_atStart_becomesActive() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.PAUSED, FIXED_NOW, FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("resume", null));

        assertEquals(CampaignStatus.ACTIVE, campaign.getStatus());
        assertEquals(CampaignStatus.ACTIVE, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_RESUME", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"PAUSED\",\"toStatus\":\"ACTIVE\"}");
    }

    @Test
    @DisplayName("[A] lifecycle - null command request is rejected before campaign lookup")
    void lifecycle_nullRequest_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID, null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(campaignRepository, statusResolver, auditService);
    }

    @Test
    @DisplayName("[A] lifecycle - null command is rejected")
    void lifecycle_nullCommand_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest(null, null)));

        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(campaignRepository, statusResolver, auditService);
    }

    @Test
    @DisplayName("[B] lifecycle - blank command is rejected")
    void lifecycle_blankCommand_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("   ", null)));

        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(campaignRepository, statusResolver, auditService);
    }

    @Test
    @DisplayName("[A] lifecycle - unsupported command is rejected")
    void lifecycle_unsupportedCommand_throwsValidationError() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW, FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("restart", null)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[N] pause - scheduled campaign becomes PAUSED and records reason")
    void pause_scheduledCampaign_becomesPaused() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.SCHEDULED, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.SCHEDULED);
        String reason = "planned maintenance";

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("pause", reason));

        assertEquals(CampaignStatus.PAUSED, campaign.getStatus());
        assertEquals(CampaignStatus.PAUSED, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_PAUSE", "CAMPAIGN", CAMPAIGN_ID, reason,
                "{\"fromStatus\":\"SCHEDULED\",\"toStatus\":\"PAUSED\"}");
    }

    @Test
    @DisplayName("[B] pause - blank reason is treated as absent")
    void pause_blankReason_isIgnored() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.SCHEDULED, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.SCHEDULED);

        service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("pause", "   "));

        assertEquals(CampaignStatus.PAUSED, campaign.getStatus());
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_PAUSE", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"SCHEDULED\",\"toStatus\":\"PAUSED\"}");
    }

    @Test
    @DisplayName("[N] pause - active campaign becomes PAUSED")
    void pause_activeCampaign_becomesPaused() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.ACTIVE, FIXED_NOW.minusSeconds(3600), FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.ACTIVE);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("pause", null));

        assertEquals(CampaignStatus.PAUSED, campaign.getStatus());
        assertEquals(CampaignStatus.PAUSED, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_PAUSE", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"ACTIVE\",\"toStatus\":\"PAUSED\"}");
    }

    @Test
    @DisplayName("[A] pause - draft effective status is rejected")
    void pause_draftCampaign_throwsInvalidTransition() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW.plusSeconds(3600), FIXED_NOW.plusSeconds(7200));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.DRAFT);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("pause", null)));

        assertEquals("INVALID_TRANSITION", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[N] end - scheduled campaign becomes ENDED")
    void end_scheduledCampaign_becomesEnded() {
        assertEndAllowedFrom(CampaignStatus.SCHEDULED);
    }

    @Test
    @DisplayName("[N] end - active campaign becomes ENDED")
    void end_activeCampaign_becomesEnded() {
        assertEndAllowedFrom(CampaignStatus.ACTIVE);
    }

    @Test
    @DisplayName("[N] end - paused campaign becomes ENDED")
    void end_pausedCampaign_becomesEnded() {
        assertEndAllowedFrom(CampaignStatus.PAUSED);
    }

    @Test
    @DisplayName("[A] end - draft campaign is rejected")
    void end_draftCampaign_throwsInvalidTransition() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.DRAFT, FIXED_NOW, FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.DRAFT);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("end", null)));

        assertEquals("INVALID_TRANSITION", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[N] archive - ended campaign becomes ARCHIVED")
    void archive_endedCampaign_becomesArchived() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.ENDED, FIXED_NOW.minusSeconds(7200), FIXED_NOW.minusSeconds(3600));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.ENDED);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("archive", null));

        assertEquals(CampaignStatus.ARCHIVED, campaign.getStatus());
        assertEquals(CampaignStatus.ARCHIVED, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_ARCHIVE", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"ENDED\",\"toStatus\":\"ARCHIVED\"}");
    }

    @Test
    @DisplayName("[A] archive - non-ended campaign is rejected")
    void archive_activeCampaign_throwsInvalidTransition() {
        Campaign campaign = lifecycleCampaign(CampaignStatus.ACTIVE, FIXED_NOW.minusSeconds(3600), FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, CampaignStatus.ACTIVE);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                        new CampaignDtos.LifecycleCommandRequest("archive", null)));

        assertEquals("INVALID_TRANSITION", ex.getCode());
        verify(campaignRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    private void assertEndAllowedFrom(CampaignStatus effectiveStatus) {
        Campaign campaign = lifecycleCampaign(effectiveStatus, FIXED_NOW.minusSeconds(3600), FIXED_NOW.plusSeconds(3600));
        stubLifecycleLookup(campaign);
        stubEffectiveBefore(campaign, effectiveStatus);

        CampaignDtos.CampaignResponse response = service.executeLifecycleCommand(PRINCIPAL, ORG_ID, CAMPAIGN_ID,
                new CampaignDtos.LifecycleCommandRequest("end", null));

        assertEquals(CampaignStatus.ENDED, campaign.getStatus());
        assertEquals(CampaignStatus.ENDED, response.storedStatus());
        verify(campaignRepository).saveAndFlush(campaign);
        verify(auditService).recordSuccess(USER_ID, "CAMPAIGN_END", "CAMPAIGN", CAMPAIGN_ID, null,
                "{\"fromStatus\":\"" + effectiveStatus + "\",\"toStatus\":\"ENDED\"}");
    }

    private static Campaign lifecycleCampaign(CampaignStatus status, Instant startAt, Instant endAt) {
        Campaign campaign = new Campaign();
        campaign.setId(CAMPAIGN_ID);
        campaign.setOrganizationId(ORG_ID);
        campaign.setTitle("White-box campaign");
        campaign.setSlug("white-box-campaign");
        campaign.setStartAt(startAt);
        campaign.setEndAt(endAt);
        campaign.setStatus(status);
        campaign.setResultVisibility(ResultVisibility.LIVE);
        campaign.setCreatedAt(FIXED_NOW.minusSeconds(86400));
        campaign.setUpdatedAt(FIXED_NOW.minusSeconds(86400));
        return campaign;
    }

    private void stubLifecycleLookup(Campaign campaign) {
        when(campaignRepository.findByIdAndOrganizationId(CAMPAIGN_ID, ORG_ID))
                .thenReturn(Optional.of(campaign));
    }

    private void stubEffectiveBefore(Campaign campaign, CampaignStatus effectiveStatus) {
        when(statusResolver.resolveEffectiveStatus(
                campaign.getStatus(), campaign.getStartAt(), campaign.getEndAt(), FIXED_NOW
        )).thenReturn(effectiveStatus);
    }
}
