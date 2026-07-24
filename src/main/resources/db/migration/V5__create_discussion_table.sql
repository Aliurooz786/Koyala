-- V5__create_discussion_table.sql
-- Module: Discussion Lifecycle

CREATE TABLE discussions (
    id               UUID          PRIMARY KEY,
    team_id          UUID          NOT NULL,
    topic            VARCHAR(200)  NOT NULL,
    question         VARCHAR(5000) NOT NULL,
    discussion_mode  VARCHAR(30)   NOT NULL,
    status           VARCHAR(40)   NOT NULL,
    warnings         TEXT,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_discussions_team
        FOREIGN KEY (team_id) REFERENCES teams (id),
    CONSTRAINT chk_discussions_mode
        CHECK (discussion_mode IN ('INDEPENDENT')),
    CONSTRAINT chk_discussions_status
        CHECK (status IN (
            'CREATED',
            'PROCESSING',
            'COMPLETED',
            'COMPLETED_WITH_WARNINGS',
            'FAILED'
        ))
);

CREATE INDEX idx_discussions_team_id ON discussions (team_id);
CREATE INDEX idx_discussions_created_at ON discussions (created_at DESC);
CREATE INDEX idx_discussions_status ON discussions (status);
CREATE INDEX idx_discussions_topic ON discussions (topic);
