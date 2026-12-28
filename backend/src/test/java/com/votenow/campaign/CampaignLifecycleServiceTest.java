package com.votenow.campaign;

import com.votenow.admin.AuditService;
import com.votenow.common.ApiException;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * VoteNow White-Box Unit Test Template.
 * Target: CampaignLifecycleService.createCampaign(...)
 *
 * See docs/WHITEBOX-TESTING-GUIDE.md for the Mermaid CFG diagram
 * and V(G) = P + 1 = 5 independent paths matching the 5 test cases below.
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
}
