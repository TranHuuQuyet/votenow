package com.votenow.admin;

import com.votenow.auth.AuthSessionRepository;
import com.votenow.auth.PlatformRole;
import com.votenow.auth.User;
import com.votenow.auth.UserRepository;
import com.votenow.auth.UserStatus;
import com.votenow.campaign.Campaign;
import com.votenow.campaign.CampaignRepository;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.CampaignStatusResolver;
import com.votenow.campaign.ResultVisibility;
import com.votenow.common.ApiException;
import com.votenow.common.PageResponse;
import com.votenow.config.AuthenticatedUser;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationMemberRepository;
import com.votenow.organization.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * White-Box Unit Tests for {@link AdminService}.
 *
 * Classification convention:
 *   [N] = Normal   (happy path / expected business flow)
 *   [A] = Abnormal (invalid input, not found, conflict, exception path)
 *   [B] = Boundary (edge values such as blank query, min-length reason, exact count == 1, empty page)
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-30T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    private static final UUID ADMIN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SESSION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID TARGET_USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID ORG_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");

    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthSessionRepository sessionRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository memberRepository;
    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private CampaignStatusResolver statusResolver;
    @Mock
    private AuditService auditService;

    private AdminService adminService;
    private AuthenticatedUser adminActor;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(
                userRepository,
                sessionRepository,
                organizationRepository,
                memberRepository,
                campaignRepository,
                auditLogRepository,
                statusResolver,
                auditService,
                FIXED_CLOCK
        );
        adminActor = new AuthenticatedUser(ADMIN_ID, SESSION_ID, "admin@votenow.local", PlatformRole.ADMIN);
    }

    // -------------------------------------------------------------------------
    // listUsers
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("[N] listUsers - searches with non-empty keyword and status filter")
    void listUsers_withKeyword_returnsMatchingUsers() {
        User alice = buildUser(TARGET_USER_ID, "alice@votenow.local", "Alice", PlatformRole.USER, UserStatus.ACTIVE);
        when(userRepository.searchByPatternAndStatus("%alice%", UserStatus.ACTIVE, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(alice), PageRequest.of(0, 10), 1));

        PageResponse<AdminDtos.AdminUserSummary> res = adminService.listUsers("  Alice  ", UserStatus.ACTIVE, 1, 10);

        assertEquals(1, res.items().size());
        assertEquals("alice@votenow.local", res.items().get(0).email());
        assertEquals(1, res.totalItems());
        verify(userRepository).searchByPatternAndStatus("%alice%", UserStatus.ACTIVE, PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("[N] listUsers - searches with non-empty keyword and null status")
    void listUsers_withKeywordOnly_returnsMatchingUsers() {
        User alice = buildUser(TARGET_USER_ID, "alice@votenow.local", "Alice", PlatformRole.USER, UserStatus.ACTIVE);
        when(userRepository.searchByPattern("%alice%", PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(alice), PageRequest.of(0, 10), 1));

        PageResponse<AdminDtos.AdminUserSummary> res = adminService.listUsers("alice", null, 1, 10);

        assertEquals(1, res.items().size());
        verify(userRepository).searchByPattern("%alice%", PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("[N] listUsers - null keyword with status filter queries by status")
    void listUsers_nullQueryWithStatus_queriesByStatus() {
        User bob = buildUser(TARGET_USER_ID, "bob@votenow.local", "Bob", PlatformRole.USER, UserStatus.SUSPENDED);
        when(userRepository.findByStatusOrderByCreatedAtDesc(UserStatus.SUSPENDED, PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(bob), PageRequest.of(0, 20), 1));

        PageResponse<AdminDtos.AdminUserSummary> res = adminService.listUsers(null, UserStatus.SUSPENDED, 1, 20);

        assertEquals(1, res.items().size());
        assertEquals(UserStatus.SUSPENDED, res.items().get(0).status());
        verify(userRepository).findByStatusOrderByCreatedAtDesc(UserStatus.SUSPENDED, PageRequest.of(0, 20));
    }

    @Test
    @DisplayName("[B] listUsers - blank search query and null status returns all users ordered by createdAt")
    void listUsers_blankQueryAndNullStatus_returnsAllUsers() {
        User bob = buildUser(TARGET_USER_ID, "bob@votenow.local", "Bob", PlatformRole.USER, UserStatus.SUSPENDED);
        when(userRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(bob), PageRequest.of(0, 20), 1));

        PageResponse<AdminDtos.AdminUserSummary> res = adminService.listUsers("   ", null, 1, 20);

        assertEquals(1, res.items().size());
        assertEquals(UserStatus.SUSPENDED, res.items().get(0).status());
        verify(userRepository).findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20));
    }

    // -------------------------------------------------------------------------
    // updateUserStatus (Core White-Box CFG target)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("[N] updateUserStatus - suspends ACTIVE user, revokes sessions, and records FR-ADMIN-01 audit log")
    void updateUserStatus_suspendActiveUser_updatesStatusRevokesSessionsAndRecordsAuditLog() {
        User target = buildUser(TARGET_USER_ID, "user@votenow.local", "Normal User", PlatformRole.USER, UserStatus.ACTIVE);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(target));
        when(memberRepository.findOwnedOrganizationIdsByUserId(TARGET_USER_ID)).thenReturn(List.of(ORG_ID));
        when(memberRepository.countActiveOwners(ORG_ID, UserStatus.ACTIVE)).thenReturn(2L);

        var request = new AdminDtos.UpdateUserStatusRequest("suspended", "Violation of community voting policy");
        AdminDtos.UpdateUserStatusResponse response = adminService.updateUserStatus(adminActor, TARGET_USER_ID, request);

        assertTrue(response.changed());
        assertEquals(UserStatus.SUSPENDED, response.status());
        assertEquals(UserStatus.SUSPENDED, target.getStatus());
        assertEquals(FIXED_NOW, target.getUpdatedAt());

        verify(userRepository).saveAndFlush(target);
        verify(sessionRepository).revokeAllActiveByUserId(TARGET_USER_ID, FIXED_NOW);
        verify(auditService).recordSuccess(
                eq(ADMIN_ID),
                eq("USER_SUSPEND"),
                eq("USER"),
                eq(TARGET_USER_ID),
                eq("Violation of community voting policy"),
                eq("{\"fromStatus\":\"ACTIVE\",\"toStatus\":\"SUSPENDED\"}")
        );
    }

    @Test
    @DisplayName("[N] updateUserStatus - reactivates SUSPENDED user and records USER_REACTIVATE audit log without revoking sessions")
    void updateUserStatus_reactivateSuspendedUser_updatesStatusAndRecordsAuditLog() {
        User target = buildUser(TARGET_USER_ID, "user@votenow.local", "Suspended User", PlatformRole.USER, UserStatus.SUSPENDED);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(target));

        var request = new AdminDtos.UpdateUserStatusRequest("ACTIVE", "Appeal approved by platform admin");
        AdminDtos.UpdateUserStatusResponse response = adminService.updateUserStatus(adminActor, TARGET_USER_ID, request);

        assertTrue(response.changed());
        assertEquals(UserStatus.ACTIVE, response.status());
        assertEquals(UserStatus.ACTIVE, target.getStatus());

        verify(userRepository).saveAndFlush(target);
        verify(sessionRepository, never()).revokeAllActiveByUserId(any(), any());
        verify(auditService).recordSuccess(
                eq(ADMIN_ID),
                eq("USER_REACTIVATE"),
                eq("USER"),
                eq(TARGET_USER_ID),
                eq("Appeal approved by platform admin"),
                eq("{\"fromStatus\":\"SUSPENDED\",\"toStatus\":\"ACTIVE\"}")
        );
    }

    @Test
    @DisplayName("[N] updateUserStatus - suspends another ADMIN when at least 2 active admins exist")
    void updateUserStatus_suspendAdminWhenMultipleAdminsExist_succeeds() {
        User targetAdmin = buildUser(TARGET_USER_ID, "admin2@votenow.local", "Second Admin", PlatformRole.ADMIN, UserStatus.ACTIVE);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(targetAdmin));
        when(userRepository.countByPlatformRoleAndStatus(PlatformRole.ADMIN, UserStatus.ACTIVE)).thenReturn(2L);
        when(memberRepository.findOwnedOrganizationIdsByUserId(TARGET_USER_ID)).thenReturn(List.of());

        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "Role rotation completed");
        AdminDtos.UpdateUserStatusResponse response = adminService.updateUserStatus(adminActor, TARGET_USER_ID, request);

        assertTrue(response.changed());
        assertEquals(UserStatus.SUSPENDED, response.status());
        verify(sessionRepository).revokeAllActiveByUserId(TARGET_USER_ID, FIXED_NOW);
    }

    @Test
    @DisplayName("[N] updateUserStatus - same target status is a no-op without audit log")
    void updateUserStatus_alreadyInTargetStatus_returnsNoOpWithoutAuditLog() {
        User target = buildUser(TARGET_USER_ID, "user@votenow.local", "Active User", PlatformRole.USER, UserStatus.ACTIVE);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(target));

        var request = new AdminDtos.UpdateUserStatusRequest("ACTIVE", "Account already active check");
        AdminDtos.UpdateUserStatusResponse response = adminService.updateUserStatus(adminActor, TARGET_USER_ID, request);

        assertFalse(response.changed());
        assertEquals(UserStatus.ACTIVE, response.status());
        verify(userRepository, never()).saveAndFlush(any());
        verifyNoInteractions(sessionRepository, auditService);
    }

    @Test
    @DisplayName("[A] updateUserStatus - null request throws 400 VALIDATION_ERROR")
    void updateUserStatus_nullRequest_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(userRepository, auditService);
    }

    @Test
    @DisplayName("[A] updateUserStatus - invalid status string throws 400 VALIDATION_ERROR")
    void updateUserStatus_invalidStatus_throwsValidationError() {
        var request = new AdminDtos.UpdateUserStatusRequest("DELETED", "Valid reason length here");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(userRepository, auditService);
    }

    @Test
    @DisplayName("[B] updateUserStatus - reason shorter than 10 chars throws 400 VALIDATION_ERROR")
    void updateUserStatus_reasonTooShort_throwsValidationError() {
        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "123456789");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(userRepository, auditService);
    }

    @Test
    @DisplayName("[A] updateUserStatus - user not found throws 404 USER_NOT_FOUND")
    void updateUserStatus_userNotFound_throwsNotFound() {
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.empty());
        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "User does not exist test");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, request));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[A] updateUserStatus - self suspension throws 409 CANNOT_SUSPEND_SELF")
    void updateUserStatus_selfSuspension_throwsConflict() {
        User self = buildUser(ADMIN_ID, "admin@votenow.local", "Admin", PlatformRole.ADMIN, UserStatus.ACTIVE);
        when(userRepository.findById(ADMIN_ID)).thenReturn(Optional.of(self));
        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "Trying to suspend myself");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, ADMIN_ID, request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("CANNOT_SUSPEND_SELF", ex.getCode());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[B] updateUserStatus - suspending last active ADMIN (count == 1) throws 409 LAST_ADMIN_PROTECTED")
    void updateUserStatus_lastActiveAdmin_throwsConflict() {
        User targetAdmin = buildUser(TARGET_USER_ID, "admin2@votenow.local", "Last Admin", PlatformRole.ADMIN, UserStatus.ACTIVE);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(targetAdmin));
        when(userRepository.countByPlatformRoleAndStatus(PlatformRole.ADMIN, UserStatus.ACTIVE)).thenReturn(1L);

        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "Attempt to suspend last admin");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("LAST_ADMIN_PROTECTED", ex.getCode());
        verifyNoInteractions(auditService);
    }

    @Test
    @DisplayName("[B] updateUserStatus - suspending last active org owner (count == 1) throws 409 LAST_ORG_OWNER_PROTECTED")
    void updateUserStatus_lastOrgOwner_throwsConflict() {
        User target = buildUser(TARGET_USER_ID, "owner@votenow.local", "Org Owner", PlatformRole.USER, UserStatus.ACTIVE);
        when(userRepository.findById(TARGET_USER_ID)).thenReturn(Optional.of(target));
        when(memberRepository.findOwnedOrganizationIdsByUserId(TARGET_USER_ID)).thenReturn(List.of(ORG_ID));
        when(memberRepository.countActiveOwners(ORG_ID, UserStatus.ACTIVE)).thenReturn(1L);

        var request = new AdminDtos.UpdateUserStatusRequest("SUSPENDED", "Attempt to suspend sole owner");

        ApiException ex = assertThrows(ApiException.class,
                () -> adminService.updateUserStatus(adminActor, TARGET_USER_ID, request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("LAST_ORG_OWNER_PROTECTED", ex.getCode());
        verifyNoInteractions(auditService);
    }

    // -------------------------------------------------------------------------
    // listOrganizations & listCampaigns
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("[N] listOrganizations - returns paginated organization summaries with member counts")
    void listOrganizations_validQuery_returnsSummaries() {
        Organization org = new Organization();
        org.setId(ORG_ID);
        org.setName("VoteNow Org");
        org.setDescription("Main org");
        org.setCreatedBy(ADMIN_ID);
        org.setCreatedAt(FIXED_NOW);

        when(organizationRepository.searchOrganizations("VoteNow", PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(org), PageRequest.of(0, 10), 1));
        when(memberRepository.countByOrganizationId(ORG_ID)).thenReturn(5L);

        PageResponse<AdminDtos.AdminOrganizationSummary> res = adminService.listOrganizations("VoteNow", 1, 10);

        assertEquals(1, res.items().size());
        assertEquals("VoteNow Org", res.items().get(0).name());
        assertEquals(5L, res.items().get(0).memberCount());
    }

    @Test
    @DisplayName("[N] listCampaigns - filters by effective status and search query")
    void listCampaigns_withStatusAndQuery_filtersAndPaginates() {
        Organization org = new Organization();
        org.setId(ORG_ID);
        org.setName("Tech Club");

        Campaign c1 = buildCampaign(UUID.randomUUID(), ORG_ID, "Spring Election", "spring-election", CampaignStatus.ACTIVE);
        Campaign c2 = buildCampaign(UUID.randomUUID(), UUID.randomUUID(), "Winter Poll", "winter-poll", CampaignStatus.ENDED);

        when(campaignRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(c1, c2));
        when(organizationRepository.findAllById(any())).thenReturn(List.of(org));
        when(statusResolver.resolveEffectiveStatus(c1)).thenReturn(CampaignStatus.ACTIVE);
        when(statusResolver.resolveEffectiveStatus(c2)).thenReturn(CampaignStatus.ENDED);

        PageResponse<AdminDtos.AdminCampaignSummary> res = adminService.listCampaigns("spring", CampaignStatus.ACTIVE, 1, 10);

        assertEquals(1, res.items().size());
        assertEquals("Spring Election", res.items().get(0).title());
        assertEquals("Tech Club", res.items().get(0).organizationName());
    }

    // -------------------------------------------------------------------------
    // listAuditLogs (FR-ADMIN-01)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("[N] listAuditLogs - returns audit logs filtered by action and UTC date range")
    void listAuditLogs_validFilters_returnsAuditLogs() {
        AuditLog log = new AuditLog();
        log.setId(UUID.randomUUID());
        log.setActorUserId(ADMIN_ID);
        log.setAction("USER_SUSPEND");
        log.setTargetType("USER");
        log.setTargetId(TARGET_USER_ID);
        log.setOutcome("SUCCESS");
        log.setReason("Policy violation");
        log.setMetadataJson("{\"fromStatus\":\"ACTIVE\",\"toStatus\":\"SUSPENDED\"}");
        log.setCreatedAt(FIXED_NOW);

        PageRequest expectedPage = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(auditLogRepository.findAll(anyAuditSpec(), eq(expectedPage)))
                .thenReturn(new PageImpl<>(List.of(log), expectedPage, 1));

        PageResponse<AdminDtos.AuditLogResponse> res = adminService.listAuditLogs(
                "  USER_SUSPEND  ", ADMIN_ID, "2026-12-01T00:00:00Z", "2026-12-31T23:59:59Z", 1, 10
        );

        assertEquals(1, res.items().size());
        assertEquals("USER_SUSPEND", res.items().get(0).action());
        assertEquals("SUCCESS", res.items().get(0).outcome());
        verify(auditLogRepository).findAll(anyAuditSpec(), eq(expectedPage));
    }

    @Test
    @DisplayName("[A] listAuditLogs - from timestamp after to timestamp throws 400 VALIDATION_ERROR")
    void listAuditLogs_fromAfterTo_throwsValidationError() {
        ApiException ex = assertThrows(ApiException.class, () -> adminService.listAuditLogs(
                null, null, "2026-12-31T00:00:00Z", "2026-12-01T00:00:00Z", 1, 10
        ));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(auditLogRepository);
    }

    @Test
    @DisplayName("[B] listAuditLogs - blank action and null timestamps search without filters")
    void listAuditLogs_blankFilters_returnsAllLogs() {
        PageRequest expectedPage = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(auditLogRepository.findAll(anyAuditSpec(), eq(expectedPage)))
                .thenReturn(new PageImpl<>(List.of(), expectedPage, 0));

        PageResponse<AdminDtos.AuditLogResponse> res = adminService.listAuditLogs("   ", null, null, "", 1, 10);

        assertNotNull(res);
        assertTrue(res.items().isEmpty());
        verify(auditLogRepository).findAll(anyAuditSpec(), eq(expectedPage));
    }

    private static Specification<AuditLog> anyAuditSpec() {
        return any();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private User buildUser(UUID id, String email, String displayName, PlatformRole role, UserStatus status) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setDisplayName(displayName);
        u.setPasswordHash("hashed");
        u.setPlatformRole(role);
        u.setStatus(status);
        u.setEmailVerifiedAt(FIXED_NOW);
        u.setCreatedAt(FIXED_NOW);
        u.setUpdatedAt(FIXED_NOW);
        return u;
    }

    private Campaign buildCampaign(UUID id, UUID orgId, String title, String slug, CampaignStatus status) {
        Campaign c = new Campaign();
        c.setId(id);
        c.setOrganizationId(orgId);
        c.setTitle(title);
        c.setSlug(slug);
        c.setStatus(status);
        c.setResultVisibility(ResultVisibility.LIVE);
        c.setStartAt(FIXED_NOW);
        c.setEndAt(FIXED_NOW.plusSeconds(86400));
        c.setCreatedAt(FIXED_NOW);
        c.setUpdatedAt(FIXED_NOW);
        return c;
    }
}
