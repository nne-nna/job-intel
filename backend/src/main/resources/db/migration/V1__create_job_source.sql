CREATE TABLE job_source (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    last_fetched_at TIMESTAMPTZ,
    last_status     VARCHAR(30)  NOT NULL DEFAULT 'NEVER_RUN',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);