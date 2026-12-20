package com.votenow.common;

import com.votenow.config.AppProperties;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private final AppProperties properties;
    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Instant>> loginFailures = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Deque<Instant>> voteRequests = new ConcurrentHashMap<>();

    public RateLimiterService(AppProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public void checkLoginAllowed(String normalizedEmail) {
        if (!properties.getRateLimit().isEnabled()) {
            return;
        }
        int maxAttempts = properties.getRateLimit().getLogin().getMaxAttempts();
        long windowSeconds = properties.getRateLimit().getLogin().getWindowSeconds();
        Deque<Instant> deque = loginFailures.computeIfAbsent(normalizedEmail, k -> new ArrayDeque<>());
        synchronized (deque) {
            prune(deque, windowSeconds);
            if (deque.size() >= maxAttempts) {
                long retryAfter = Math.max(1L, windowSeconds - (clock.instant().getEpochSecond() - deque.peekFirst().getEpochSecond()));
                throw ApiException.tooManyRequests(
                        "LOGIN_RATE_LIMITED",
                        "Too many failed login attempts. Please try again later.",
                        retryAfter
                );
            }
        }
    }

    public void recordLoginFailure(String normalizedEmail) {
        if (!properties.getRateLimit().isEnabled()) {
            return;
        }
        long windowSeconds = properties.getRateLimit().getLogin().getWindowSeconds();
        Deque<Instant> deque = loginFailures.computeIfAbsent(normalizedEmail, k -> new ArrayDeque<>());
        synchronized (deque) {
            prune(deque, windowSeconds);
            deque.addLast(clock.instant());
        }
    }

    public void clearLoginFailures(String normalizedEmail) {
        loginFailures.remove(normalizedEmail);
    }

    public void checkAndRecordVoteRequest(String userId) {
        if (!properties.getRateLimit().isEnabled()) {
            return;
        }
        int maxRequests = properties.getRateLimit().getVote().getMaxRequests();
        long windowSeconds = properties.getRateLimit().getVote().getWindowSeconds();
        Deque<Instant> deque = voteRequests.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (deque) {
            prune(deque, windowSeconds);
            if (deque.size() >= maxRequests) {
                long retryAfter = Math.max(1L, windowSeconds - (clock.instant().getEpochSecond() - deque.peekFirst().getEpochSecond()));
                throw ApiException.tooManyRequests(
                        "VOTE_RATE_LIMITED",
                        "Too many voting requests. Please wait before trying again.",
                        retryAfter
                );
            }
            deque.addLast(clock.instant());
        }
    }

    private void prune(Deque<Instant> deque, long windowSeconds) {
        Instant cutoff = clock.instant().minusSeconds(windowSeconds);
        while (!deque.isEmpty() && !deque.peekFirst().isAfter(cutoff)) {
            deque.pollFirst();
        }
    }
}
