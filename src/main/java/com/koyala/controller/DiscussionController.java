package com.koyala.controller;

import com.koyala.dto.ApiResponse;
import com.koyala.dto.DiscussionResponse;
import com.koyala.dto.DiscussionSummaryResponse;
import com.koyala.dto.ExecuteDiscussionResponse;
import com.koyala.dto.StartDiscussionRequest;
import com.koyala.service.DiscussionExecutionService;
import com.koyala.service.DiscussionService;
import com.koyala.service.DiscussionSummaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/discussions")
@RequiredArgsConstructor
public class DiscussionController {

    private final DiscussionService discussionService;
    private final DiscussionExecutionService discussionExecutionService;
    private final DiscussionSummaryService discussionSummaryService;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<DiscussionResponse>> startDiscussion(
            @Valid @RequestBody StartDiscussionRequest request) {
        DiscussionResponse created = discussionService.startDiscussion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{discussionId}/execute")
    public ResponseEntity<ApiResponse<ExecuteDiscussionResponse>> executeDiscussion(
            @PathVariable UUID discussionId) {
        ExecuteDiscussionResponse result = discussionExecutionService.executeDiscussion(discussionId);
        return ResponseEntity.accepted().body(ApiResponse.ok(result));
    }

    @PostMapping("/{discussionId}/summary")
    public ResponseEntity<ApiResponse<DiscussionSummaryResponse>> generateSummary(
            @PathVariable UUID discussionId) {
        DiscussionSummaryResponse summary = discussionSummaryService.generateSummary(discussionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(summary));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<DiscussionResponse>>> getHistory(
            @RequestParam(required = false) UUID teamId) {
        return ResponseEntity.ok(ApiResponse.ok(discussionService.getHistory(teamId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscussionResponse>> getDiscussion(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(discussionService.getDiscussion(id)));
    }
}
