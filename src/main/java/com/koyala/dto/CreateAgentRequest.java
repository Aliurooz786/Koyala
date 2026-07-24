package com.koyala.dto;

import com.koyala.entity.AgentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAgentRequest {

    @NotNull(message = "Team id is required")
    private UUID teamId;

    @NotBlank(message = "Agent name is required")
    @Size(min = 3, max = 100, message = "Agent name must be between 3 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotBlank(message = "System prompt is required")
    @Size(min = 20, max = 10000, message = "System prompt must be between 20 and 10000 characters")
    private String systemPrompt;

    private AgentStatus status;
}
