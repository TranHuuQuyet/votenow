package com.votenow.auth;

import com.votenow.common.ApiException;
import com.votenow.common.RateLimiterService;
import com.votenow.common.ValidationUtils;
import com.votenow.config.AppProperties;
import com.votenow.config.AuthenticatedUser;
import com.votenow.config.JwtService;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationMember;
import com.votenow.organization.OrganizationMemberRepository;
import com.votenow.organization.OrganizationRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final String GENERIC_REGISTER_MSG =
            "If this email is eligible, a verification link has been sent. Please check your inbox.";
    private static final String GENERIC_RESEND_MSG =
            "If an unverified account exists for this email, a new verification link has been sent.";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final AuthSessionRepository sessionRepository;
    private final OrganizationMemberRepository memberRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailSender emailSender;
    private final RateLimiterService rateLimiter;
    private final AppProperties properties;
    private final Clock clock;

    public AuthService(
            UserRepository userRepository,
            EmailVerificationTokenRepository tokenRepository,
            AuthSessionRepository sessionRepository,
            OrganizationMemberRepository memberRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailSender emailSender,
            RateLimiterService rateLimiter,
            AppProperties properties,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.sessionRepository = sessionRepository;
        this.memberRepository = memberRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailSender = emailSender;
        this.rateLimiter = rateLimiter;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public AuthDtos.MessageResponse register(AuthDtos.RegisterRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String email = ValidationUtils.normalizeAndValidateEmail(request.email());
        ValidationUtils.validatePassword("password", request.password());

        String displayName;
        if (request.displayName() != null && !request.displayName().trim().isEmpty()) {
            displayName = ValidationUtils.validateRequiredText("displayName", request.displayName(), 2, 100);
        } else {
            displayName = ValidationUtils.deriveDisplayNameFromEmail(email);
        }

        // Anti-enumeration (FR-AUTH-01 2b): do not reveal whether email is already registered
        if (userRepository.existsByEmail(email)) {
            return new AuthDtos.MessageResponse(GENERIC_REGISTER_MSG);
        }

        Instant now = clock.instant();
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPlatformRole(PlatformRole.USER);
        user.setStatus(UserStatus.PENDING_VERIFICATION);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userRepository.save(user);

        String rawToken = createVerificationToken(user.getId(), now);
        sendVerificationLink(email, rawToken);
        return new AuthDtos.MessageResponse(GENERIC_REGISTER_MSG);
    }

    @Transactional
    public AuthDtos.MessageResponse verifyEmail(String rawToken) {
        if (rawToken == null || rawToken.trim().isEmpty()) {
            throw ApiException.validation("token", "Verification token is required");
        }
        Instant now = clock.instant();
        String hash = sha256Hex(rawToken.trim());
        EmailVerificationToken token = tokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.badRequest("INVALID_TOKEN", "Verification link is invalid, expired, or already used"));

        if (token.getUsedAt() != null || token.getInvalidatedAt() != null || !token.getExpiresAt().isAfter(now)) {
            throw ApiException.badRequest("INVALID_TOKEN", "Verification link is invalid, expired, or already used");
        }

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> ApiException.badRequest("INVALID_TOKEN", "Verification link is invalid, expired, or already used"));

        if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
            throw ApiException.badRequest("INVALID_TOKEN", "Account is not awaiting email verification");
        }

        token.setUsedAt(now);
        tokenRepository.save(token);

        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerifiedAt(now);
        user.setUpdatedAt(now);
        userRepository.save(user);

        return new AuthDtos.MessageResponse("Email verified successfully. You may now sign in.");
    }

    @Transactional
    public AuthDtos.MessageResponse resendVerification(AuthDtos.ResendVerificationRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String email = ValidationUtils.normalizeAndValidateEmail(request.email());
        Instant now = clock.instant();

        userRepository.findByEmail(email)
                .filter(u -> u.getStatus() == UserStatus.PENDING_VERIFICATION)
                .ifPresent(u -> {
                    tokenRepository.invalidateActiveByUserId(u.getId(), now);
                    String rawToken = createVerificationToken(u.getId(), now);
                    sendVerificationLink(email, rawToken);
                });

        // Always return generic non-enumerating response (FR-AUTH-01)
        return new AuthDtos.MessageResponse(GENERIC_RESEND_MSG);
    }

    @Transactional
    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String email = ValidationUtils.normalizeAndValidateEmail(request.email());
        if (request.password() == null || request.password().isEmpty()) {
            throw ApiException.validation("password", "Password is required");
        }

        rateLimiter.checkLoginAllowed(email);

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.password(), userOpt.get().getPasswordHash())) {
            rateLimiter.recordLoginFailure(email);
            throw ApiException.unauthorized("INVALID_CREDENTIALS", "Invalid email or password");
        }

        User user = userOpt.get();
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw ApiException.forbidden("ACCOUNT_SUSPENDED", "Your account has been suspended");
        }
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw ApiException.forbidden("EMAIL_NOT_VERIFIED", "Please verify your email before signing in");
        }

        rateLimiter.clearLoginFailures(email);

        Instant now = clock.instant();
        UUID sessionId = UUID.randomUUID();
        JwtService.TokenIssue issued = jwtService.issueToken(user.getId(), sessionId, user.getPlatformRole());

        AuthSession session = new AuthSession();
        session.setId(sessionId);
        session.setUserId(user.getId());
        session.setExpiresAt(issued.expiresAt());
        session.setCreatedAt(now);
        sessionRepository.save(session);

        return new AuthDtos.LoginResponse(
                issued.accessToken(),
                "Bearer",
                issued.expiresAt(),
                toProfileResponse(user)
        );
    }

    @Transactional
    public AuthDtos.MessageResponse logout(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String rawToken = authorizationHeader.substring(7).trim();
            jwtService.extractSessionIdAllowExpired(rawToken).ifPresent(sid ->
                    sessionRepository.findById(sid).ifPresent(session -> {
                        if (session.getRevokedAt() == null) {
                            session.setRevokedAt(clock.instant());
                            sessionRepository.save(session);
                        }
                    })
            );
        }
        return new AuthDtos.MessageResponse("Session is no longer active");
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserProfileResponse getProfile(AuthenticatedUser principal) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("UNAUTHORIZED", "Account not found"));
        return toProfileResponse(user);
    }

    @Transactional
    public AuthDtos.UserProfileResponse updateProfile(AuthenticatedUser principal, AuthDtos.UpdateProfileRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        if (!request.getUnknownFields().isEmpty()) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            for (String field : request.getUnknownFields()) {
                fieldErrors.put(field, "Field '" + field + "' cannot be modified via profile update");
            }
            throw new ApiException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "DISALLOWED_FIELD",
                    "Disallowed fields cannot be updated in profile",
                    fieldErrors
            );
        }

        String displayName = ValidationUtils.validateRequiredText("displayName", request.getDisplayName(), 2, 100);
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("UNAUTHORIZED", "Account not found"));
        user.setDisplayName(displayName);
        user.setUpdatedAt(clock.instant());
        userRepository.save(user);
        return toProfileResponse(user);
    }

    @Transactional
    public AuthDtos.MessageResponse changePassword(AuthenticatedUser principal, AuthDtos.ChangePasswordRequest request) {
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        if (request.currentPassword() == null || request.currentPassword().isEmpty()) {
            throw ApiException.validation("currentPassword", "Current password is required");
        }
        ValidationUtils.validatePassword("newPassword", request.newPassword());

        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("UNAUTHORIZED", "Account not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw ApiException.validation("currentPassword", "Current password is incorrect");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw ApiException.validation("newPassword", "New password must differ from current password");
        }

        Instant now = clock.instant();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(now);
        userRepository.save(user);

        // Invalidate all other active sessions for this user (FR-AUTH-04)
        sessionRepository.revokeOtherActiveByUserId(user.getId(), principal.sessionId(), now);

        return new AuthDtos.MessageResponse("Password changed successfully. Other active sessions have been signed out.");
    }

    private AuthDtos.UserProfileResponse toProfileResponse(User user) {
        List<OrganizationMember> members = memberRepository.findByUserId(user.getId());
        Map<UUID, Organization> orgMap = organizationRepository.findAllById(
                        members.stream().map(OrganizationMember::getOrganizationId).toList()
                ).stream().collect(Collectors.toMap(Organization::getId, Function.identity()));

        List<AuthDtos.MembershipSummary> summaries = members.stream()
                .map(m -> {
                    Organization org = orgMap.get(m.getOrganizationId());
                    String name = org != null ? org.getName() : "";
                    return new AuthDtos.MembershipSummary(m.getOrganizationId(), name, m.getRole());
                })
                .toList();

        return new AuthDtos.UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getPlatformRole(),
                user.getStatus(),
                user.getEmailVerifiedAt(),
                user.getCreatedAt(),
                summaries
        );
    }

    private String createVerificationToken(UUID userId, Instant now) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        EmailVerificationToken token = new EmailVerificationToken();
        token.setId(UUID.randomUUID());
        token.setUserId(userId);
        token.setTokenHash(sha256Hex(rawToken));
        token.setExpiresAt(now.plus(24, ChronoUnit.HOURS));
        token.setCreatedAt(now);
        tokenRepository.save(token);
        return rawToken;
    }

    private void sendVerificationLink(String email, String rawToken) {
        String baseUrl = properties.getFrontendUrl().replaceAll("/+$", "");
        String url = baseUrl + "/verify-email?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        emailSender.sendVerificationEmail(email, url);
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
