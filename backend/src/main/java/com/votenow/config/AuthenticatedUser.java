package com.votenow.config;

import com.votenow.auth.PlatformRole;

import java.util.UUID;

public record AuthenticatedUser(
        UUID userId,
        UUID sessionId,
        String email,
        PlatformRole platformRole
) {
}
