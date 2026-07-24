package com.koyala.controller;

import com.koyala.dto.AgentExecutionResponse;
import com.koyala.dto.ApiResponse;
import com.koyala.dto.ExecuteAgentRequest;
import com.koyala.service.AgentExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentExecutionController {

    private final AgentExecutionService agentExecutionService;

    @PostMapping("/{agentId}/execute")
    public ResponseEntity<ApiResponse<AgentExecutionResponse>> executeAgent(
            @PathVariable UUID agentId,
            @Valid @RequestBody ExecuteAgentRequest request) {
        AgentExecutionResponse result = agentExecutionService.executeAgent(agentId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
