package com.koyala.service;

import com.koyala.ai.LlmClient;
import com.koyala.dto.DiscussionAgentResult;
import com.koyala.dto.ExecuteDiscussionResponse;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.AgentStatus;
import com.koyala.entity.Discussion;
import com.koyala.entity.DiscussionStatus;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.AgentRepository;
import com.koyala.repository.DiscussionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

@Slf4j
@Service
public class DiscussionExecutionService {

    private final DiscussionRepository discussionRepository;
    private final AgentRepository agentRepository;
    private final AgentExecutionRepository agentExecutionRepository;
    private final AgentExecutionRecorder agentExecutionRecorder;
    private final DiscussionService discussionService;
    private final LlmClient llmClient;
    private final Executor agentTaskExecutor;

    public DiscussionExecutionService(
            DiscussionRepository discussionRepository,
            AgentRepository agentRepository,
            AgentExecutionRepository agentExecutionRepository,
            AgentExecutionRecorder agentExecutionRecorder,
            DiscussionService discussionService,
            LlmClient llmClient,
            @Qualifier("agentTaskExecutor") Executor agentTaskExecutor) {
        this.discussionRepository = discussionRepository;
        this.agentRepository = agentRepository;
        this.agentExecutionRepository = agentExecutionRepository;
        this.agentExecutionRecorder = agentExecutionRecorder;
        this.discussionService = discussionService;
        this.llmClient = llmClient;
        this.agentTaskExecutor = agentTaskExecutor;
    }

    /**
     * Validates discussion, kicks off parallel agent execution asynchronously,
     * and returns PROCESSING immediately (API contract).
     */
    public ExecuteDiscussionResponse executeDiscussion(UUID discussionId) {
        Discussion discussion = prepareExecution(discussionId);
        List<Agent> activeAgents;
        try {
            activeAgents = loadActiveAgents(discussion.getTeam().getId());
        } catch (ApiException ex) {
            if (ex.getErrorCode() == ErrorCode.NO_ACTIVE_AGENTS) {
                discussionService.markFailed(discussionId, "No active agents available for execution");
            }
            throw ex;
        }

        String userPrompt = buildUserPrompt(discussion);
        CompletableFuture.runAsync(
                () -> runAgentsAndFinalize(discussionId, activeAgents, userPrompt),
                agentTaskExecutor);

        return ExecuteDiscussionResponse.builder()
                .discussionId(discussionId)
                .status(DiscussionStatus.PROCESSING)
                .build();
    }

    /**
     * Synchronous execution for tests and internal callers that need terminal status.
     */
    public ExecuteDiscussionResponse executeDiscussionSync(UUID discussionId) {
        Discussion discussion = prepareExecution(discussionId);
        List<Agent> activeAgents;
        try {
            activeAgents = loadActiveAgents(discussion.getTeam().getId());
        } catch (ApiException ex) {
            if (ex.getErrorCode() == ErrorCode.NO_ACTIVE_AGENTS) {
                discussionService.markFailed(discussionId, "No active agents available for execution");
            }
            throw ex;
        }
        String userPrompt = buildUserPrompt(discussion);
        return runAgentsAndFinalize(discussionId, activeAgents, userPrompt);
    }

    private Discussion prepareExecution(UUID discussionId) {
        Discussion discussion = findDiscussionOrThrow(discussionId);

        if (discussion.getStatus() != DiscussionStatus.PROCESSING) {
            throw new ApiException(
                    ErrorCode.DISCUSSION_INVALID_STATE,
                    "Discussion must be in PROCESSING status to execute. Current: "
                            + discussion.getStatus());
        }

        if (agentExecutionRepository.countByDiscussionId(discussionId) > 0) {
            throw new ApiException(
                    ErrorCode.DISCUSSION_INVALID_STATE,
                    "Discussion already has agent executions");
        }

        return discussion;
    }

    private List<Agent> loadActiveAgents(UUID teamId) {
        List<Agent> activeAgents = agentRepository
                .findByTeamIdAndStatusOrderByCreatedAtAsc(teamId, AgentStatus.ACTIVE);
        if (activeAgents.isEmpty()) {
            throw new ApiException(
                    ErrorCode.NO_ACTIVE_AGENTS,
                    "Team has no ACTIVE agents to execute");
        }
        return activeAgents;
    }

