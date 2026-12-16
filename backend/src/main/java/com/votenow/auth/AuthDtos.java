package com.votenow.auth;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.votenow.organization.OrgRole;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(String email, String password, String displayName) {
    }

    public record VerifyEmailRequest(String token) {
    }

    public record ResendVerificationRequest(String email) {
    }

    public record LoginRequest(String email, String password) {
    }

    public record ChangePasswordRequest(String currentPassword, String newPassword) {
    }

    /**
     * Strict profile update DTO rejecting disallowed fields like email, status, or platformRole (FR-AUTH-03).
     */
    public static class UpdateProfileRequest {
        private String displayName;
        private final Set<String> unknownFields = new LinkedHashSet<>();

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        @JsonAnySetter
        public void captureUnknown(String key, Object value) {
            unknownFields.add(key);
        }

        public Set<String> getUnknownFields() {
            return unknownFields;
        }
    }

    public record MessageResponse(String message) {
    }

    public record MembershipSummary(UUID organizationId, String organizationName, OrgRole role) {
    }

    public record UserProfileResponse(
            UUID id,
            String email,
            String displayName,
            PlatformRole platformRole,
            UserStatus status,
            Instant emailVerifiedAt,
            Instant createdAt,
            List<MembershipSummary> memberships
    ) {
    }

    public record LoginResponse(
            String accessToken,
            String tokenType,
            Instant expiresAt,
            UserProfileResponse user
    ) {
    }
}
