package com.koyala.service;

import com.koyala.ai.LlmClient;
import com.koyala.dto.AgentExecutionResponse;
import com.koyala.dto.ExecuteAgentRequest;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentExecutionService {

    private final AgentRepository agentRepository;
    private final AgentExecutionRecorder agentExecutionRecorder;
    private final LlmClient llmClient;

    @Transactional
    public AgentExecutionResponse executeAgent(UUID agentId, ExecuteAgentRequest request) {
        Agent agent = findAgentOrThrow(agentId);
        String question = request.getQuestion().trim();

        try {
            String aiResponse = llmClient.complete(agent.getSystemPrompt(), question);

            if (aiResponse == null || aiResponse.isBlank()) {
                AgentExecution failed = agentExecutionRecorder.record(
                        agent.getId(), question, null, AgentExecutionStatus.FAILED);
                log.warn("Empty AI response for agentId={} executionId={}", agentId, failed.getId());
                throw new ApiException(
                        ErrorCode.AI_RESPONSE_EMPTY,
                        "AI returned an empty response");
            }

            AgentExecution saved = agentExecutionRecorder.record(
                    agent.getId(), question, aiResponse.trim(), AgentExecutionStatus.SUCCESS);
            log.info("Executed agent id={} executionId={} status=SUCCESS", agentId, saved.getId());
            return toResponse(agent, saved);
        } catch (ApiException ex) {
            if (ex.getErrorCode() != ErrorCode.AI_RESPONSE_EMPTY) {
                recordFailureQuietly(agent.getId(), question, ex.getMessage());
            }
            throw mapAiException(ex);
        } catch (Exception ex) {
            recordFailureQuietly(agent.getId(), question, ex.getMessage());
            log.error("Unexpected failure executing agent id={}", agentId, ex);
            throw new ApiException(
                    ErrorCode.INTERNAL_SERVER_ERROR,
                    "Failed to execute agent",
                    ex);
        }
    }

    private Agent findAgentOrThrow(UUID agentId) {
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.AGENT_NOT_FOUND,
                        "Agent not found with id: " + agentId));
    }

    private void recordFailureQuietly(UUID agentId, String question, String response) {
        try {
            agentExecutionRecorder.record(
                    agentId, question, truncate(response, 4000), AgentExecutionStatus.FAILED);
        } catch (Exception persistEx) {
            log.error("Failed to persist agent execution history for agentId={}", agentId, persistEx);
        }
    }

    private ApiException mapAiException(ApiException ex) {
        if (ex.getErrorCode() == ErrorCode.AI_TIMEOUT
                || ex.getErrorCode() == ErrorCode.AI_RESPONSE_EMPTY
                || ex.getErrorCode() == ErrorCode.INVALID_REQUEST
                || ex.getErrorCode() == ErrorCode.AGENT_NOT_FOUND
                || ex.getErrorCode() == ErrorCode.INTERNAL_SERVER_ERROR) {
            return ex;
        }

        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (message.contains("timeout") || message.contains("timed out")) {
            return new ApiException(ErrorCode.AI_TIMEOUT, "AI request timed out", ex);
        }

        return new ApiException(ErrorCode.AGENT_EXECUTION_FAILED, ex.getMessage(), ex);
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

    private AgentExecutionResponse toResponse(Agent agent, AgentExecution execution) {
        return AgentExecutionResponse.builder()
                .agentId(agent.getId())
                .agentName(agent.getName())
                .question(execution.getQuestion())
                .response(execution.getResponse())
                .status(execution.getStatus())
                .createdAt(execution.getCreatedAt())
                .build();
    }
}
