package com.votenow.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.votenow.auth.AuthSession;
import com.votenow.auth.AuthSessionRepository;
import com.votenow.auth.User;
import com.votenow.auth.UserRepository;
import com.votenow.auth.UserStatus;
import com.votenow.common.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class BearerTokenAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthSessionRepository authSessionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    public BearerTokenAuthFilter(
            JwtService jwtService,
            AuthSessionRepository authSessionRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper,
            Clock clock,
            TransactionTemplate transactionTemplate
    ) {
        this.jwtService = jwtService;
        this.authSessionRepository = authSessionRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        if ("/api/v1/auth/logout".equals(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<JwtService.ParsedToken> parsedOpt = jwtService.parseToken(token);
        if (parsedOpt.isEmpty()) {
            if (isPublicReadPath(path)) {
                filterChain.doFilter(request, response);
                return;
            }
            writeError(response, HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Session token is invalid or expired");
            return;
        }

        JwtService.ParsedToken parsed = parsedOpt.get();
        Instant now = clock.instant();
        Optional<AuthSession> sessionOpt = authSessionRepository.findById(parsed.sessionId());
        if (sessionOpt.isEmpty()
                || sessionOpt.get().getRevokedAt() != null
                || !sessionOpt.get().getExpiresAt().isAfter(now)
                || !sessionOpt.get().getUserId().equals(parsed.userId())) {
            if (isPublicReadPath(path)) {
                filterChain.doFilter(request, response);
                return;
            }
            writeError(response, HttpStatus.UNAUTHORIZED, "SESSION_REVOKED", "Session has been revoked or expired");
            return;
        }

        Optional<User> userOpt = userRepository.findById(parsed.userId());
        if (userOpt.isEmpty()) {
            writeError(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Account not found");
            return;
        }

        User user = userOpt.get();
        if (user.getStatus() == UserStatus.SUSPENDED) {
            revokeAllSessions(user, now);
            if (isPublicReadPath(path)) {
                filterChain.doFilter(request, response);
                return;
            }
            writeError(response, HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Your account has been suspended");
            return;
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            if (isPublicReadPath(path)) {
                filterChain.doFilter(request, response);
                return;
            }
            writeError(response, HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE", "Account must be active and verified");
            return;
        }

        AuthenticatedUser principal = new AuthenticatedUser(
                user.getId(),
                parsed.sessionId(),
                user.getEmail(),
                user.getPlatformRole()
        );
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getPlatformRole().name())
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }

    private void revokeAllSessions(User user, Instant now) {
        transactionTemplate.executeWithoutResult(status ->
                authSessionRepository.revokeAllActiveByUserId(user.getId(), now)
        );
    }

    private boolean isPublicReadPath(String path) {
        return path.startsWith("/api/v1/public/")
                || "/api/health".equals(path)
                || "/api/v1/health".equals(path);
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String code, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiError error = new ApiError(clock.instant(), status.value(), code, message, Map.of());
        objectMapper.writeValue(response.getWriter(), error);
    }
}
