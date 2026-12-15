package com.votenow.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;

@RestController
@Tag(name = "Health", description = "System and database health checks")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public HealthController(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    public record HealthResponse(String status, String database, Instant timestampUtc) {
    }

    @GetMapping({"/api/health", "/api/v1/health"})
    @Operation(summary = "Check backend service and database connectivity")
    public ResponseEntity<HealthResponse> health() {
        Instant now = clock.instant();
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (result != null && result == 1) {
                return ResponseEntity.ok(new HealthResponse("UP", "UP", now));
            }
        } catch (Exception ignored) {
            // fall through to degraded response
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new HealthResponse("DEGRADED", "DOWN", now));
    }
}
