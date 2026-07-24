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
public class AgentExecutionResponse {

    private UUID agentId;
    private String agentName;
    private String question;
    private String response;
    private AgentExecutionStatus status;
    private Instant createdAt;
}
