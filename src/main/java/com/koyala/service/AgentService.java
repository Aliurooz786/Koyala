package com.koyala.service;

import com.koyala.common.constants.AppConstants;
import com.koyala.dto.AgentResponse;
import com.koyala.dto.CreateAgentRequest;
import com.koyala.dto.UpdateAgentRequest;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentStatus;
import com.koyala.entity.Team;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentRepository;
import com.koyala.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final AgentRepository agentRepository;
    private final TeamRepository teamRepository;

    @Transactional
    public AgentResponse createAgent(CreateAgentRequest request) {
        Team team = findTeamOrThrow(request.getTeamId());
        enforceAgentLimit(team.getId());

        Agent agent = Agent.builder()
                .team(team)
                .name(request.getName().trim())
                .description(normalizeDescription(request.getDescription()))
                .systemPrompt(request.getSystemPrompt().trim())
                .status(request.getStatus() == null ? AgentStatus.ACTIVE : request.getStatus())
                .build();

        Agent saved = agentRepository.saveAndFlush(agent);
        log.info("Created agent id={} teamId={} name={}", saved.getId(), team.getId(), saved.getName());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AgentResponse getAgent(UUID id) {
        return toResponse(findAgentOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<AgentResponse> getAgentsByTeam(UUID teamId) {
        findTeamOrThrow(teamId);
        return agentRepository.findByTeamIdOrderByCreatedAtDesc(teamId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AgentResponse updateAgent(UUID id, UpdateAgentRequest request) {
        Agent agent = findAgentOrThrow(id);
        agent.setName(request.getName().trim());
        agent.setDescription(normalizeDescription(request.getDescription()));
        agent.setSystemPrompt(request.getSystemPrompt().trim());
        agent.setStatus(request.getStatus());

        Agent saved = agentRepository.saveAndFlush(agent);
        log.info("Updated agent id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteAgent(UUID id) {
        Agent agent = findAgentOrThrow(id);
        agentRepository.delete(agent);
        log.info("Deleted agent id={}", id);
    }

    private void enforceAgentLimit(UUID teamId) {
        long count = agentRepository.countByTeamId(teamId);
        if (count >= AppConstants.MAX_AGENTS_PER_TEAM) {
            throw new ApiException(
                    ErrorCode.AGENT_LIMIT_EXCEEDED,
                    "Team cannot have more than " + AppConstants.MAX_AGENTS_PER_TEAM + " agents");
        }
    }

    private Team findTeamOrThrow(UUID teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.TEAM_NOT_FOUND,
                        "Team not found with id: " + teamId));
    }

    private Agent findAgentOrThrow(UUID id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.AGENT_NOT_FOUND,
                        "Agent not found with id: " + id));
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String trimmed = description.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private AgentResponse toResponse(Agent agent) {
        return AgentResponse.builder()
                .id(agent.getId())
                .teamId(agent.getTeam().getId())
                .name(agent.getName())
                .description(agent.getDescription())
                .systemPrompt(agent.getSystemPrompt())
                .status(agent.getStatus())
                .createdAt(agent.getCreatedAt())
                .updatedAt(agent.getUpdatedAt())
                .build();
    }
}
