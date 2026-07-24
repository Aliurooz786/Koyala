package com.koyala.dto;

import com.koyala.entity.AgentExecutionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionAgentResult {

    private UUID agentId;
    private String agentName;
    private AgentExecutionStatus status;
    private String response;
    private Instant createdAt;
}
