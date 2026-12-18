-- VoteNow (Let'sVote) MVP v1 Initial Schema
-- All timestamps stored as UTC (TIMESTAMPTZ)

CREATE TABLE users (
    id                UUID PRIMARY KEY,
    email             VARCHAR(254) NOT NULL,
    display_name      VARCHAR(100) NOT NULL,
    password_hash     VARCHAR(255) NOT NULL,
    platform_role     VARCHAR(20)  NOT NULL,
    status            VARCHAR(30)  NOT NULL,
    email_verified_at TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (platform_role IN ('USER', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED'))
);

CREATE TABLE email_verification_tokens (
    id             UUID PRIMARY KEY,
    user_id        UUID        NOT NULL REFERENCES users(id),
    token_hash     VARCHAR(64) NOT NULL,
    expires_at     TIMESTAMPTZ NOT NULL,
    used_at        TIMESTAMPTZ,
    invalidated_at TIMESTAMPTZ,
    created_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_evt_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_evt_user_id ON email_verification_tokens (user_id);

CREATE TABLE auth_sessions (
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users(id),
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_auth_sessions_user_id ON auth_sessions (user_id);

CREATE TABLE organizations (
    id          UUID PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    description VARCHAR(1000),
    created_by  UUID          NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ   NOT NULL,
    updated_at  TIMESTAMPTZ   NOT NULL
);

CREATE TABLE organization_members (
    id              UUID PRIMARY KEY,
    organization_id UUID        NOT NULL REFERENCES organizations(id),
    user_id         UUID        NOT NULL REFERENCES users(id),
    role            VARCHAR(20) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_org_member UNIQUE (organization_id, user_id),
    CONSTRAINT chk_org_member_role CHECK (role IN ('OWNER', 'ORGANIZER'))
);

CREATE INDEX idx_org_members_user_id ON organization_members (user_id);

CREATE TABLE campaigns (
    id                UUID PRIMARY KEY,
    organization_id   UUID         NOT NULL REFERENCES organizations(id),
    title             VARCHAR(120) NOT NULL,
    slug              VARCHAR(80)  NOT NULL,
    description       VARCHAR(5000),
    start_at          TIMESTAMPTZ  NOT NULL,
    end_at            TIMESTAMPTZ  NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    result_visibility VARCHAR(20)  NOT NULL DEFAULT 'LIVE',
    version           BIGINT       NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_campaign_org_slug UNIQUE (organization_id, slug),
    CONSTRAINT chk_campaign_window CHECK (end_at > start_at),
    CONSTRAINT chk_campaign_status CHECK (status IN ('DRAFT', 'SCHEDULED', 'ACTIVE', 'PAUSED', 'ENDED', 'ARCHIVED')),
    CONSTRAINT chk_campaign_visibility CHECK (result_visibility IN ('LIVE', 'AFTER_END', 'HIDDEN'))
);

CREATE INDEX idx_campaigns_status_dates ON campaigns (status, start_at, end_at);

CREATE TABLE categories (
    id              UUID PRIMARY KEY,
    campaign_id     UUID         NOT NULL REFERENCES campaigns(id),
    name            VARCHAR(80)  NOT NULL,
    normalized_name VARCHAR(80)  NOT NULL,
    description     VARCHAR(500),
    display_order   INTEGER      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_category_campaign_norm_name UNIQUE (campaign_id, normalized_name),
    CONSTRAINT chk_category_order CHECK (display_order >= 0)
);

CREATE TABLE entries (
    id          UUID PRIMARY KEY,
    campaign_id UUID         NOT NULL REFERENCES campaigns(id),
    category_id UUID         REFERENCES categories(id),
    title       VARCHAR(150) NOT NULL,
    slug        VARCHAR(80)  NOT NULL,
    description VARCHAR(5000),
    media_url   VARCHAR(2048),
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_entry_campaign_slug UNIQUE (campaign_id, slug),
    CONSTRAINT chk_entry_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'UNPUBLISHED'))
);

CREATE INDEX idx_entries_campaign_status ON entries (campaign_id, status);
CREATE INDEX idx_entries_category_id ON entries (category_id);

-- Strict 3NF votes table: Campaign is uniquely determined by entries.campaign_id
CREATE TABLE votes (
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users(id),
    entry_id   UUID        NOT NULL REFERENCES entries(id),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_vote_user_entry UNIQUE (user_id, entry_id)
);

CREATE INDEX idx_votes_entry_id ON votes (entry_id);

CREATE TABLE audit_logs (
    id            UUID PRIMARY KEY,
    actor_user_id UUID        NOT NULL REFERENCES users(id),
    action        VARCHAR(50) NOT NULL,
    target_type   VARCHAR(40) NOT NULL,
    target_id     UUID        NOT NULL,
    outcome       VARCHAR(20) NOT NULL,
    reason        VARCHAR(500),
    metadata_json TEXT,
    created_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_audit_created_at ON audit_logs (created_at DESC);
CREATE INDEX idx_audit_action ON audit_logs (action);
CREATE INDEX idx_audit_actor ON audit_logs (actor_user_id);
