-- V7__create_discussion_summary_table.sql
-- Module: Discussion Summary Engine

CREATE TABLE discussion_summaries (
    id               UUID          PRIMARY KEY,
    discussion_id    UUID          NOT NULL,
    summary          TEXT          NOT NULL,
    recommendations  TEXT          NOT NULL,
    risks            TEXT          NOT NULL,
    action_items     TEXT          NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_discussion_summaries_discussion_id UNIQUE (discussion_id),
    CONSTRAINT fk_discussion_summaries_discussion
        FOREIGN KEY (discussion_id) REFERENCES discussions (id)
);

CREATE INDEX idx_discussion_summaries_created_at
    ON discussion_summaries (created_at DESC);
