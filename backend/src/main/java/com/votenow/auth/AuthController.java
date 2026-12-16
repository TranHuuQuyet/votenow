package com.votenow.auth;

import com.votenow.config.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Registration, email verification, login, logout, profile, and password management")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new account (sends 24h verification email)")
    public ResponseEntity<AuthDtos.MessageResponse> register(@RequestBody AuthDtos.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.register(request));
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email using one-time token (POST)")
    public ResponseEntity<AuthDtos.MessageResponse> verifyEmailPost(@RequestBody AuthDtos.VerifyEmailRequest request) {
        String token = request == null ? null : request.token();
        return ResponseEntity.ok(authService.verifyEmail(token));
    }

    @GetMapping("/verify-email")
    @Operation(summary = "Verify email using one-time token (GET query param)")
    public ResponseEntity<AuthDtos.MessageResponse> verifyEmailGet(@RequestParam("token") String token) {
        return ResponseEntity.ok(authService.verifyEmail(token));
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification link (non-enumerating)")
    public ResponseEntity<AuthDtos.MessageResponse> resendVerification(@RequestBody AuthDtos.ResendVerificationRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.resendVerification(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in with email and password to obtain Bearer JWT")
    public ResponseEntity<AuthDtos.LoginResponse> login(@RequestBody AuthDtos.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current session (idempotent on expired/revoked tokens)")
    public ResponseEntity<AuthDtos.MessageResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return ResponseEntity.ok(authService.logout(authHeader));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile and organization memberships")
    public ResponseEntity<AuthDtos.UserProfileResponse> me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(authService.getProfile(principal));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update display name (rejects email/status modifications)")
    public ResponseEntity<AuthDtos.UserProfileResponse> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody AuthDtos.UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(authService.updateProfile(principal, request));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change password and revoke all other active sessions")
    public ResponseEntity<AuthDtos.MessageResponse> changePassword(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody AuthDtos.ChangePasswordRequest request
    ) {
        return ResponseEntity.ok(authService.changePassword(principal, request));
    }
}
