package com.koyala.service;

import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.Discussion;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.AgentRepository;
import com.koyala.repository.DiscussionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Persists execution history in an independent transaction so FAILED records
 * survive when the outer execute call throws.
 */
@Component
@RequiredArgsConstructor
public class AgentExecutionRecorder {

    private final AgentExecutionRepository agentExecutionRepository;
    private final AgentRepository agentRepository;
    private final DiscussionRepository discussionRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AgentExecution record(
            UUID agentId,
            String question,
            String response,
            AgentExecutionStatus status) {
        return record(agentId, null, question, response, status);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AgentExecution record(
            UUID agentId,
            UUID discussionId,
            String question,
            String response,
            AgentExecutionStatus status) {
        Agent agentRef = agentRepository.getReferenceById(agentId);
        Discussion discussionRef = discussionId == null
                ? null
                : discussionRepository.getReferenceById(discussionId);

        AgentExecution execution = AgentExecution.builder()
                .agent(agentRef)
                .discussion(discussionRef)
                .question(question)
                .response(response)
                .status(status)
                .build();
        return agentExecutionRepository.saveAndFlush(execution);
    }
}