    private ExecuteDiscussionResponse runAgentsAndFinalize(
            UUID discussionId,
            List<Agent> activeAgents,
            String userPrompt) {

        List<CompletableFuture<DiscussionAgentResult>> futures = activeAgents.stream()
                .map(agent -> CompletableFuture.supplyAsync(
                        () -> executeAgentSafely(agent, discussionId, userPrompt),
                        agentTaskExecutor))
                .toList();

        List<DiscussionAgentResult> results = new ArrayList<>();
        for (CompletableFuture<DiscussionAgentResult> future : futures) {
            try {
                results.add(future.join());
            } catch (CompletionException ex) {
                log.error("Unexpected agent future failure for discussionId={}", discussionId, ex);
                results.add(DiscussionAgentResult.builder()
                        .status(AgentExecutionStatus.FAILED)
                        .response(ex.getMessage())
                        .build());
            }
        }

        long successCount = results.stream()
                .filter(r -> r.getStatus() == AgentExecutionStatus.SUCCESS)
                .count();
        long failureCount = results.size() - successCount;

        try {
            if (successCount == 0) {
                discussionService.markFailed(
                        discussionId,
                        "All " + failureCount + " agent executions failed");
            } else if (failureCount > 0) {
                discussionService.markCompletedWithWarnings(
                        discussionId,
                        failureCount + " of " + results.size() + " agents failed");
            } else {
                discussionService.markCompleted(discussionId);
            }
        } catch (Exception ex) {
            log.error("Failed to finalize discussion status id={}", discussionId, ex);
        }

        DiscussionStatus finalStatus = findDiscussionOrThrow(discussionId).getStatus();
        log.info("Discussion execution finished id={} status={} success={} failed={}",
                discussionId, finalStatus, successCount, failureCount);

        return ExecuteDiscussionResponse.builder()
                .discussionId(discussionId)
                .status(finalStatus)
                .build();
    }

    private DiscussionAgentResult executeAgentSafely(Agent agent, UUID discussionId, String userPrompt) {
        try {
            String aiResponse = llmClient.complete(agent.getSystemPrompt(), userPrompt);

            if (aiResponse == null || aiResponse.isBlank()) {
                AgentExecution failed = agentExecutionRecorder.record(
                        agent.getId(),
                        discussionId,
                        userPrompt,
                        null,
                        AgentExecutionStatus.FAILED);
                return DiscussionAgentResult.builder()
                        .agentId(agent.getId())
                        .agentName(agent.getName())
                        .status(AgentExecutionStatus.FAILED)
                        .response(null)
                        .createdAt(failed.getCreatedAt())
                        .build();
            }

            AgentExecution saved = agentExecutionRecorder.record(
                    agent.getId(),
                    discussionId,
                    userPrompt,
                    aiResponse.trim(),
                    AgentExecutionStatus.SUCCESS);

            return DiscussionAgentResult.builder()
                    .agentId(agent.getId())
                    .agentName(agent.getName())
                    .status(AgentExecutionStatus.SUCCESS)
                    .response(saved.getResponse())
                    .createdAt(saved.getCreatedAt())
                    .build();
        } catch (Exception ex) {
            log.warn("Agent execution failed agentId={} discussionId={}: {}",
                    agent.getId(), discussionId, ex.getMessage());
            try {
                AgentExecution failed = agentExecutionRecorder.record(
                        agent.getId(),
                        discussionId,
                        userPrompt,
                        truncate(ex.getMessage(), 4000),
                        AgentExecutionStatus.FAILED);
                return DiscussionAgentResult.builder()
                        .agentId(agent.getId())
                        .agentName(agent.getName())
                        .status(AgentExecutionStatus.FAILED)
                        .response(failed.getResponse())
                        .createdAt(failed.getCreatedAt())
                        .build();
            } catch (Exception persistEx) {
                log.error("Failed to persist failed execution agentId={}", agent.getId(), persistEx);
                return DiscussionAgentResult.builder()
                        .agentId(agent.getId())
                        .agentName(agent.getName())
                        .status(AgentExecutionStatus.FAILED)
                        .response(ex.getMessage())
                        .build();
            }
        }
    }

    private String buildUserPrompt(Discussion discussion) {
        return """
                Topic: %s

                Question: %s
                """.formatted(discussion.getTopic(), discussion.getQuestion()).trim();
    }

    private Discussion findDiscussionOrThrow(UUID discussionId) {
        return discussionRepository.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.DISCUSSION_NOT_FOUND,
                        "Discussion not found with id: " + discussionId));
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
