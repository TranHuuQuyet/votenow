package com.votenow.admin;

import com.votenow.auth.UserStatus;
import com.votenow.campaign.CampaignStatus;
import com.votenow.common.PageResponse;
import com.votenow.config.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Platform-wide inspection, account suspension/reactivation, and immutable audit logs")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    @Operation(summary = "List and filter platform users (Admin only)")
    public ResponseEntity<PageResponse<AdminDtos.AdminUserSummary>> listUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.listUsers(q, status, page, size));
    }

    @PostMapping("/users/{userId}/status")
    @Operation(summary = "Suspend or reactivate a user account with mandatory reason (Admin only)")
    public ResponseEntity<AdminDtos.UpdateUserStatusResponse> updateUserStatus(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID userId,
            @RequestBody AdminDtos.UpdateUserStatusRequest request
    ) {
        return ResponseEntity.ok(adminService.updateUserStatus(principal, userId, request));
    }

    @GetMapping("/organizations")
    @Operation(summary = "List and search all organizations (Admin only)")
    public ResponseEntity<PageResponse<AdminDtos.AdminOrganizationSummary>> listOrganizations(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.listOrganizations(q, page, size));
    }

    @GetMapping("/campaigns")
    @Operation(summary = "List and filter all campaigns across the platform (Admin only)")
    public ResponseEntity<PageResponse<AdminDtos.AdminCampaignSummary>> listCampaigns(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.listCampaigns(q, status, page, size));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Query immutable audit logs with optional action, actor, and UTC date filters (Admin only)")
    public ResponseEntity<PageResponse<AdminDtos.AuditLogResponse>> listAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) UUID actorUserId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.listAuditLogs(action, actorUserId, from, to, page, size));
    }
}
