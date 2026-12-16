package com.votenow.common;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"
    );
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

    private ValidationUtils() {
    }

    public static String normalizeAndValidateEmail(String rawEmail) {
        if (rawEmail == null) {
            throw ApiException.validation("email", "Email is required");
        }
        String normalized = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > 254 || !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw ApiException.validation("email", "Email must be a valid email address (max 254 characters)");
        }
        return normalized;
    }

    public static void validatePassword(String field, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8 || rawPassword.length() > 64) {
            throw ApiException.validation(field, "Password must be between 8 and 64 characters");
        }
    }

    public static boolean containsControlChars(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isISOControl(c)) {
                return true;
            }
        }
        return false;
    }

    public static String validateRequiredText(String field, String raw, int minLen, int maxLen) {
        if (raw == null) {
            throw ApiException.validation(field, field + " is required");
        }
        String trimmed = raw.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw ApiException.validation(field, field + " must be between " + minLen + " and " + maxLen + " characters");
        }
        if (containsControlChars(trimmed)) {
            throw ApiException.validation(field, field + " must not contain control characters");
        }
        return trimmed;
    }

    public static String validateOptionalText(String field, String raw, int maxLen) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > maxLen) {
            throw ApiException.validation(field, field + " must be at most " + maxLen + " characters");
        }
        return trimmed;
    }

    public static String validateSlug(String rawSlug) {
        if (rawSlug == null) {
            throw ApiException.validation("slug", "Slug is required");
        }
        String trimmed = rawSlug.trim();
        if (trimmed.isEmpty() || trimmed.length() > 80 || !SLUG_PATTERN.matcher(trimmed).matches()) {
            throw ApiException.validation("slug", "Slug must be 1-80 lowercase alphanumeric characters with single hyphens");
        }
        return trimmed;
    }

    public static String validateOptionalHttpsUrl(String field, String rawUrl, int maxLen) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.length() > maxLen) {
            throw ApiException.validation(field, field + " must be at most " + maxLen + " characters");
        }
        try {
            URI uri = URI.create(trimmed);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getHost().isBlank()) {
                throw ApiException.validation(field, field + " must be a valid HTTPS URL");
            }
        } catch (IllegalArgumentException ex) {
            throw ApiException.validation(field, field + " must be a valid HTTPS URL");
        }
        return trimmed;
    }

    public static Instant parseRequiredUtcTimestamp(String field, String rawTimestamp) {
        if (rawTimestamp == null || rawTimestamp.trim().isEmpty()) {
            throw ApiException.validation(field, field + " is required in ISO 8601 format with timezone");
        }
        try {
            return OffsetDateTime.parse(rawTimestamp.trim()).toInstant();
        } catch (DateTimeParseException ex) {
            throw ApiException.validation(field, field + " must be a valid ISO 8601 timestamp with explicit timezone (e.g. 2026-12-20T00:00:00Z)");
        }
    }

    public static void validatePagination(int page, int size) {
        if (page < 1) {
            throw ApiException.validation("page", "page must be >= 1");
        }
        if (size < 1 || size > 100) {
            throw ApiException.validation("size", "size must be between 1 and 100");
        }
    }

    public static String validateSearchQuery(String q) {
        if (q == null) {
            return null;
        }
        String trimmed = q.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > 100) {
            throw ApiException.validation("q", "Search keyword must be at most 100 characters");
        }
        return trimmed;
    }

    public static String deriveDisplayNameFromEmail(String normalizedEmail) {
        String local = normalizedEmail.split("@", 2)[0].replaceAll("[^A-Za-z0-9._ -]", "").trim();
        if (local.length() < 2) {
            local = "Voter";
        }
        return local.length() > 100 ? local.substring(0, 100) : local;
    }
}
