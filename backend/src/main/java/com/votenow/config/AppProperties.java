package com.votenow.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @Valid
    private final Jwt jwt = new Jwt();

    @NotBlank(message = "app.frontend-url must be configured")
    private String frontendUrl = "http://localhost:5173";

    @Valid
    private final Cors cors = new Cors();

    @Valid
    private final Mail mail = new Mail();

    @Valid
    private final Seed seed = new Seed();

    @Valid
    private final RateLimit rateLimit = new RateLimit();

    public Jwt getJwt() {
        return jwt;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    public void setFrontendUrl(String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    public Cors getCors() {
        return cors;
    }

    public Mail getMail() {
        return mail;
    }

    public Seed getSeed() {
        return seed;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public static class Jwt {
        @NotBlank(message = "app.jwt.secret (APP_JWT_SECRET) must be configured via env or application-local.properties")
        @Size(min = 32, message = "app.jwt.secret must be at least 32 characters")
        private String secret;

        @Min(1)
        private long ttlHours = 24;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getTtlHours() {
            return ttlHours;
        }

        public void setTtlHours(long ttlHours) {
            this.ttlHours = ttlHours;
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:5173");

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Mail {
        @NotBlank
        private String from = "no-reply@votenow.local";

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }
    }

    public static class Seed {
        private boolean enabled = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class RateLimit {
        private boolean enabled = true;
        private final Login login = new Login();
        private final Vote vote = new Vote();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Login getLogin() {
            return login;
        }

        public Vote getVote() {
            return vote;
        }

        public static class Login {
            @Min(1)
            private int maxAttempts = 5;
            @Min(1)
            private long windowSeconds = 900;

            public int getMaxAttempts() {
                return maxAttempts;
            }

            public void setMaxAttempts(int maxAttempts) {
                this.maxAttempts = maxAttempts;
            }

            public long getWindowSeconds() {
                return windowSeconds;
            }

            public void setWindowSeconds(long windowSeconds) {
                this.windowSeconds = windowSeconds;
            }
        }

        public static class Vote {
            @Min(1)
            private int maxRequests = 30;
            @Min(1)
            private long windowSeconds = 60;

            public int getMaxRequests() {
                return maxRequests;
            }

            public void setMaxRequests(int maxRequests) {
                this.maxRequests = maxRequests;
            }

            public long getWindowSeconds() {
                return windowSeconds;
            }

            public void setWindowSeconds(long windowSeconds) {
                this.windowSeconds = windowSeconds;
            }
        }
    }
}
