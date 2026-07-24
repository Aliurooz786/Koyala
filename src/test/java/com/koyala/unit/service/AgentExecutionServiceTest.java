package com.koyala.unit.service;

import com.koyala.ai.LlmClient;
import com.koyala.dto.AgentExecutionResponse;
import com.koyala.dto.ExecuteAgentRequest;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.AgentStatus;
import com.koyala.entity.Team;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentRepository;
import com.koyala.service.AgentExecutionRecorder;
import com.koyala.service.AgentExecutionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgentExecutionServiceTest {

    private static final String SYSTEM_PROMPT =
            "You are a senior software architect focused on scalability and trade-offs.";
    private static final String QUESTION =
            "Should Koyala use PostgreSQL or MongoDB?";

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AgentExecutionRecorder agentExecutionRecorder;

    @Mock
    private LlmClient llmClient;

    @InjectMocks
    private AgentExecutionService agentExecutionService;

    private Agent agent;

    @BeforeEach
    void setUp() {
        Team team = Team.builder()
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
                .systemPrompt(SYSTEM_PROMPT)
                .status(AgentStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void executeAgent_agentFound_returnsSuccess() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(llmClient.complete(SYSTEM_PROMPT, QUESTION))
                .thenReturn("Prefer PostgreSQL for relational consistency.");
        when(agentExecutionRecorder.record(
                eq(agent.getId()),
                eq(QUESTION),
                eq("Prefer PostgreSQL for relational consistency."),
                eq(AgentExecutionStatus.SUCCESS)))
                .thenAnswer(invocation -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(agent)
                        .question(QUESTION)
                        .response(invocation.getArgument(2))
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build());

        AgentExecutionResponse response = agentExecutionService.executeAgent(
                agent.getId(),
                ExecuteAgentRequest.builder().question(QUESTION).build());

        assertThat(response.getAgentId()).isEqualTo(agent.getId());
        assertThat(response.getAgentName()).isEqualTo("Architect");
        assertThat(response.getQuestion()).isEqualTo(QUESTION);
        assertThat(response.getResponse()).isEqualTo("Prefer PostgreSQL for relational consistency.");
        assertThat(response.getStatus()).isEqualTo(AgentExecutionStatus.SUCCESS);
        assertThat(response.getCreatedAt()).isNotNull();
    }

    @Test
    void executeAgent_agentNotFound_throws() {
        UUID unknownId = UUID.randomUUID();
        when(agentRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agentExecutionService.executeAgent(
                unknownId,
                ExecuteAgentRequest.builder().question(QUESTION).build()))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.AGENT_NOT_FOUND));

        verify(llmClient, never()).complete(any(), any());
        verify(agentExecutionRecorder, never()).record(any(), any(), any(), any());
    }

    @Test
    void executeAgent_emptyResponse_throwsAiResponseEmpty() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(llmClient.complete(SYSTEM_PROMPT, QUESTION)).thenReturn("   ");
        when(agentExecutionRecorder.record(
                eq(agent.getId()), eq(QUESTION), isNull(), eq(AgentExecutionStatus.FAILED)))
                .thenAnswer(invocation -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(agent)
                        .question(QUESTION)
                        .status(AgentExecutionStatus.FAILED)
                        .createdAt(Instant.now())
                        .build());

        assertThatThrownBy(() -> agentExecutionService.executeAgent(
                agent.getId(),
                ExecuteAgentRequest.builder().question(QUESTION).build()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.AI_RESPONSE_EMPTY));
    }

    @Test
    void executeAgent_aiSuccess_persistsHistory() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(llmClient.complete(SYSTEM_PROMPT, QUESTION)).thenReturn("Use PostgreSQL.");
        when(agentExecutionRecorder.record(any(), any(), any(), eq(AgentExecutionStatus.SUCCESS)))
                .thenAnswer(invocation -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(agent)
                        .question(invocation.getArgument(1))
                        .response(invocation.getArgument(2))
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build());

        agentExecutionService.executeAgent(
                agent.getId(),
                ExecuteAgentRequest.builder().question(QUESTION).build());

        verify(agentExecutionRecorder).record(
                agent.getId(), QUESTION, "Use PostgreSQL.", AgentExecutionStatus.SUCCESS);
    }

    @Test
    void executeAgent_aiTimeout_mapsToAiTimeout() {
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(llmClient.complete(SYSTEM_PROMPT, QUESTION))
                .thenThrow(new ApiException(ErrorCode.LLM_UNAVAILABLE, "LLM call failed: timeout waiting"));
        when(agentExecutionRecorder.record(any(), any(), any(), eq(AgentExecutionStatus.FAILED)))
                .thenAnswer(invocation -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(agent)
                        .question(QUESTION)
                        .response(invocation.getArgument(2))
                        .status(AgentExecutionStatus.FAILED)
                        .createdAt(Instant.now())
                        .build());

        assertThatThrownBy(() -> agentExecutionService.executeAgent(
                agent.getId(),
                ExecuteAgentRequest.builder().question(QUESTION).build()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.AI_TIMEOUT));
    }
}
