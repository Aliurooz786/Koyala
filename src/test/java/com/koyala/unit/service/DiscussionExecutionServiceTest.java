package com.koyala.unit.service;

import com.koyala.ai.LlmClient;
import com.koyala.dto.DiscussionResponse;
import com.koyala.dto.ExecuteDiscussionResponse;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.AgentStatus;
import com.koyala.entity.Discussion;
import com.koyala.entity.DiscussionMode;
import com.koyala.entity.DiscussionStatus;
import com.koyala.entity.Team;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.AgentRepository;
import com.koyala.repository.DiscussionRepository;
import com.koyala.service.AgentExecutionRecorder;
import com.koyala.service.DiscussionExecutionService;
import com.koyala.service.DiscussionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscussionExecutionServiceTest {

    @Mock
    private DiscussionRepository discussionRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AgentExecutionRepository agentExecutionRepository;

    @Mock
    private AgentExecutionRecorder agentExecutionRecorder;

    @Mock
    private DiscussionService discussionService;

    @Mock
    private LlmClient llmClient;

    private DiscussionExecutionService discussionExecutionService;

    private Team team;
    private Discussion discussion;
    private Agent architect;
    private Agent qa;

    @BeforeEach
    void setUp() {
        Executor directExecutor = Runnable::run;
        discussionExecutionService = new DiscussionExecutionService(
                discussionRepository,
                agentRepository,
                agentExecutionRepository,
                agentExecutionRecorder,
                discussionService,
                llmClient,
                directExecutor);

        team = Team.builder()
                .id(UUID.randomUUID())
                .name("Architecture Council")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        discussion = Discussion.builder()
                .id(UUID.randomUUID())
                .team(team)
                .topic("Koyala MVP")
                .question("Design MVP architecture for Koyala.")
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.PROCESSING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        architect = Agent.builder()
                .id(UUID.randomUUID())
                .team(team)
                .name("Architect")
                .systemPrompt("You are a senior software architect focused on scalable system design.")
                .status(AgentStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        qa = Agent.builder()
                .id(UUID.randomUUID())
                .team(team)
                .name("QA")
                .systemPrompt("You are a senior QA engineer focused on risks and test strategy.")
                .status(AgentStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void executeDiscussion_notFound_throws() {
        UUID unknownId = UUID.randomUUID();
        when(discussionRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> discussionExecutionService.executeDiscussionSync(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.DISCUSSION_NOT_FOUND));
    }

    @Test
    void executeDiscussion_noActiveAgents_throws() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.countByDiscussionId(discussion.getId())).thenReturn(0L);
        when(agentRepository.findByTeamIdAndStatusOrderByCreatedAtAsc(team.getId(), AgentStatus.ACTIVE))
                .thenReturn(List.of());
        when(discussionService.markFailed(eq(discussion.getId()), anyString()))
                .thenReturn(DiscussionResponse.builder().status(DiscussionStatus.FAILED).build());

        assertThatThrownBy(() -> discussionExecutionService.executeDiscussionSync(discussion.getId()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.NO_ACTIVE_AGENTS));

        verify(discussionService).markFailed(eq(discussion.getId()), anyString());
    }

    @Test
    void executeDiscussion_allAgentsSucceed_marksCompleted() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.countByDiscussionId(discussion.getId())).thenReturn(0L);
        when(agentRepository.findByTeamIdAndStatusOrderByCreatedAtAsc(team.getId(), AgentStatus.ACTIVE))
                .thenReturn(List.of(architect, qa));
        when(llmClient.complete(anyString(), anyString())).thenReturn("Architecture advice");
        when(agentExecutionRecorder.record(any(), any(), anyString(), anyString(), eq(AgentExecutionStatus.SUCCESS)))
                .thenAnswer(inv -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .question(inv.getArgument(2))
                        .response(inv.getArgument(3))
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build());
        when(discussionService.markCompleted(discussion.getId()))
                .thenReturn(DiscussionResponse.builder().status(DiscussionStatus.COMPLETED).build());

        Discussion completed = Discussion.builder()
                .id(discussion.getId())
                .team(team)
                .topic(discussion.getTopic())
                .question(discussion.getQuestion())
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.COMPLETED)
                .createdAt(discussion.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
        when(discussionRepository.findById(discussion.getId()))
                .thenReturn(Optional.of(discussion), Optional.of(completed));

        ExecuteDiscussionResponse response =
                discussionExecutionService.executeDiscussionSync(discussion.getId());

        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.COMPLETED);
        verify(discussionService).markCompleted(discussion.getId());
        verify(discussionService, never()).markCompletedWithWarnings(any(), any());
        verify(discussionService, never()).markFailed(any(), any());
    }

    @Test
    void executeDiscussion_partialFailure_marksCompletedWithWarnings() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.countByDiscussionId(discussion.getId())).thenReturn(0L);
        when(agentRepository.findByTeamIdAndStatusOrderByCreatedAtAsc(team.getId(), AgentStatus.ACTIVE))
                .thenReturn(List.of(architect, qa));
        when(llmClient.complete(eq(architect.getSystemPrompt()), anyString()))
                .thenReturn("Architect response");
        when(llmClient.complete(eq(qa.getSystemPrompt()), anyString()))
                .thenThrow(new ApiException(ErrorCode.AI_TIMEOUT, "timeout"));
        when(agentExecutionRecorder.record(
                eq(architect.getId()), eq(discussion.getId()), anyString(), anyString(),
                eq(AgentExecutionStatus.SUCCESS)))
                .thenAnswer(inv -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .response(inv.getArgument(3))
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build());
        when(agentExecutionRecorder.record(
                eq(qa.getId()), eq(discussion.getId()), anyString(), anyString(),
                eq(AgentExecutionStatus.FAILED)))
                .thenAnswer(inv -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(qa)
                        .response(inv.getArgument(3))
                        .status(AgentExecutionStatus.FAILED)
                        .createdAt(Instant.now())
                        .build());
        when(discussionService.markCompletedWithWarnings(eq(discussion.getId()), anyString()))
                .thenReturn(DiscussionResponse.builder()
                        .status(DiscussionStatus.COMPLETED_WITH_WARNINGS)
                        .build());

        Discussion warned = Discussion.builder()
                .id(discussion.getId())
                .team(team)
                .topic(discussion.getTopic())
                .question(discussion.getQuestion())
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.COMPLETED_WITH_WARNINGS)
                .createdAt(discussion.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
        when(discussionRepository.findById(discussion.getId()))
                .thenReturn(Optional.of(discussion), Optional.of(warned));

        ExecuteDiscussionResponse response =
                discussionExecutionService.executeDiscussionSync(discussion.getId());

        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.COMPLETED_WITH_WARNINGS);
        verify(discussionService).markCompletedWithWarnings(eq(discussion.getId()), anyString());
    }

    @Test
    void executeDiscussion_allFail_marksFailed() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.countByDiscussionId(discussion.getId())).thenReturn(0L);
        when(agentRepository.findByTeamIdAndStatusOrderByCreatedAtAsc(team.getId(), AgentStatus.ACTIVE))
                .thenReturn(List.of(architect));
        when(llmClient.complete(anyString(), anyString()))
                .thenThrow(new ApiException(ErrorCode.LLM_UNAVAILABLE, "down"));
        when(agentExecutionRecorder.record(
                any(), any(), anyString(), anyString(), eq(AgentExecutionStatus.FAILED)))
                .thenAnswer(inv -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .response(inv.getArgument(3))
                        .status(AgentExecutionStatus.FAILED)
                        .createdAt(Instant.now())
                        .build());
        when(discussionService.markFailed(eq(discussion.getId()), anyString()))
                .thenReturn(DiscussionResponse.builder().status(DiscussionStatus.FAILED).build());

        Discussion failed = Discussion.builder()
                .id(discussion.getId())
                .team(team)
                .topic(discussion.getTopic())
                .question(discussion.getQuestion())
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.FAILED)
                .createdAt(discussion.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
        when(discussionRepository.findById(discussion.getId()))
                .thenReturn(Optional.of(discussion), Optional.of(failed));

        ExecuteDiscussionResponse response =
                discussionExecutionService.executeDiscussionSync(discussion.getId());

        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.FAILED);
        verify(discussionService).markFailed(eq(discussion.getId()), anyString());
    }

    @Test
    void executeDiscussion_async_returnsProcessing() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.countByDiscussionId(discussion.getId())).thenReturn(0L);
        when(agentRepository.findByTeamIdAndStatusOrderByCreatedAtAsc(team.getId(), AgentStatus.ACTIVE))
                .thenReturn(List.of(architect));
        when(llmClient.complete(anyString(), anyString())).thenReturn("ok");
        when(agentExecutionRecorder.record(any(), any(), anyString(), anyString(), eq(AgentExecutionStatus.SUCCESS)))
                .thenAnswer(inv -> AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .response("ok")
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build());
        when(discussionService.markCompleted(discussion.getId()))
                .thenReturn(DiscussionResponse.builder().status(DiscussionStatus.COMPLETED).build());

        ExecuteDiscussionResponse response =
                discussionExecutionService.executeDiscussion(discussion.getId());

        assertThat(response.getDiscussionId()).isEqualTo(discussion.getId());
        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.PROCESSING);
    }
}
