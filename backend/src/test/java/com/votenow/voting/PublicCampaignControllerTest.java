package com.votenow.voting;

import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.ResultVisibility;
import com.votenow.common.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for PublicCampaignController leaderboard sort validation (VN-39).
 */
@ExtendWith(MockitoExtension.class)
class PublicCampaignControllerTest {

    private static final UUID CAMPAIGN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Mock
    private PublicCampaignService publicCampaignService;
    @Mock
    private LeaderboardService leaderboardService;

    private PublicCampaignController controller;

    @BeforeEach
    void setUp() {
        controller = new PublicCampaignController(publicCampaignService, leaderboardService);
    }

    @Test
    @DisplayName("[A] getLeaderboard - rejects any sort query param with 400 VALIDATION_ERROR (VN-39)")
    void getLeaderboard_withSortParam_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> controller.getLeaderboard(CAMPAIGN_ID, null, 1, 20, "__invalid_field__", null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        assertTrue(ex.getFieldErrors().containsKey("sort"));
        verifyNoInteractions(leaderboardService);
    }

    @Test
    @DisplayName("[N] getLeaderboard - delegates to LeaderboardService when sort param is omitted")
    void getLeaderboard_withoutSortParam_returnsLeaderboardResponse() {
        VotingDtos.LeaderboardResponse expected = new VotingDtos.LeaderboardResponse(
                CAMPAIGN_ID, CampaignStatus.ACTIVE, ResultVisibility.LIVE, Instant.EPOCH, List.of(), 1, 20, 0L, 0
        );
        when(leaderboardService.getPublicLeaderboard(CAMPAIGN_ID, null, 1, 20, null))
                .thenReturn(expected);

        ResponseEntity<VotingDtos.LeaderboardResponse> response =
                controller.getLeaderboard(CAMPAIGN_ID, null, 1, 20, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(leaderboardService).getPublicLeaderboard(CAMPAIGN_ID, null, 1, 20, null);
    }
}
