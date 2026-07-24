package com.koyala.repository;

import com.koyala.entity.AgentExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AgentExecutionRepository extends JpaRepository<AgentExecution, UUID> {

    List<AgentExecution> findByAgentIdOrderByCreatedAtDesc(UUID agentId);

    List<AgentExecution> findByDiscussionIdOrderByCreatedAtAsc(UUID discussionId);

    long countByDiscussionId(UUID discussionId);
}
