package com.koyala.dto;

import com.koyala.entity.AgentStatus;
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
public class AgentResponse {

    private UUID id;
    private UUID teamId;
    private String name;
    private String description;
    private String systemPrompt;
    private AgentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
