package com.votenow.auth;

import com.votenow.config.AuthenticatedUser;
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
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.MessageResponse> register(@RequestBody AuthDtos.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.register(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<AuthDtos.MessageResponse> verifyEmailPost(@RequestBody AuthDtos.VerifyEmailRequest request) {
        String token = request == null ? null : request.token();
        return ResponseEntity.ok(authService.verifyEmail(token));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<AuthDtos.MessageResponse> verifyEmailGet(@RequestParam("token") String token) {
        return ResponseEntity.ok(authService.verifyEmail(token));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<AuthDtos.MessageResponse> resendVerification(@RequestBody AuthDtos.ResendVerificationRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.resendVerification(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.LoginResponse> login(@RequestBody AuthDtos.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthDtos.MessageResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return ResponseEntity.ok(authService.logout(authHeader));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthDtos.UserProfileResponse> me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(authService.getProfile(principal));
    }

    @PatchMapping("/me")
    public ResponseEntity<AuthDtos.UserProfileResponse> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody AuthDtos.UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(authService.updateProfile(principal, request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthDtos.MessageResponse> changePassword(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody AuthDtos.ChangePasswordRequest request
    ) {
        return ResponseEntity.ok(authService.changePassword(principal, request));
    }
}
