CREATE TABLE job (
                     id            BIGSERIAL     PRIMARY KEY,
                     source        VARCHAR(50)   NOT NULL,
                     external_id   VARCHAR(255)  NOT NULL,
                     title         VARCHAR(500)  NOT NULL,
                     company       VARCHAR(255),
                     location      VARCHAR(255),
                     remote        BOOLEAN       NOT NULL,
                     url           VARCHAR(1000) NOT NULL,
                     description   TEXT,
                     posted_at     TIMESTAMPTZ,
                     fingerprint   VARCHAR(64)   NOT NULL,
                     first_seen_at TIMESTAMPTZ   NOT NULL,
                     last_seen_at  TIMESTAMPTZ   NOT NULL,
                     CONSTRAINT uq_job_source_external UNIQUE (source, external_id)
);

CREATE INDEX idx_job_fingerprint ON job (fingerprint);

/*
    The UNIQUE constraint is the safety net. Even if 2 copies of a message are processed t same moment,
    the database refuses a second row.
    The fingerprint is a hash of the company, title and location. When I add a second job source, it will help
    spot the same job posted on 2 sites
    
*/