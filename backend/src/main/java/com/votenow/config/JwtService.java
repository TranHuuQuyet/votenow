package com.votenow.config;

import com.votenow.auth.PlatformRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long ttlHours;
    private final Clock clock;

    public JwtService(AppProperties properties, Clock clock) {
        this.signingKey = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        this.ttlHours = properties.getJwt().getTtlHours();
        this.clock = clock;
    }

    public record TokenIssue(String accessToken, Instant expiresAt) {
    }

    public record ParsedToken(UUID userId, UUID sessionId, PlatformRole role, Instant expiresAt) {
    }

    public TokenIssue issueToken(UUID userId, UUID sessionId, PlatformRole role) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusSeconds(ttlHours * 3600L);
        String token = Jwts.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString())
                .claim("role", role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new TokenIssue(token, expiresAt);
    }

    public Optional<ParsedToken> parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            UUID userId = UUID.fromString(claims.getSubject());
            UUID sessionId = UUID.fromString(claims.get("sid", String.class));
            PlatformRole role = PlatformRole.valueOf(claims.get("role", String.class));
            Instant exp = claims.getExpiration().toInstant();
            return Optional.of(new ParsedToken(userId, sessionId, role, exp));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public Optional<UUID> extractSessionIdAllowExpired(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .clockSkewSeconds(315_360_000L) // allow reading sid on expired logout tokens
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(UUID.fromString(claims.get("sid", String.class)));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
