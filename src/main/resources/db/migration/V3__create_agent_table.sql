-- V3__create_agent_table.sql
-- Module M3: Agent Management

CREATE TABLE agents (
    id            UUID          PRIMARY KEY,
    team_id       UUID          NOT NULL,
    name          VARCHAR(100)  NOT NULL,
    description   VARCHAR(500),
    system_prompt VARCHAR(10000) NOT NULL,
    status        VARCHAR(20)   NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_agents_team
        FOREIGN KEY (team_id) REFERENCES teams (id),
    CONSTRAINT chk_agents_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_agents_team_id ON agents (team_id);
CREATE INDEX idx_agents_created_at ON agents (created_at DESC);
CREATE INDEX idx_agents_status ON agents (status);
