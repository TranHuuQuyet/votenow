package com.votenow.organization;

import com.votenow.admin.AuditService;
import com.votenow.auth.PlatformRole;
import com.votenow.auth.User;
import com.votenow.auth.UserRepository;
import com.votenow.auth.UserStatus;
import com.votenow.campaign.Campaign;
import com.votenow.campaign.CampaignRepository;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.CampaignStatusResolver;
import com.votenow.campaign.EntryRepository;
import com.votenow.campaign.EntryStatus;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

/**
 * White-Box Unit Tests for OrganizationService (VN-44).
 * Follows docs/WHITEBOX-TESTING-GUIDE.md and CampaignLifecycleServiceTest conventions:
 * - [N] = Normal   (happy path / expected business behavior)
 * - [A] = Abnormal (invalid input, null, forbidden access, missing record, conflict)
 * - [B] = Boundary (edge case, e.g., protecting the last active OWNER)
 *
 * Includes 15 core @Test cases (8 CFG Basis Paths for addMember + 7 key business/coverage cases).
 */
@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-30T08:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    private static final UUID ORG_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OWNER_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ORGANIZER_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID TARGET_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID OUTSIDER_ID = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");
    private static final UUID MISSING_USER_ID = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee");

    private static final AuthenticatedUser OWNER_PRINCIPAL =
            new AuthenticatedUser(OWNER_ID, UUID.randomUUID(), "owner@votenow.local", PlatformRole.USER);
    private static final AuthenticatedUser ORGANIZER_PRINCIPAL =
            new AuthenticatedUser(ORGANIZER_ID, UUID.randomUUID(), "organizer@votenow.local", PlatformRole.USER);
    private static final AuthenticatedUser OUTSIDER_PRINCIPAL =
            new AuthenticatedUser(OUTSIDER_ID, UUID.randomUUID(), "voter@votenow.local", PlatformRole.USER);

    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository memberRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private EntryRepository entryRepository;
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private CampaignStatusResolver statusResolver;
    @Mock
    private AuditService auditService;

    private OrganizationService service;

    @BeforeEach
    void setUp() {
        service = new OrganizationService(
                organizationRepository,
                memberRepository,
                userRepository,
                campaignRepository,
                entryRepository,
                voteRepository,
                statusResolver,
                auditService,
                FIXED_CLOCK
        );
    }

    private Organization org(UUID id, String name, String description, UUID createdBy) {
        Organization o = new Organization();
        o.setId(id);
        o.setName(name);
        o.setDescription(description);
        o.setCreatedBy(createdBy);
        o.setCreatedAt(FIXED_NOW);
        o.setUpdatedAt(FIXED_NOW);
        return o;
    }

    private OrganizationMember member(UUID orgId, UUID userId, OrgRole role) {
        OrganizationMember m = new OrganizationMember();
        m.setId(UUID.randomUUID());
        m.setOrganizationId(orgId);
        m.setUserId(userId);
        m.setRole(role);
        m.setCreatedAt(FIXED_NOW);
        m.setUpdatedAt(FIXED_NOW);
        return m;
    }

    private User user(UUID id, String email, String displayName, UserStatus status) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setDisplayName(displayName);
        u.setStatus(status);
        return u;
    }

    // =========================================================================
    // 1. createOrganization (FR-ORG-01, FR-ORG-02)
    // =========================================================================

    @Test
    @DisplayName("[N] createOrganization - valid request trims text, saves org and assigns creator as OWNER")
    void createOrganization_validRequest_savesOrgAndAssignsCreatorAsOwner() {
        // Given
        var request = new OrganizationDtos.CreateOrganizationRequest("  CLB Binh Chon SV  ", "  Mo ta CLB  ");

        // When
        OrganizationDtos.OrganizationResponse response = service.createOrganization(OWNER_PRINCIPAL, request);

        // Then
        ArgumentCaptor<Organization> orgCaptor = ArgumentCaptor.forClass(Organization.class);
        verify(organizationRepository).save(orgCaptor.capture());
        Organization savedOrg = orgCaptor.getValue();

        ArgumentCaptor<OrganizationMember> memberCaptor = ArgumentCaptor.forClass(OrganizationMember.class);
        verify(memberRepository).save(memberCaptor.capture());
        OrganizationMember savedMember = memberCaptor.getValue();

        assertEquals("CLB Binh Chon SV", savedOrg.getName());
        assertEquals("Mo ta CLB", savedOrg.getDescription());
        assertEquals(OWNER_ID, savedOrg.getCreatedBy());
        assertEquals(FIXED_NOW, savedOrg.getCreatedAt());
        assertEquals(OrgRole.OWNER, savedMember.getRole());
        assertEquals(OrgRole.OWNER, response.currentUserRole());
        assertEquals(1L, response.memberCount());
    }

    // =========================================================================
    // 2. getOrganization & listMembers (FR-ORG-05)
    // =========================================================================

    @Test
    @DisplayName("[A] getOrganization - non-member is denied with 403 ORG_ACCESS_DENIED")
    void getOrganization_nonMember_throwsOrgAccessDenied() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OUTSIDER_ID))
                .thenReturn(Optional.empty());

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.getOrganization(OUTSIDER_PRINCIPAL, ORG_ID));

        // Then
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("ORG_ACCESS_DENIED", ex.getCode());
        verifyNoInteractions(organizationRepository);
    }

    @Test
    @DisplayName("[N] listMembers - existing member receives active users and skips missing user records")
    void listMembers_existingMember_returnsUsersAndSkipsOrphanMembers() {
        // Given
        OrganizationMember m1 = member(ORG_ID, OWNER_ID, OrgRole.OWNER);
        OrganizationMember m2 = member(ORG_ID, MISSING_USER_ID, OrgRole.ORGANIZER);
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, ORGANIZER_ID))
                .thenReturn(Optional.of(member(ORG_ID, ORGANIZER_ID, OrgRole.ORGANIZER)));
        when(memberRepository.findByOrganizationIdOrderByCreatedAtAsc(ORG_ID)).thenReturn(List.of(m1, m2));
        when(userRepository.findAllById(List.of(OWNER_ID, MISSING_USER_ID)))
                .thenReturn(List.of(user(OWNER_ID, "owner@votenow.local", "Club Owner", UserStatus.ACTIVE)));

        // When
        List<OrganizationDtos.MemberResponse> result = service.listMembers(ORGANIZER_PRINCIPAL, ORG_ID);

        // Then
        assertEquals(1, result.size());
        assertEquals("owner@votenow.local", result.get(0).email());
        assertEquals(OrgRole.OWNER, result.get(0).role());
    }

    // =========================================================================
    // 3. updateOrganization (FR-ORG-03)
    // =========================================================================

    @Test
    @DisplayName("[N] updateOrganization - OWNER updates trimmed name, description and updatedAt")
    void updateOrganization_ownerUpdatesValidDetails_savesAndReturnsUpdated() {
        // Given
        Organization existing = org(ORG_ID, "Old Name", "Old Desc", OWNER_ID);
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(organizationRepository.findById(ORG_ID)).thenReturn(Optional.of(existing));
        when(memberRepository.countByOrganizationId(ORG_ID)).thenReturn(2L);
        var request = new OrganizationDtos.UpdateOrganizationRequest("  CT Tech Club  ", "Mo ta moi");

        // When
        OrganizationDtos.OrganizationResponse response =
                service.updateOrganization(OWNER_PRINCIPAL, ORG_ID, request);

        // Then
        verify(organizationRepository).save(existing);
        assertEquals("CT Tech Club", response.name());
        assertEquals("Mo ta moi", response.description());
        assertEquals(OrgRole.OWNER, response.currentUserRole());
        assertEquals(FIXED_NOW, response.updatedAt());
    }

    // =========================================================================
    // 4. addMember — CFG Basis Paths (V(G) = 8 Paths)
    // =========================================================================

    // Path 1 [A]: P1 = No (caller is not OWNER) -> 403 OWNER_ROLE_REQUIRED
    @Test
    @DisplayName("[A] addMember [Path 1] - non-owner ORGANIZER is denied 403 OWNER_ROLE_REQUIRED")
    void addMember_nonOwnerOrganizer_throwsOwnerRoleRequired() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, ORGANIZER_ID))
                .thenReturn(Optional.of(member(ORG_ID, ORGANIZER_ID, OrgRole.ORGANIZER)));
        var request = new OrganizationDtos.AddMemberRequest(TARGET_ID, null, OrgRole.ORGANIZER);

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.addMember(ORGANIZER_PRINCIPAL, ORG_ID, request));

        // Then
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("OWNER_ROLE_REQUIRED", ex.getCode());
        verifyNoInteractions(userRepository, auditService);
    }

    // Path 2 [A]: P1 = Yes -> P2 = Yes (request == null || role == null) -> 400 VALIDATION_ERROR
    @Test
    @DisplayName("[A] addMember [Path 2] - null request or null role throws 400 VALIDATION_ERROR")
    void addMember_nullRequestOrNullRole_throwsValidationError() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));

        // When
        ApiException exNullReq = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID, null));
        ApiException exNullRole = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(TARGET_ID, null, null)));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, exNullReq.getStatus());
        assertEquals("VALIDATION_ERROR", exNullReq.getCode());
        assertEquals(HttpStatus.BAD_REQUEST, exNullRole.getStatus());
        assertTrue(exNullRole.getFieldErrors().containsKey("role"));
        verifyNoInteractions(userRepository, auditService);
    }

    // Path 3 [A]: P1 = Yes -> P2 = No -> P3 = No -> P4 = No (no userId and blank email) -> 400 VALIDATION_ERROR
    @Test
    @DisplayName("[A] addMember [Path 3] - missing userId and blank email throws 400 VALIDATION_ERROR")
    void addMember_missingUserIdAndBlankEmail_throwsValidationError() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));

        // When
        ApiException exNoEmail = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(null, null, OrgRole.ORGANIZER)));
        ApiException exBlankEmail = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(null, "   ", OrgRole.ORGANIZER)));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, exNoEmail.getStatus());
        assertTrue(exNoEmail.getFieldErrors().containsKey("userId"));
        assertEquals(HttpStatus.BAD_REQUEST, exBlankEmail.getStatus());
        assertEquals("VALIDATION_ERROR", exBlankEmail.getCode());
        verifyNoInteractions(userRepository, auditService);
    }

    // Path 4 [A]: P1 = Yes -> P2 = No -> P3/P4 -> P5 = No (user not found) -> 404 USER_NOT_FOUND
    @Test
    @DisplayName("[A] addMember [Path 4] - unknown userId or email throws 404 USER_NOT_FOUND")
    void addMember_unknownUserIdOrEmail_throwsUserNotFound() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(userRepository.findById(TARGET_ID)).thenReturn(Optional.empty());
        when(userRepository.findByEmail("missing@votenow.local")).thenReturn(Optional.empty());

        // When
        ApiException exById = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(TARGET_ID, null, OrgRole.ORGANIZER)));
        ApiException exByEmail = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(null, "missing@votenow.local", OrgRole.ORGANIZER)));

        // Then
        assertEquals(HttpStatus.NOT_FOUND, exById.getStatus());
        assertEquals("USER_NOT_FOUND", exById.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exByEmail.getStatus());
        assertEquals("USER_NOT_FOUND", exByEmail.getCode());
        verifyNoInteractions(auditService);
    }

    // Path 5 [A]: P1 = Yes -> P2 = No -> P3 = Yes -> P5 = Yes -> P6 = Yes (status != ACTIVE) -> 400 USER_NOT_ACTIVE
    @Test
    @DisplayName("[A] addMember [Path 5] - non-active target user throws 400 USER_NOT_ACTIVE")
    void addMember_inactiveUser_throwsUserNotActive() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(userRepository.findById(TARGET_ID))
                .thenReturn(Optional.of(user(TARGET_ID, "pending@votenow.local", "Pending", UserStatus.PENDING_VERIFICATION)));

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(TARGET_ID, null, OrgRole.ORGANIZER)));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("USER_NOT_ACTIVE", ex.getCode());
        verify(memberRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    // Path 6 [A]: P1 = Yes -> P2 = No -> P3 = Yes -> P5 = Yes -> P6 = No -> P7 = Yes (already member) -> 409 MEMBER_ALREADY_EXISTS
    @Test
    @DisplayName("[A] addMember [Path 6] - existing member throws 409 MEMBER_ALREADY_EXISTS")
    void addMember_alreadyMember_throwsMemberAlreadyExists() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(userRepository.findById(TARGET_ID))
                .thenReturn(Optional.of(user(TARGET_ID, "member@votenow.local", "Member", UserStatus.ACTIVE)));
        when(memberRepository.existsByOrganizationIdAndUserId(ORG_ID, TARGET_ID)).thenReturn(true);

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.addMember(OWNER_PRINCIPAL, ORG_ID,
                        new OrganizationDtos.AddMemberRequest(TARGET_ID, null, OrgRole.ORGANIZER)));

        // Then
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("MEMBER_ALREADY_EXISTS", ex.getCode());
        verify(memberRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    // Path 7 [N]: P1 = Yes -> P2 = No -> P3 = Yes (userId) -> P5 = Yes -> P6 = No -> P7 = No -> Save & Audit
    @Test
    @DisplayName("[N] addMember [Path 7] - OWNER adds ACTIVE user by userId and records audit log")
    void addMember_ownerAddsActiveUserByUserId_savesMemberAndAuditLog() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(userRepository.findById(TARGET_ID))
                .thenReturn(Optional.of(user(TARGET_ID, "voter@votenow.local", "Demo Voter", UserStatus.ACTIVE)));
        when(memberRepository.existsByOrganizationIdAndUserId(ORG_ID, TARGET_ID)).thenReturn(false);

        // When
        OrganizationDtos.MemberResponse response = service.addMember(OWNER_PRINCIPAL, ORG_ID,
                new OrganizationDtos.AddMemberRequest(TARGET_ID, null, OrgRole.ORGANIZER));

        // Then
        ArgumentCaptor<OrganizationMember> captor = ArgumentCaptor.forClass(OrganizationMember.class);
        verify(memberRepository).save(captor.capture());
        OrganizationMember saved = captor.getValue();

        assertEquals(ORG_ID, saved.getOrganizationId());
        assertEquals(TARGET_ID, saved.getUserId());
        assertEquals(OrgRole.ORGANIZER, saved.getRole());
        verify(auditService).recordSuccess(
                eq(OWNER_ID), eq("MEMBER_ADD"), eq("ORGANIZATION_MEMBER"),
                eq(saved.getId()), isNull(), anyString()
        );
        assertEquals("voter@votenow.local", response.email());
        assertEquals(OrgRole.ORGANIZER, response.role());
    }

    // Path 8 [N]: P1 = Yes -> P2 = No -> P3 = No -> P4 = Yes (email) -> P5 = Yes -> P6 = No -> P7 = No -> Save & Audit
    @Test
    @DisplayName("[N] addMember [Path 8] - OWNER adds ACTIVE user by email with lowercase/trim normalization")
    void addMember_ownerAddsActiveUserByEmail_normalizesEmailAndSavesMember() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(userRepository.findByEmail("voter@votenow.local"))
                .thenReturn(Optional.of(user(TARGET_ID, "voter@votenow.local", "Demo Voter", UserStatus.ACTIVE)));
        when(memberRepository.existsByOrganizationIdAndUserId(ORG_ID, TARGET_ID)).thenReturn(false);

        // When
        OrganizationDtos.MemberResponse response = service.addMember(OWNER_PRINCIPAL, ORG_ID,
                new OrganizationDtos.AddMemberRequest(null, "  VOTER@VoteNow.Local  ", OrgRole.OWNER));

        // Then
        verify(userRepository).findByEmail("voter@votenow.local");
        verify(memberRepository).save(any(OrganizationMember.class));
        verify(auditService).recordSuccess(
                eq(OWNER_ID), eq("MEMBER_ADD"), eq("ORGANIZATION_MEMBER"),
                any(UUID.class), isNull(), anyString()
        );
        assertEquals(TARGET_ID, response.userId());
        assertEquals(OrgRole.OWNER, response.role());
    }

    // =========================================================================
    // 5. updateMemberRole & removeMember (FR-ORG-04, BR-11)
    // =========================================================================

    @Test
    @DisplayName("[N] updateMemberRole - OWNER demotes second OWNER when >= 2 active OWNERs remain")
    void updateMemberRole_ownerDemotesSecondActiveOwner_updatesRole() {
        // Given
        OrganizationMember targetMember = member(ORG_ID, TARGET_ID, OrgRole.OWNER);
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, TARGET_ID))
                .thenReturn(Optional.of(targetMember));
        when(memberRepository.countActiveOwners(ORG_ID, UserStatus.ACTIVE)).thenReturn(2L);
        when(userRepository.findById(TARGET_ID))
                .thenReturn(Optional.of(user(TARGET_ID, "second@votenow.local", "Second Owner", UserStatus.ACTIVE)));

        // When
        OrganizationDtos.MemberResponse response = service.updateMemberRole(
                OWNER_PRINCIPAL, ORG_ID, TARGET_ID,
                new OrganizationDtos.UpdateMemberRoleRequest(OrgRole.ORGANIZER));

        // Then
        verify(memberRepository).save(targetMember);
        verify(auditService).recordSuccess(
                eq(OWNER_ID), eq("MEMBER_ROLE_CHANGE"), eq("ORGANIZATION_MEMBER"),
                eq(targetMember.getId()), isNull(), anyString()
        );
        assertEquals(OrgRole.ORGANIZER, response.role());
    }

    @Test
    @DisplayName("[B] removeMember - removing last active OWNER (boundary = 1) throws 409 LAST_OWNER_PROTECTED")
    void removeMember_removeLastActiveOwner_throwsLastOwnerProtected() {
        // Given
        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, OWNER_ID))
                .thenReturn(Optional.of(member(ORG_ID, OWNER_ID, OrgRole.OWNER)));
        when(memberRepository.countActiveOwners(ORG_ID, UserStatus.ACTIVE)).thenReturn(1L);
        when(userRepository.findById(OWNER_ID))
                .thenReturn(Optional.of(user(OWNER_ID, "owner@votenow.local", "Club Owner", UserStatus.ACTIVE)));

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.removeMember(OWNER_PRINCIPAL, ORG_ID, OWNER_ID));

        // Then
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("LAST_OWNER_PROTECTED", ex.getCode());
        verify(memberRepository, never()).delete(any());
        verifyNoInteractions(auditService);
    }

    // =========================================================================
    // 6. getOrganizationStats (FR-ORG-05)
    // =========================================================================

    @Test
    @DisplayName("[N] getOrganizationStats - aggregates total/active campaigns, entries and votes")
    void getOrganizationStats_existingMember_aggregatesCampaignsEntriesAndVotes() {
        // Given
        Campaign activeCampaign = new Campaign();
        activeCampaign.setId(UUID.randomUUID());
        Campaign draftCampaign = new Campaign();
        draftCampaign.setId(UUID.randomUUID());

        when(memberRepository.findByOrganizationIdAndUserId(ORG_ID, ORGANIZER_ID))
                .thenReturn(Optional.of(member(ORG_ID, ORGANIZER_ID, OrgRole.ORGANIZER)));
        when(campaignRepository.findByOrganizationIdOrderByCreatedAtDesc(ORG_ID))
                .thenReturn(List.of(activeCampaign, draftCampaign));
        when(statusResolver.resolveEffectiveStatus(activeCampaign)).thenReturn(CampaignStatus.ACTIVE);
        when(statusResolver.resolveEffectiveStatus(draftCampaign)).thenReturn(CampaignStatus.DRAFT);
        when(entryRepository.countByCampaignId(activeCampaign.getId())).thenReturn(4L);
        when(entryRepository.countByCampaignId(draftCampaign.getId())).thenReturn(1L);
        when(entryRepository.countByCampaignIdAndStatus(activeCampaign.getId(), EntryStatus.PUBLISHED)).thenReturn(3L);
        when(entryRepository.countByCampaignIdAndStatus(draftCampaign.getId(), EntryStatus.PUBLISHED)).thenReturn(0L);
        when(voteRepository.countTotalVotesForOrganization(ORG_ID)).thenReturn(12L);

        // When
        OrganizationDtos.OrganizationStatsResponse stats =
                service.getOrganizationStats(ORGANIZER_PRINCIPAL, ORG_ID);

        // Then
        assertEquals(ORG_ID, stats.organizationId());
        assertEquals(2L, stats.totalCampaigns());
        assertEquals(1L, stats.activeCampaigns());
        assertEquals(5L, stats.totalEntries());
        assertEquals(3L, stats.publishedEntries());
        assertEquals(12L, stats.totalVotes());
        assertEquals(FIXED_NOW, stats.computedAtUtc());
    }
}
