package com.koyala.repository;

import com.koyala.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AgentRepository extends JpaRepository<Agent, UUID> {

    List<Agent> findByTeamIdOrderByCreatedAtDesc(UUID teamId);

    long countByTeamId(UUID teamId);
}
