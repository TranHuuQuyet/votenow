package com.votenow.organization;

import com.votenow.config.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
@Tag(name = "Organization", description = "Organization workspace, member RBAC, and organization statistics")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    @Operation(summary = "Create a new organization (creator becomes Owner)")
    public ResponseEntity<OrganizationDtos.OrganizationResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody OrganizationDtos.CreateOrganizationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.createOrganization(principal, request));
    }

    @GetMapping
    @Operation(summary = "List organizations the current user belongs to")
    public ResponseEntity<List<OrganizationDtos.OrganizationResponse>> listMy(
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(organizationService.listMyOrganizations(principal));
    }

    @GetMapping("/{orgId}")
    @Operation(summary = "Get organization details (members only)")
    public ResponseEntity<OrganizationDtos.OrganizationResponse> get(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId
    ) {
        return ResponseEntity.ok(organizationService.getOrganization(principal, orgId));
    }

    @PatchMapping("/{orgId}")
    @Operation(summary = "Update organization name/description (Owner only)")
    public ResponseEntity<OrganizationDtos.OrganizationResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @RequestBody OrganizationDtos.UpdateOrganizationRequest request
    ) {
        return ResponseEntity.ok(organizationService.updateOrganization(principal, orgId, request));
    }

    @GetMapping("/{orgId}/members")
    @Operation(summary = "List organization members and roles")
    public ResponseEntity<List<OrganizationDtos.MemberResponse>> listMembers(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId
    ) {
        return ResponseEntity.ok(organizationService.listMembers(principal, orgId));
    }

    @PostMapping("/{orgId}/members")
    @Operation(summary = "Add an existing active user to the organization (Owner only)")
    public ResponseEntity<OrganizationDtos.MemberResponse> addMember(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @RequestBody OrganizationDtos.AddMemberRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.addMember(principal, orgId, request));
    }

    @PatchMapping("/{orgId}/members/{userId}")
    @Operation(summary = "Update member role between OWNER and ORGANIZER (Owner only)")
    public ResponseEntity<OrganizationDtos.MemberResponse> updateMemberRole(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID userId,
            @RequestBody OrganizationDtos.UpdateMemberRoleRequest request
    ) {
        return ResponseEntity.ok(organizationService.updateMemberRole(principal, orgId, userId, request));
    }

    @DeleteMapping("/{orgId}/members/{userId}")
    @Operation(summary = "Remove a member from the organization (Owner only; protects last Owner)")
    public ResponseEntity<Void> removeMember(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId,
            @PathVariable UUID userId
    ) {
        organizationService.removeMember(principal, orgId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orgId}/stats")
    @Operation(summary = "Get aggregate organization statistics (UC_Stats)")
    public ResponseEntity<OrganizationDtos.OrganizationStatsResponse> stats(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID orgId
    ) {
        return ResponseEntity.ok(organizationService.getOrganizationStats(principal, orgId));
    }
}
