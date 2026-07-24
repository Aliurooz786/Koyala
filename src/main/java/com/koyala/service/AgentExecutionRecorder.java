package com.koyala.service;

import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.AgentRepository;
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AgentExecution record(
            UUID agentId,
            String question,
            String response,
            AgentExecutionStatus status) {
        Agent agentRef = agentRepository.getReferenceById(agentId);
        AgentExecution execution = AgentExecution.builder()
                .agent(agentRef)
                .question(question)
                .response(response)
                .status(status)
                .build();
        return agentExecutionRepository.saveAndFlush(execution);
    }
}
