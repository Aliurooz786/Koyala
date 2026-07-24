-- V4__create_agent_execution_table.sql
-- Module: Single Agent Execution

CREATE TABLE agent_executions (
    id         UUID          PRIMARY KEY,
    agent_id   UUID          NOT NULL,
    question   VARCHAR(5000) NOT NULL,
    response   TEXT,
    status     VARCHAR(20)   NOT NULL,
    created_at TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_agent_executions_agent
        FOREIGN KEY (agent_id) REFERENCES agents (id),
    CONSTRAINT chk_agent_executions_status
        CHECK (status IN ('SUCCESS', 'FAILED'))
);

CREATE INDEX idx_agent_executions_agent_id ON agent_executions (agent_id);
CREATE INDEX idx_agent_executions_created_at ON agent_executions (created_at DESC);
CREATE INDEX idx_agent_executions_status ON agent_executions (status);
