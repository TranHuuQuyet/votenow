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
import com.votenow.common.ApiException;
import com.votenow.common.PageResponse;
import com.votenow.common.ValidationUtils;
import com.votenow.config.AuthenticatedUser;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationMemberRepository;
import com.votenow.organization.OrganizationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AuthSessionRepository sessionRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final CampaignRepository campaignRepository;
    private final AuditLogRepository auditLogRepository;
    private final CampaignStatusResolver statusResolver;
    private final AuditService auditService;
    private final Clock clock;

    public AdminService(
            UserRepository userRepository,
            AuthSessionRepository sessionRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            CampaignRepository campaignRepository,
            AuditLogRepository auditLogRepository,
            CampaignStatusResolver statusResolver,
            AuditService auditService,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.campaignRepository = campaignRepository;
        this.auditLogRepository = auditLogRepository;
        this.statusResolver = statusResolver;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminDtos.AdminUserSummary> listUsers(String q, UserStatus status, int page, int size) {
        ValidationUtils.validatePagination(page, size);
        String query = ValidationUtils.validateSearchQuery(q);
        PageRequest pageable = PageRequest.of(page - 1, size);
        Page<User> result;
        if (query == null && status == null) {
            result = userRepository.findAllByOrderByCreatedAtDesc(pageable);
        } else if (query == null) {
            result = userRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            String pattern = "%" + query.toLowerCase(Locale.ROOT) + "%";
            result = (status == null)
                    ? userRepository.searchByPattern(pattern, pageable)
                    : userRepository.searchByPatternAndStatus(pattern, status, pageable);
        }
        List<AdminDtos.AdminUserSummary> items = result.getContent().stream()
                .map(u -> new AdminDtos.AdminUserSummary(
                        u.getId(), u.getEmail(), u.getDisplayName(), u.getPlatformRole(),
                        u.getStatus(), u.getEmailVerifiedAt(), u.getCreatedAt()
                ))
                .toList();
        return PageResponse.of(items, page, size, result.getTotalElements());
    }

    @Transactional
    public AdminDtos.UpdateUserStatusResponse updateUserStatus(
            AuthenticatedUser actor,
            UUID targetUserId,
            AdminDtos.UpdateUserStatusRequest request
    ) {
        if (request == null || request.status() == null) {
            throw ApiException.validation("status", "status must be ACTIVE or SUSPENDED");
        }
        String rawStatus = request.status().trim().toUpperCase(Locale.ROOT);
        UserStatus targetStatus;
        if ("ACTIVE".equals(rawStatus)) {
            targetStatus = UserStatus.ACTIVE;
        } else if ("SUSPENDED".equals(rawStatus)) {
            targetStatus = UserStatus.SUSPENDED;
        } else {
            throw ApiException.validation("status", "status must be ACTIVE or SUSPENDED");
        }

        String reason = ValidationUtils.validateRequiredText("reason", request.reason(), 10, 500);

        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "Target user not found"));

        // FR-ADMIN-03 3e: already in target status -> no-op, no duplicate audit log
        if (target.getStatus() == targetStatus) {
            return new AdminDtos.UpdateUserStatusResponse(
                    target.getId(), target.getStatus(), false, "Account is already in status " + targetStatus
            );
        }

        if (targetStatus == UserStatus.SUSPENDED) {
            // FR-ADMIN-03 3c: block self-suspension and last active Platform Admin
            if (target.getId().equals(actor.userId())) {
                throw ApiException.conflict("CANNOT_SUSPEND_SELF", "Platform Admin cannot suspend their own account");
            }
            if (target.getPlatformRole() == PlatformRole.ADMIN && target.getStatus() == UserStatus.ACTIVE) {
                long activeAdmins = userRepository.countByPlatformRoleAndStatus(PlatformRole.ADMIN, UserStatus.ACTIVE);
                if (activeAdmins <= 1) {
                    throw ApiException.conflict("LAST_ADMIN_PROTECTED", "Cannot suspend the last active Platform Admin");
                }
            }
            // FR-ADMIN-03 3d: block suspending the last active Owner of any organization
            List<UUID> ownedOrgIds = memberRepository.findOwnedOrganizationIdsByUserId(target.getId());
            for (UUID orgId : ownedOrgIds) {
                long activeOwners = memberRepository.countActiveOwners(orgId, UserStatus.ACTIVE);
                if (activeOwners <= 1) {
                    throw ApiException.conflict("LAST_ORG_OWNER_PROTECTED",
                            "Cannot suspend user because they are the last active Owner of an organization");
                }
            }
        }

        Instant now = clock.instant();
        UserStatus previousStatus = target.getStatus();
        target.setStatus(targetStatus);
        target.setUpdatedAt(now);
        userRepository.saveAndFlush(target);

        if (targetStatus == UserStatus.SUSPENDED) {
            sessionRepository.revokeAllActiveByUserId(target.getId(), now);
        }

        String action = targetStatus == UserStatus.SUSPENDED ? "USER_SUSPEND" : "USER_REACTIVATE";
        auditService.recordSuccess(
                actor.userId(),
                action,
                "USER",
                target.getId(),
                reason,
                "{\"fromStatus\":\"" + previousStatus + "\",\"toStatus\":\"" + targetStatus + "\"}"
        );

        return new AdminDtos.UpdateUserStatusResponse(
                target.getId(), target.getStatus(), true, "Account status updated to " + targetStatus
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminDtos.AdminOrganizationSummary> listOrganizations(String q, int page, int size) {
        ValidationUtils.validatePagination(page, size);
        String query = ValidationUtils.validateSearchQuery(q);
        Page<Organization> result = organizationRepository.searchOrganizations(query, PageRequest.of(page - 1, size));
        List<AdminDtos.AdminOrganizationSummary> items = result.getContent().stream()
                .map(o -> new AdminDtos.AdminOrganizationSummary(
                        o.getId(), o.getName(), o.getDescription(), o.getCreatedBy(),
                        memberRepository.countByOrganizationId(o.getId()), o.getCreatedAt()
                ))
                .toList();
        return PageResponse.of(items, page, size, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminDtos.AdminCampaignSummary> listCampaigns(String q, CampaignStatus statusFilter, int page, int size) {
        ValidationUtils.validatePagination(page, size);
        String query = ValidationUtils.validateSearchQuery(q);
        List<Campaign> allCampaigns = campaignRepository.findAllByOrderByCreatedAtDesc();
        Map<UUID, Organization> orgMap = organizationRepository.findAllById(
                allCampaigns.stream().map(Campaign::getOrganizationId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Organization::getId, Function.identity()));

        List<AdminDtos.AdminCampaignSummary> filtered = allCampaigns.stream()
                .map(c -> {
                    CampaignStatus effective = statusResolver.resolveEffectiveStatus(c);
                    String orgName = orgMap.containsKey(c.getOrganizationId()) ? orgMap.get(c.getOrganizationId()).getName() : "";
                    return new AdminDtos.AdminCampaignSummary(
                            c.getId(), c.getOrganizationId(), orgName, c.getTitle(), c.getSlug(),
                            c.getStatus(), effective, c.getResultVisibility(),
                            c.getStartAt(), c.getEndAt(), c.getCreatedAt()
                    );
                })
                .filter(c -> statusFilter == null || c.effectiveStatus() == statusFilter)
                .filter(c -> query == null
                        || c.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))
                        || c.slug().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))
                        || c.organizationName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                .toList();

        int start = Math.min((page - 1) * size, filtered.size());
        int end = Math.min(start + size, filtered.size());
        return PageResponse.of(filtered.subList(start, end), page, size, filtered.size());
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminDtos.AuditLogResponse> listAuditLogs(
            String action,
            UUID actorUserId,
            String fromRaw,
            String toRaw,
            int page,
            int size
    ) {
        ValidationUtils.validatePagination(page, size);
        Instant fromTs = (fromRaw == null || fromRaw.isBlank()) ? null : ValidationUtils.parseRequiredUtcTimestamp("from", fromRaw);
        Instant toTs = (toRaw == null || toRaw.isBlank()) ? null : ValidationUtils.parseRequiredUtcTimestamp("to", toRaw);
        if (fromTs != null && toTs != null && fromTs.isAfter(toTs)) {
            throw ApiException.validation("from", "from timestamp must not be after to timestamp");
        }
        String actionFilter = (action == null || action.isBlank()) ? null : action.trim();

        Specification<AuditLog> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (actionFilter != null) {
                predicates.add(criteriaBuilder.equal(root.get("action"), actionFilter));
            }
            if (actorUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("actorUserId"), actorUserId));
            }
            if (fromTs != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), fromTs));
            }
            if (toTs != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), toTs));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        Page<AuditLog> result = auditLogRepository.findAll(
                specification, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        List<AdminDtos.AuditLogResponse> items = result.getContent().stream()
                .map(a -> new AdminDtos.AuditLogResponse(
                        a.getId(), a.getActorUserId(), a.getAction(), a.getTargetType(),
                        a.getTargetId(), a.getOutcome(), a.getReason(), a.getMetadataJson(), a.getCreatedAt()
                ))
                .toList();
        return PageResponse.of(items, page, size, result.getTotalElements());
    }
}
