-- V2__create_team_table.sql
-- Module M2: Team Management

CREATE TABLE teams (
    id          UUID         PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_teams_created_at ON teams (created_at DESC);
CREATE INDEX idx_teams_name ON teams (name);
