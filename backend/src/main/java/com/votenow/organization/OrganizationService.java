package com.votenow.organization;

import com.votenow.admin.AuditService;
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
import com.votenow.common.ValidationUtils;
import com.votenow.config.AuthenticatedUser;
import com.votenow.voting.VoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final EntryRepository entryRepository;
    private final VoteRepository voteRepository;
    private final CampaignStatusResolver statusResolver;
    private final AuditService auditService;
    private final Clock clock;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            UserRepository userRepository,
            CampaignRepository campaignRepository,
            EntryRepository entryRepository,
            VoteRepository voteRepository,
            CampaignStatusResolver statusResolver,
            AuditService auditService,
            Clock clock
    ) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
        this.entryRepository = entryRepository;
        this.voteRepository = voteRepository;
        this.statusResolver = statusResolver;
        this.auditService = auditService;
        this.clock = clock;
    }

    public OrganizationMember requireMembership(UUID orgId, UUID userId) {
        return memberRepository.findByOrganizationIdAndUserId(orgId, userId)
                .orElseThrow(() -> ApiException.forbidden("ORG_ACCESS_DENIED", "You do not have access to this organization"));
    }

    public OrganizationMember requireOwner(UUID orgId, UUID userId) {
        OrganizationMember member = requireMembership(orgId, userId);
        if (member.getRole() != OrgRole.OWNER) {
            throw ApiException.forbidden("OWNER_ROLE_REQUIRED", "Only Organization Owners can perform this action");
        }
        return member;
    }

    @Transactional
    public OrganizationDtos.OrganizationResponse createOrganization(
            AuthenticatedUser principal,
            OrganizationDtos.CreateOrganizationRequest request
    ) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String name = ValidationUtils.validateRequiredText("name", request.name(), 2, 100);
        String description = ValidationUtils.validateOptionalText("description", request.description(), 1000);
        Instant now = clock.instant();

        Organization org = new Organization();
        org.setId(UUID.randomUUID());
        org.setName(name);
        org.setDescription(description);
        org.setCreatedBy(principal.userId());
        org.setCreatedAt(now);
        org.setUpdatedAt(now);
        organizationRepository.save(org);

        // FR-ORG-02: creator is atomically assigned OWNER in same transaction
        OrganizationMember ownerMember = new OrganizationMember();
        ownerMember.setId(UUID.randomUUID());
        ownerMember.setOrganizationId(org.getId());
        ownerMember.setUserId(principal.userId());
        ownerMember.setRole(OrgRole.OWNER);
        ownerMember.setCreatedAt(now);
        ownerMember.setUpdatedAt(now);
        memberRepository.save(ownerMember);

        return toResponse(org, OrgRole.OWNER, 1L);
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.OrganizationResponse> listMyOrganizations(AuthenticatedUser principal) {
        List<OrganizationMember> memberships = memberRepository.findByUserId(principal.userId());
        Map<UUID, Organization> orgs = organizationRepository.findAllById(
                memberships.stream().map(OrganizationMember::getOrganizationId).toList()
        ).stream().collect(Collectors.toMap(Organization::getId, Function.identity()));

        return memberships.stream()
                .filter(m -> orgs.containsKey(m.getOrganizationId()))
                .map(m -> {
                    Organization org = orgs.get(m.getOrganizationId());
                    long count = memberRepository.countByOrganizationId(org.getId());
                    return toResponse(org, m.getRole(), count);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.OrganizationResponse getOrganization(AuthenticatedUser principal, UUID orgId) {
        OrganizationMember membership = requireMembership(orgId, principal.userId());
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> ApiException.notFound("ORG_NOT_FOUND", "Organization not found"));
        long count = memberRepository.countByOrganizationId(orgId);
        return toResponse(org, membership.getRole(), count);
    }

    @Transactional
    public OrganizationDtos.OrganizationResponse updateOrganization(
            AuthenticatedUser principal,
            UUID orgId,
            OrganizationDtos.UpdateOrganizationRequest request
    ) {
        requireOwner(orgId, principal.userId());
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> ApiException.notFound("ORG_NOT_FOUND", "Organization not found"));

        String name = ValidationUtils.validateRequiredText("name", request.name(), 2, 100);
        String description = ValidationUtils.validateOptionalText("description", request.description(), 1000);
        org.setName(name);
        org.setDescription(description);
        org.setUpdatedAt(clock.instant());
        organizationRepository.save(org);

        long count = memberRepository.countByOrganizationId(orgId);
        return toResponse(org, OrgRole.OWNER, count);
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.MemberResponse> listMembers(AuthenticatedUser principal, UUID orgId) {
        requireMembership(orgId, principal.userId());
        List<OrganizationMember> members = memberRepository.findByOrganizationIdOrderByCreatedAtAsc(orgId);
        Map<UUID, User> users = userRepository.findAllById(
                members.stream().map(OrganizationMember::getUserId).toList()
        ).stream().collect(Collectors.toMap(User::getId, Function.identity()));

        return members.stream()
                .filter(m -> users.containsKey(m.getUserId()))
                .map(m -> {
                    User u = users.get(m.getUserId());
                    return new OrganizationDtos.MemberResponse(
                            u.getId(), u.getEmail(), u.getDisplayName(), m.getRole(), u.getStatus(), m.getCreatedAt()
                    );
                })
                .toList();
    }

    @Transactional
    public OrganizationDtos.MemberResponse addMember(
            AuthenticatedUser principal,
            UUID orgId,
            OrganizationDtos.AddMemberRequest request
    ) {
        requireOwner(orgId, principal.userId());
        if (request == null || request.role() == null) {
            throw ApiException.validation("role", "Role must be OWNER or ORGANIZER");
        }
        User target;
        if (request.userId() != null) {
            target = userRepository.findById(request.userId())
                    .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "Target user account does not exist"));
        } else if (request.email() != null && !request.email().trim().isEmpty()) {
            String normalizedEmail = ValidationUtils.normalizeAndValidateEmail(request.email());
            target = userRepository.findByEmail(normalizedEmail)
                    .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "Target user account does not exist"));
        } else {
            throw ApiException.validation("userId", "Either userId or email of an existing account is required");
        }

        if (target.getStatus() != UserStatus.ACTIVE) {
            throw ApiException.badRequest("USER_NOT_ACTIVE", "Only active verified accounts can be added to an organization");
        }
        if (memberRepository.existsByOrganizationIdAndUserId(orgId, target.getId())) {
            throw ApiException.conflict("MEMBER_ALREADY_EXISTS", "User is already a member of this organization");
        }

        Instant now = clock.instant();
        OrganizationMember member = new OrganizationMember();
        member.setId(UUID.randomUUID());
        member.setOrganizationId(orgId);
        member.setUserId(target.getId());
        member.setRole(request.role());
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        memberRepository.save(member);

        auditService.recordSuccess(
                principal.userId(),
                "MEMBER_ADD",
                "ORGANIZATION_MEMBER",
                member.getId(),
                null,
                "{\"organizationId\":\"" + orgId + "\",\"targetUserId\":\"" + target.getId() + "\",\"role\":\"" + request.role() + "\"}"
        );

        return new OrganizationDtos.MemberResponse(
                target.getId(), target.getEmail(), target.getDisplayName(), member.getRole(), target.getStatus(), member.getCreatedAt()
        );
    }

    @Transactional
    public OrganizationDtos.MemberResponse updateMemberRole(
            AuthenticatedUser principal,
            UUID orgId,
            UUID targetUserId,
            OrganizationDtos.UpdateMemberRoleRequest request
    ) {
        requireOwner(orgId, principal.userId());
        if (request == null || request.role() == null) {
            throw ApiException.validation("role", "Role must be OWNER or ORGANIZER");
        }
        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(orgId, targetUserId)
                .orElseThrow(() -> ApiException.notFound("MEMBER_NOT_FOUND", "Member not found in this organization"));

        OrgRole previousRole = member.getRole();
        if (previousRole == OrgRole.OWNER && request.role() != OrgRole.OWNER) {
            long activeOwners = memberRepository.countActiveOwners(orgId, UserStatus.ACTIVE);
            User targetUser = userRepository.findById(targetUserId).orElse(null);
            boolean targetIsActive = targetUser != null && targetUser.getStatus() == UserStatus.ACTIVE;
            if (targetIsActive && activeOwners <= 1) {
                throw ApiException.conflict("LAST_OWNER_PROTECTED", "Cannot demote the last active Owner of this organization");
            }
        }

        member.setRole(request.role());
        member.setUpdatedAt(clock.instant());
        memberRepository.save(member);

        auditService.recordSuccess(
                principal.userId(),
                "MEMBER_ROLE_CHANGE",
                "ORGANIZATION_MEMBER",
                member.getId(),
                null,
                "{\"organizationId\":\"" + orgId + "\",\"targetUserId\":\"" + targetUserId + "\",\"fromRole\":\"" + previousRole + "\",\"toRole\":\"" + request.role() + "\"}"
        );

        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
        return new OrganizationDtos.MemberResponse(
                target.getId(), target.getEmail(), target.getDisplayName(), member.getRole(), target.getStatus(), member.getCreatedAt()
        );
    }

    @Transactional
    public void removeMember(AuthenticatedUser principal, UUID orgId, UUID targetUserId) {
        requireOwner(orgId, principal.userId());
        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(orgId, targetUserId)
                .orElseThrow(() -> ApiException.notFound("MEMBER_NOT_FOUND", "Member not found in this organization"));

        if (member.getRole() == OrgRole.OWNER) {
            long activeOwners = memberRepository.countActiveOwners(orgId, UserStatus.ACTIVE);
            User targetUser = userRepository.findById(targetUserId).orElse(null);
            boolean targetIsActive = targetUser != null && targetUser.getStatus() == UserStatus.ACTIVE;
            if (targetIsActive && activeOwners <= 1) {
                throw ApiException.conflict("LAST_OWNER_PROTECTED", "Cannot remove the last active Owner of this organization");
            }
        }

        UUID memberId = member.getId();
        memberRepository.delete(member);

        auditService.recordSuccess(
                principal.userId(),
                "MEMBER_REMOVE",
                "ORGANIZATION_MEMBER",
                memberId,
                null,
                "{\"organizationId\":\"" + orgId + "\",\"targetUserId\":\"" + targetUserId + "\"}"
        );
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.OrganizationStatsResponse getOrganizationStats(AuthenticatedUser principal, UUID orgId) {
        requireMembership(orgId, principal.userId());
        List<Campaign> campaigns = campaignRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        long activeCampaigns = campaigns.stream()
                .filter(c -> statusResolver.resolveEffectiveStatus(c) == CampaignStatus.ACTIVE)
                .count();
        long totalEntries = 0;
        long publishedEntries = 0;
        for (Campaign c : campaigns) {
            totalEntries += entryRepository.countByCampaignId(c.getId());
            publishedEntries += entryRepository.countByCampaignIdAndStatus(c.getId(), EntryStatus.PUBLISHED);
        }
        long totalVotes = voteRepository.countTotalVotesForOrganization(orgId);
        return new OrganizationDtos.OrganizationStatsResponse(
                orgId,
                campaigns.size(),
                activeCampaigns,
                totalEntries,
                publishedEntries,
                totalVotes,
                clock.instant()
        );
    }

    private OrganizationDtos.OrganizationResponse toResponse(Organization org, OrgRole role, long memberCount) {
        return new OrganizationDtos.OrganizationResponse(
                org.getId(),
                org.getName(),
                org.getDescription(),
                org.getCreatedBy(),
                role,
                memberCount,
                org.getCreatedAt(),
                org.getUpdatedAt()
        );
    }
}
