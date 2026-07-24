-- V6__add_discussion_id_to_agent_executions.sql
-- Module: Multi-Agent Discussion Execution
-- Reuses agent_executions; links rows to discussions when executed in a discussion context.

ALTER TABLE agent_executions
    ADD COLUMN discussion_id UUID;

ALTER TABLE agent_executions
    ADD CONSTRAINT fk_agent_executions_discussion
        FOREIGN KEY (discussion_id) REFERENCES discussions (id);

CREATE INDEX idx_agent_executions_discussion_id
    ON agent_executions (discussion_id);
