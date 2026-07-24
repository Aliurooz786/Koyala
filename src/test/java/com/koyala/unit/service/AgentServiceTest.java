package com.koyala.unit.service;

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
import com.koyala.service.AgentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    private static final String VALID_PROMPT =
            "You are a senior software architect focused on scalability and trade-offs.";

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private TeamRepository teamRepository;

    @InjectMocks
    private AgentService agentService;

    private Team team;
    private Agent agent;

    @BeforeEach
    void setUp() {
        team = Team.builder()
                .id(UUID.randomUUID())
                .name("Engineering Council")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        agent = Agent.builder()
                .id(UUID.randomUUID())
                .team(team)
                .name("Architect")
                .description("System Design Expert")
                .systemPrompt(VALID_PROMPT)
                .status(AgentStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void createAgent_persistsUnderTeam() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(agentRepository.countByTeamId(team.getId())).thenReturn(0L);
        when(agentRepository.saveAndFlush(any(Agent.class))).thenAnswer(invocation -> {
            Agent saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            saved.setCreatedAt(Instant.now());
            saved.setUpdatedAt(Instant.now());
            return saved;
        });

        CreateAgentRequest request = CreateAgentRequest.builder()
                .teamId(team.getId())
                .name("Architect")
                .description("System Design Expert")
                .systemPrompt(VALID_PROMPT)
                .build();

        AgentResponse response = agentService.createAgent(request);

        assertThat(response.getName()).isEqualTo("Architect");
        assertThat(response.getTeamId()).isEqualTo(team.getId());
        assertThat(response.getStatus()).isEqualTo(AgentStatus.ACTIVE);
        verify(agentRepository).saveAndFlush(any(Agent.class));
    }

    @Test
    void createAgent_invalidTeam_throwsNotFound() {
        UUID unknownTeamId = UUID.randomUUID();
        when(teamRepository.findById(unknownTeamId)).thenReturn(Optional.empty());

        CreateAgentRequest request = CreateAgentRequest.builder()
                .teamId(unknownTeamId)
                .name("Architect")
                .systemPrompt(VALID_PROMPT)
                .build();

        assertThatThrownBy(() -> agentService.createAgent(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.TEAM_NOT_FOUND));
    }

    @Test
    void createAgent_limitExceeded_throws() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(agentRepository.countByTeamId(team.getId()))
                .thenReturn((long) AppConstants.MAX_AGENTS_PER_TEAM);

        CreateAgentRequest request = CreateAgentRequest.builder()
                .teamId(team.getId())
                .name("Extra Agent")
                .systemPrompt(VALID_PROMPT)
                .build();

        assertThatThrownBy(() -> agentService.createAgent(request))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.AGENT_LIMIT_EXCEEDED));
    }

    @Test
    void getAgent_returnsAgent() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));

        AgentResponse response = agentService.getAgent(agent.getId());

        assertThat(response.getId()).isEqualTo(agent.getId());
        assertThat(response.getSystemPrompt()).isEqualTo(VALID_PROMPT);
    }

    @Test
    void getAgent_unknownId_throwsNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(agentRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agentService.getAgent(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.AGENT_NOT_FOUND));
    }

    @Test
    void getAgentsByTeam_returnsList() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(agentRepository.findByTeamIdOrderByCreatedAtDesc(team.getId()))
                .thenReturn(List.of(agent));

        List<AgentResponse> agents = agentService.getAgentsByTeam(team.getId());

        assertThat(agents).hasSize(1);
        assertThat(agents.getFirst().getName()).isEqualTo("Architect");
    }

    @Test
    void updateAgent_updatesFields() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(agentRepository.saveAndFlush(any(Agent.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateAgentRequest request = UpdateAgentRequest.builder()
                .name("Backend Engineer")
                .description("API specialist")
                .systemPrompt("You are a senior backend engineer focused on Spring Boot APIs.")
                .status(AgentStatus.INACTIVE)
                .build();

        AgentResponse response = agentService.updateAgent(agent.getId(), request);

        assertThat(response.getName()).isEqualTo("Backend Engineer");
        assertThat(response.getStatus()).isEqualTo(AgentStatus.INACTIVE);
    }

    @Test
    void deleteAgent_removesEntity() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));

        agentService.deleteAgent(agent.getId());

        verify(agentRepository).delete(agent);
    }
}
