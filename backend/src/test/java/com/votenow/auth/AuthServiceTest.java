package com.votenow.auth;

import com.votenow.common.ApiException;
import com.votenow.common.RateLimiterService;
import com.votenow.config.AppProperties;
import com.votenow.config.AuthenticatedUser;
import com.votenow.config.JwtService;
import com.votenow.organization.OrgRole;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationMember;
import com.votenow.organization.OrganizationMemberRepository;
import com.votenow.organization.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * White-Box Unit Tests for AuthService (VN-43).
 * Follows docs/WHITEBOX-TESTING-GUIDE.md and CampaignLifecycleServiceTest conventions:
 * - [N] = Normal   (happy path / expected business behavior)
 * - [A] = Abnormal (invalid input, null, wrong credentials, forbidden status, disallowed field)
 * - [B] = Boundary (exact edge values, e.g., token expiresAt == now, password length boundary 7/8 chars)
 *
 * Includes 21 core @Test cases (6 CFG Basis Paths for login + 15 key business/coverage cases).
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-30T08:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SESSION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID ORG_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID ORPHAN_ORG_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");

    private static final AuthenticatedUser USER_PRINCIPAL =
            new AuthenticatedUser(USER_ID, SESSION_ID, "voter@votenow.local", PlatformRole.USER);

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailVerificationTokenRepository tokenRepository;
    @Mock
    private AuthSessionRepository sessionRepository;
    @Mock
    private OrganizationMemberRepository memberRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private EmailSender emailSender;
    @Mock
    private RateLimiterService rateLimiter;

    private AppProperties properties;
    private AuthService service;

    @BeforeEach
    void setUp() {
        properties = new AppProperties();
        properties.setFrontendUrl("http://localhost:5173/");
        service = new AuthService(
                userRepository,
                tokenRepository,
                sessionRepository,
                memberRepository,
                organizationRepository,
                passwordEncoder,
                jwtService,
                emailSender,
                rateLimiter,
                properties,
                FIXED_CLOCK
        );
    }

    private User user(UUID id, String email, String displayName, String passwordHash, UserStatus status) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setDisplayName(displayName);
        u.setPasswordHash(passwordHash);
        u.setPlatformRole(PlatformRole.USER);
        u.setStatus(status);
        u.setCreatedAt(FIXED_NOW);
        u.setUpdatedAt(FIXED_NOW);
        return u;
    }

    private EmailVerificationToken verificationToken(UUID userId, String rawToken, Instant expiresAt) {
        EmailVerificationToken token = new EmailVerificationToken();
        token.setId(UUID.randomUUID());
        token.setUserId(userId);
        token.setTokenHash(sha256Hex(rawToken));
        token.setExpiresAt(expiresAt);
        token.setCreatedAt(FIXED_NOW.minus(1, ChronoUnit.HOURS));
        return token;
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    // =========================================================================
    // 1. register (FR-AUTH-01, BR-03, BR-04)
    // =========================================================================

    @Test
    @DisplayName("[N] register - new email with explicit displayName saves PENDING_VERIFICATION user and sends verification link")
    void register_newEmailWithDisplayName_savesUserAndSendsVerificationEmail() {
        // Given
        var request = new AuthDtos.RegisterRequest("  NewUser@VoteNow.Local  ", "StrongPass123", "  Nguyen Thuan  ");
        when(userRepository.existsByEmail("newuser@votenow.local")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hashed");

        // When
        AuthDtos.MessageResponse response = service.register(request);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();

        assertEquals("newuser@votenow.local", saved.getEmail());
        assertEquals("Nguyen Thuan", saved.getDisplayName());
        assertEquals("$2a$10$hashed", saved.getPasswordHash());
        assertEquals(PlatformRole.USER, saved.getPlatformRole());
        assertEquals(UserStatus.PENDING_VERIFICATION, saved.getStatus());
        assertEquals(FIXED_NOW, saved.getCreatedAt());
        assertEquals(FIXED_NOW, saved.getUpdatedAt());

        verify(tokenRepository).save(any(EmailVerificationToken.class));
        verify(emailSender).sendVerificationEmail(eq("newuser@votenow.local"),
                contains("http://localhost:5173/verify-email?token="));
        assertTrue(response.message().contains("verification link"));
    }

    @Test
    @DisplayName("[N] register - blank displayName derives displayName from normalized email")
    void register_blankDisplayName_derivesDisplayNameFromEmail() {
        // Given
        var request = new AuthDtos.RegisterRequest("alice.nguyen@votenow.local", "ValidPass8", "   ");
        when(userRepository.existsByEmail("alice.nguyen@votenow.local")).thenReturn(false);
        when(passwordEncoder.encode("ValidPass8")).thenReturn("$2a$10$hashed");

        // When
        service.register(request);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("alice.nguyen", userCaptor.getValue().getDisplayName());
    }

    @Test
    @DisplayName("[A] register - duplicate email returns generic anti-enumeration response without saving or emailing")
    void register_duplicateEmail_returnsGenericMessageWithoutSaving() {
        // Given
        var request = new AuthDtos.RegisterRequest("existing@votenow.local", "StrongPass123", null);
        when(userRepository.existsByEmail("existing@votenow.local")).thenReturn(true);

        // When
        AuthDtos.MessageResponse response = service.register(request);

        // Then
        assertTrue(response.message().contains("verification link"));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(tokenRepository, emailSender, passwordEncoder);
    }

    @Test
    @DisplayName("[A] register - null request throws 400 VALIDATION_ERROR")
    void register_nullRequest_throwsBadRequest() {
        // When
        ApiException ex = assertThrows(ApiException.class, () -> service.register(null));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(userRepository, tokenRepository, emailSender);
    }

    // =========================================================================
    // 2. verifyEmail & resendVerification (FR-AUTH-01)
    // =========================================================================

    @Test
    @DisplayName("[N] verifyEmail - valid active token activates PENDING_VERIFICATION user and marks token used")
    void verifyEmail_validToken_activatesUserAndMarksTokenUsed() {
        // Given
        String rawToken = "valid-raw-token-123";
        EmailVerificationToken token = verificationToken(USER_ID, rawToken, FIXED_NOW.plus(1, ChronoUnit.HOURS));
        User pendingUser = user(USER_ID, "voter@votenow.local", "Voter", "hash", UserStatus.PENDING_VERIFICATION);

        when(tokenRepository.findByTokenHash(sha256Hex(rawToken))).thenReturn(Optional.of(token));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(pendingUser));

        // When
        AuthDtos.MessageResponse response = service.verifyEmail("  " + rawToken + "  ");

        // Then
        assertEquals(FIXED_NOW, token.getUsedAt());
        assertEquals(UserStatus.ACTIVE, pendingUser.getStatus());
        assertEquals(FIXED_NOW, pendingUser.getEmailVerifiedAt());
        assertEquals(FIXED_NOW, pendingUser.getUpdatedAt());
        verify(tokenRepository).save(token);
        verify(userRepository).save(pendingUser);
        assertTrue(response.message().contains("Email verified successfully"));
    }

    @Test
    @DisplayName("[B] verifyEmail - token expiring at exact current instant (expiresAt == now) throws 400 INVALID_TOKEN")
    void verifyEmail_tokenExpiresAtExactNow_throwsInvalidToken() {
        // Given
        String rawToken = "boundary-expired-token";
        EmailVerificationToken expiredAtBoundary = verificationToken(USER_ID, rawToken, FIXED_NOW);
        when(tokenRepository.findByTokenHash(sha256Hex(rawToken))).thenReturn(Optional.of(expiredAtBoundary));

        // When
        ApiException ex = assertThrows(ApiException.class, () -> service.verifyEmail(rawToken));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("INVALID_TOKEN", ex.getCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("[A] verifyEmail - blank token, used token, or already active account throws 400 error")
    void verifyEmail_blankOrUsedOrAlreadyActive_throwsBadRequest() {
        // Given: blank token
        ApiException exBlank = assertThrows(ApiException.class, () -> service.verifyEmail("   "));
        assertEquals(HttpStatus.BAD_REQUEST, exBlank.getStatus());
        assertEquals("VALIDATION_ERROR", exBlank.getCode());

        // Given: already used token
        String usedRaw = "used-token";
        EmailVerificationToken usedToken = verificationToken(USER_ID, usedRaw, FIXED_NOW.plus(1, ChronoUnit.HOURS));
        usedToken.setUsedAt(FIXED_NOW.minus(5, ChronoUnit.MINUTES));
        when(tokenRepository.findByTokenHash(sha256Hex(usedRaw))).thenReturn(Optional.of(usedToken));

        ApiException exUsed = assertThrows(ApiException.class, () -> service.verifyEmail(usedRaw));
        assertEquals(HttpStatus.BAD_REQUEST, exUsed.getStatus());
        assertEquals("INVALID_TOKEN", exUsed.getCode());

        // Given: valid token but user already ACTIVE
        String activeRaw = "active-user-token";
        EmailVerificationToken validToken = verificationToken(USER_ID, activeRaw, FIXED_NOW.plus(1, ChronoUnit.HOURS));
        User activeUser = user(USER_ID, "voter@votenow.local", "Voter", "hash", UserStatus.ACTIVE);
        when(tokenRepository.findByTokenHash(sha256Hex(activeRaw))).thenReturn(Optional.of(validToken));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(activeUser));

        ApiException exAlreadyActive = assertThrows(ApiException.class, () -> service.verifyEmail(activeRaw));
        assertEquals(HttpStatus.BAD_REQUEST, exAlreadyActive.getStatus());
        assertEquals("INVALID_TOKEN", exAlreadyActive.getCode());
    }

    @Test
    @DisplayName("[N] resendVerification - PENDING_VERIFICATION user invalidates old tokens and receives new link")
    void resendVerification_pendingUser_invalidatesOldAndSendsNewLink() {
        // Given
        User pending = user(USER_ID, "pending@votenow.local", "Pending", "hash", UserStatus.PENDING_VERIFICATION);
        when(userRepository.findByEmail("pending@votenow.local")).thenReturn(Optional.of(pending));

        // When
        AuthDtos.MessageResponse response = service.resendVerification(
                new AuthDtos.ResendVerificationRequest("  PENDING@VoteNow.Local  "));

        // Then
        verify(tokenRepository).invalidateActiveByUserId(USER_ID, FIXED_NOW);
        verify(tokenRepository).save(any(EmailVerificationToken.class));
        verify(emailSender).sendVerificationEmail(eq("pending@votenow.local"),
                contains("http://localhost:5173/verify-email?token="));
        assertTrue(response.message().contains("new verification link"));
    }

    // =========================================================================
    // 3. login — CFG Basis Paths (V(G) = 6 Paths) (FR-AUTH-02, FR-AUTH-05, NFR-SEC)
    // =========================================================================

    // Path 1 [A]: P1 = Yes (request == null) -> 400 VALIDATION_ERROR
    @Test
    @DisplayName("[A] login [Path 1] - null request throws 400 VALIDATION_ERROR")
    void login_nullRequest_throwsValidationError() {
        // When
        ApiException ex = assertThrows(ApiException.class, () -> service.login(null));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        verifyNoInteractions(rateLimiter, userRepository, passwordEncoder, jwtService, sessionRepository);
    }

    // Path 2 [A]: P1 = No -> P2 = Yes (password == null || password.isEmpty()) -> 400 VALIDATION_ERROR
    @Test
    @DisplayName("[A] login [Path 2] - null or empty password throws 400 VALIDATION_ERROR on password")
    void login_nullOrEmptyPassword_throwsValidationError() {
        // When
        ApiException exNull = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("voter@votenow.local", null)));
        ApiException exEmpty = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("voter@votenow.local", "")));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, exNull.getStatus());
        assertTrue(exNull.getFieldErrors().containsKey("password"));
        assertEquals(HttpStatus.BAD_REQUEST, exEmpty.getStatus());
        assertTrue(exEmpty.getFieldErrors().containsKey("password"));
        verifyNoInteractions(rateLimiter, userRepository, jwtService, sessionRepository);
    }

    // Path 3 [A]: P1 = No -> P2 = No -> P3 = Yes (user not found OR wrong password) -> record failure & 401 INVALID_CREDENTIALS
    @Test
    @DisplayName("[A] login [Path 3] - unknown email or wrong password records failure and throws 401 INVALID_CREDENTIALS")
    void login_unknownEmailOrWrongPassword_recordsFailureAndThrowsUnauthorized() {
        // Given: unknown email
        when(userRepository.findByEmail("missing@votenow.local")).thenReturn(Optional.empty());

        // When
        ApiException exMissing = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("missing@votenow.local", "AnyPass123")));

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, exMissing.getStatus());
        assertEquals("INVALID_CREDENTIALS", exMissing.getCode());
        verify(rateLimiter).checkLoginAllowed("missing@votenow.local");
        verify(rateLimiter).recordLoginFailure("missing@votenow.local");

        // Given: existing user with wrong password
        User activeUser = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$hash", UserStatus.ACTIVE);
        when(userRepository.findByEmail("voter@votenow.local")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("WrongPass123", "$2a$10$hash")).thenReturn(false);

        // When
        ApiException exWrongPass = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("voter@votenow.local", "WrongPass123")));

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, exWrongPass.getStatus());
        assertEquals("INVALID_CREDENTIALS", exWrongPass.getCode());
        verify(rateLimiter).checkLoginAllowed("voter@votenow.local");
        verify(rateLimiter).recordLoginFailure("voter@votenow.local");
        verifyNoInteractions(jwtService, sessionRepository);
    }

    // Path 4 [A]: P1 = No -> P2 = No -> P3 = No -> P4 = Yes (SUSPENDED) -> 403 ACCOUNT_SUSPENDED (FR-AUTH-05)
    @Test
    @DisplayName("[A] login [Path 4] - SUSPENDED account is blocked with 403 ACCOUNT_SUSPENDED (FR-AUTH-05)")
    void login_suspendedAccount_throwsAccountSuspended() {
        // Given
        User suspended = user(USER_ID, "suspended@votenow.local", "Suspended User", "$2a$10$hash", UserStatus.SUSPENDED);
        when(userRepository.findByEmail("suspended@votenow.local")).thenReturn(Optional.of(suspended));
        when(passwordEncoder.matches("CorrectPass123", "$2a$10$hash")).thenReturn(true);

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("suspended@votenow.local", "CorrectPass123")));

        // Then
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("ACCOUNT_SUSPENDED", ex.getCode());
        verify(rateLimiter).checkLoginAllowed("suspended@votenow.local");
        verify(rateLimiter, never()).recordLoginFailure(any());
        verifyNoInteractions(jwtService, sessionRepository);
    }

    // Path 5 [A]: P1 = No -> P2 = No -> P3 = No -> P4 = No -> P5 = Yes (PENDING_VERIFICATION) -> 403 EMAIL_NOT_VERIFIED
    @Test
    @DisplayName("[A] login [Path 5] - unverified PENDING_VERIFICATION account throws 403 EMAIL_NOT_VERIFIED")
    void login_pendingVerificationAccount_throwsEmailNotVerified() {
        // Given
        User pending = user(USER_ID, "pending@votenow.local", "Pending User", "$2a$10$hash", UserStatus.PENDING_VERIFICATION);
        when(userRepository.findByEmail("pending@votenow.local")).thenReturn(Optional.of(pending));
        when(passwordEncoder.matches("CorrectPass123", "$2a$10$hash")).thenReturn(true);

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.login(new AuthDtos.LoginRequest("pending@votenow.local", "CorrectPass123")));

        // Then
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("EMAIL_NOT_VERIFIED", ex.getCode());
        verifyNoInteractions(jwtService, sessionRepository);
    }

    // Path 6 [N]: P1 = No -> P2 = No -> P3 = No -> P4 = No -> P5 = No (ACTIVE) -> clear failures, issue JWT, save session
    @Test
    @DisplayName("[N] login [Path 6] - ACTIVE user with valid credentials issues Bearer JWT, saves session and returns profile")
    void login_activeUserWithValidCredentials_issuesJwtSavesSessionAndReturnsProfile() {
        // Given
        User active = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$hash", UserStatus.ACTIVE);
        Instant expiresAt = FIXED_NOW.plus(24, ChronoUnit.HOURS);

        OrganizationMember m1 = new OrganizationMember();
        m1.setOrganizationId(ORG_ID);
        m1.setUserId(USER_ID);
        m1.setRole(OrgRole.OWNER);

        OrganizationMember m2 = new OrganizationMember();
        m2.setOrganizationId(ORPHAN_ORG_ID);
        m2.setUserId(USER_ID);
        m2.setRole(OrgRole.ORGANIZER);

        Organization org = new Organization();
        org.setId(ORG_ID);
        org.setName("CT Tech Club");

        when(userRepository.findByEmail("voter@votenow.local")).thenReturn(Optional.of(active));
        when(passwordEncoder.matches("CorrectPass123", "$2a$10$hash")).thenReturn(true);
        when(jwtService.issueToken(eq(USER_ID), any(UUID.class), eq(PlatformRole.USER)))
                .thenReturn(new JwtService.TokenIssue("jwt-access-token", expiresAt));
        when(memberRepository.findByUserId(USER_ID)).thenReturn(List.of(m1, m2));
        when(organizationRepository.findAllById(List.of(ORG_ID, ORPHAN_ORG_ID))).thenReturn(List.of(org));

        // When
        AuthDtos.LoginResponse response = service.login(
                new AuthDtos.LoginRequest("  VOTER@VoteNow.Local  ", "CorrectPass123"));

        // Then
        verify(rateLimiter).checkLoginAllowed("voter@votenow.local");
        verify(rateLimiter).clearLoginFailures("voter@votenow.local");

        ArgumentCaptor<AuthSession> sessionCaptor = ArgumentCaptor.forClass(AuthSession.class);
        verify(sessionRepository).save(sessionCaptor.capture());
        AuthSession savedSession = sessionCaptor.getValue();

        assertEquals(USER_ID, savedSession.getUserId());
        assertEquals(FIXED_NOW, savedSession.getCreatedAt());
        assertEquals(expiresAt, savedSession.getExpiresAt());

        assertEquals("jwt-access-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(expiresAt, response.expiresAt());
        assertEquals("voter@votenow.local", response.user().email());
        assertEquals(2, response.user().memberships().size());
        assertEquals("CT Tech Club", response.user().memberships().get(0).organizationName());
        assertEquals("", response.user().memberships().get(1).organizationName());
    }

    // =========================================================================
    // 4. logout, getProfile & updateProfile (FR-AUTH-02, FR-AUTH-03)
    // =========================================================================

    @Test
    @DisplayName("[N] logout - valid Bearer header revokes active session with fixed UTC timestamp")
    void logout_validBearerToken_revokesActiveSession() {
        // Given
        AuthSession session = new AuthSession();
        session.setId(SESSION_ID);
        session.setUserId(USER_ID);
        session.setRevokedAt(null);

        when(jwtService.extractSessionIdAllowExpired("jwt-token")).thenReturn(Optional.of(SESSION_ID));
        when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(session));

        // When
        AuthDtos.MessageResponse response = service.logout("Bearer jwt-token");

        // Then
        assertEquals(FIXED_NOW, session.getRevokedAt());
        verify(sessionRepository).save(session);
        assertEquals("Session is no longer active", response.message());
    }

    @Test
    @DisplayName("[N] getProfile - existing user returns UserProfileResponse with memberships")
    void getProfile_existingUser_returnsProfileResponse() {
        // Given
        User existing = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$hash", UserStatus.ACTIVE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existing));
        when(memberRepository.findByUserId(USER_ID)).thenReturn(List.of());
        when(organizationRepository.findAllById(List.of())).thenReturn(List.of());

        // When
        AuthDtos.UserProfileResponse response = service.getProfile(USER_PRINCIPAL);

        // Then
        assertEquals(USER_ID, response.id());
        assertEquals("voter@votenow.local", response.email());
        assertEquals("Demo Voter", response.displayName());
        assertEquals(UserStatus.ACTIVE, response.status());
        assertTrue(response.memberships().isEmpty());
    }

    @Test
    @DisplayName("[N] updateProfile - valid displayName trims text, updates timestamp and returns profile")
    void updateProfile_validDisplayName_savesAndReturnsProfile() {
        // Given
        User existing = user(USER_ID, "voter@votenow.local", "Old Name", "$2a$10$hash", UserStatus.ACTIVE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existing));
        when(memberRepository.findByUserId(USER_ID)).thenReturn(List.of());
        when(organizationRepository.findAllById(List.of())).thenReturn(List.of());

        var request = new AuthDtos.UpdateProfileRequest();
        request.setDisplayName("  Nguyen Phu Thuan  ");

        // When
        AuthDtos.UserProfileResponse response = service.updateProfile(USER_PRINCIPAL, request);

        // Then
        verify(userRepository).save(existing);
        assertEquals("Nguyen Phu Thuan", response.displayName());
        assertEquals(FIXED_NOW, existing.getUpdatedAt());
    }

    @Test
    @DisplayName("[A] updateProfile - disallowed fields like email or platformRole throw 400 DISALLOWED_FIELD (FR-AUTH-03)")
    void updateProfile_disallowedFields_throwsDisallowedFieldError() {
        // Given
        var request = new AuthDtos.UpdateProfileRequest();
        request.setDisplayName("Valid Name");
        request.captureUnknown("platformRole", "PLATFORM_ADMIN");

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateProfile(USER_PRINCIPAL, request));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("DISALLOWED_FIELD", ex.getCode());
        assertTrue(ex.getFieldErrors().containsKey("platformRole"));
        verifyNoInteractions(userRepository);
    }

    // =========================================================================
    // 5. changePassword (FR-AUTH-04, BR-04)
    // =========================================================================

    @Test
    @DisplayName("[N] changePassword - valid current and new password updates hash and revokes other active sessions")
    void changePassword_validPasswords_updatesHashAndRevokesOtherSessions() {
        // Given
        User existing = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$oldHash", UserStatus.ACTIVE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("OldPass123", "$2a$10$oldHash")).thenReturn(true);
        when(passwordEncoder.encode("NewPass123")).thenReturn("$2a$10$newHash");

        // When
        AuthDtos.MessageResponse response = service.changePassword(
                USER_PRINCIPAL, new AuthDtos.ChangePasswordRequest("OldPass123", "NewPass123"));

        // Then
        assertEquals("$2a$10$newHash", existing.getPasswordHash());
        assertEquals(FIXED_NOW, existing.getUpdatedAt());
        verify(userRepository).save(existing);
        verify(sessionRepository).revokeOtherActiveByUserId(USER_ID, SESSION_ID, FIXED_NOW);
        assertTrue(response.message().contains("Password changed successfully"));
    }

    @Test
    @DisplayName("[A] changePassword - incorrect currentPassword throws 400 VALIDATION_ERROR without updating")
    void changePassword_wrongCurrentPassword_throwsValidationError() {
        // Given
        User existing = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$oldHash", UserStatus.ACTIVE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("WrongOld123", "$2a$10$oldHash")).thenReturn(false);

        // When
        ApiException ex = assertThrows(ApiException.class,
                () -> service.changePassword(
                        USER_PRINCIPAL, new AuthDtos.ChangePasswordRequest("WrongOld123", "NewPass123")));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getCode());
        assertTrue(ex.getFieldErrors().containsKey("currentPassword"));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(sessionRepository);
    }

    @Test
    @DisplayName("[B] changePassword - boundary 7-char newPassword or identical newPassword throws 400 VALIDATION_ERROR")
    void changePassword_boundaryShortOrSameNewPassword_throwsValidationError() {
        // Given & When: boundary 7 characters (< min 8 chars)
        ApiException exShort = assertThrows(ApiException.class,
                () -> service.changePassword(
                        USER_PRINCIPAL, new AuthDtos.ChangePasswordRequest("OldPass123", "1234567")));

        assertEquals(HttpStatus.BAD_REQUEST, exShort.getStatus());
        assertEquals("VALIDATION_ERROR", exShort.getCode());
        assertTrue(exShort.getFieldErrors().containsKey("newPassword"));

        // Given & When: newPassword equals currentPassword (min valid length = 8)
        User existing = user(USER_ID, "voter@votenow.local", "Demo Voter", "$2a$10$oldHash", UserStatus.ACTIVE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("Same1234", "$2a$10$oldHash")).thenReturn(true);

        ApiException exSame = assertThrows(ApiException.class,
                () -> service.changePassword(
                        USER_PRINCIPAL, new AuthDtos.ChangePasswordRequest("Same1234", "Same1234")));

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, exSame.getStatus());
        assertEquals("VALIDATION_ERROR", exSame.getCode());
        assertTrue(exSame.getFieldErrors().containsKey("newPassword"));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(sessionRepository);
    }
}
