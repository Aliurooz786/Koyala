package com.koyala.service;

import com.koyala.dto.DiscussionAgentResult;
import com.koyala.dto.DiscussionResponse;
import com.koyala.dto.DiscussionSummaryResponse;
import com.koyala.dto.StartDiscussionRequest;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.Discussion;
import com.koyala.entity.DiscussionMode;
import com.koyala.entity.DiscussionStatus;
import com.koyala.entity.DiscussionSummary;
import com.koyala.entity.Team;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.DiscussionRepository;
import com.koyala.repository.DiscussionSummaryRepository;
import com.koyala.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscussionService {

    private static final Set<DiscussionStatus> TERMINAL_STATUSES = EnumSet.of(
            DiscussionStatus.COMPLETED,
            DiscussionStatus.COMPLETED_WITH_WARNINGS,
            DiscussionStatus.FAILED);

    private final DiscussionRepository discussionRepository;
    private final TeamRepository teamRepository;
    private final AgentExecutionRepository agentExecutionRepository;
    private final DiscussionSummaryRepository discussionSummaryRepository;

    @Transactional
    public DiscussionResponse startDiscussion(StartDiscussionRequest request) {
        Team team = findTeamOrThrow(request.getTeamId());

        DiscussionMode mode = request.getDiscussionMode() == null
                ? DiscussionMode.INDEPENDENT
                : request.getDiscussionMode();

        if (mode != DiscussionMode.INDEPENDENT) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    "Only INDEPENDENT discussion mode is supported in MVP");
        }

        Discussion discussion = Discussion.builder()
                .team(team)
                .topic(request.getTopic().trim())
                .question(request.getQuestion().trim())
                .discussionMode(mode)
                .status(DiscussionStatus.CREATED)
                .build();

        Discussion saved = discussionRepository.saveAndFlush(discussion);
        transitionStatus(saved, DiscussionStatus.PROCESSING, null);

        Discussion started = discussionRepository.saveAndFlush(saved);
        log.info("Started discussion id={} teamId={} status={}",
                started.getId(), team.getId(), started.getStatus());
        return toResponse(started);
    }

    @Transactional(readOnly = true)
    public DiscussionResponse getDiscussion(UUID id) {
        Discussion discussion = findDiscussionOrThrow(id);
        DiscussionResponse response = toResponse(discussion);
        response.setAgentResponses(loadAgentResponses(id));
        discussionSummaryRepository.findByDiscussionId(id)
                .ifPresent(summary -> response.setSummary(toSummaryResponse(summary)));
        return response;
    }

    @Transactional(readOnly = true)
    public List<DiscussionResponse> getHistory(UUID teamId) {
        List<Discussion> discussions;
        if (teamId == null) {
            discussions = discussionRepository.findAllByOrderByCreatedAtDesc();
        } else {
            findTeamOrThrow(teamId);
            discussions = discussionRepository.findByTeamIdOrderByCreatedAtDesc(teamId);
        }
        return discussions.stream().map(this::toResponse).toList();
    }

    /**
     * Orchestrator hook: mark discussion completed successfully.
     */
    @Transactional
    public DiscussionResponse markCompleted(UUID id) {
        Discussion discussion = findDiscussionOrThrow(id);
        transitionStatus(discussion, DiscussionStatus.COMPLETED, null);
        return toResponse(discussionRepository.saveAndFlush(discussion));
    }

    /**
     * Orchestrator hook: mark discussion completed with warnings.
     */
    @Transactional
    public DiscussionResponse markCompletedWithWarnings(UUID id, String warnings) {
        Discussion discussion = findDiscussionOrThrow(id);
        transitionStatus(discussion, DiscussionStatus.COMPLETED_WITH_WARNINGS, warnings);
        return toResponse(discussionRepository.saveAndFlush(discussion));
    }

    /**
     * Orchestrator hook: mark discussion failed.
     */
    @Transactional
    public DiscussionResponse markFailed(UUID id, String warnings) {
        Discussion discussion = findDiscussionOrThrow(id);
        transitionStatus(discussion, DiscussionStatus.FAILED, warnings);
        return toResponse(discussionRepository.saveAndFlush(discussion));
    }

    private void transitionStatus(Discussion discussion, DiscussionStatus target, String warnings) {
        DiscussionStatus current = discussion.getStatus();
        if (TERMINAL_STATUSES.contains(current)) {
            throw new ApiException(
                    ErrorCode.DISCUSSION_INVALID_STATE,
                    "Cannot transition discussion from terminal status " + current);
        }
        if (current == target) {
            return;
        }
        if (!isAllowedTransition(current, target)) {
            throw new ApiException(
                    ErrorCode.DISCUSSION_INVALID_STATE,
                    "Invalid discussion status transition from " + current + " to " + target);
        }
        discussion.setStatus(target);
        if (warnings != null) {
            discussion.setWarnings(warnings.trim().isEmpty() ? null : warnings.trim());
        }
    }

    private boolean isAllowedTransition(DiscussionStatus from, DiscussionStatus to) {
        return switch (from) {
            case CREATED -> to == DiscussionStatus.PROCESSING;
            case PROCESSING -> TERMINAL_STATUSES.contains(to);
            case COMPLETED, COMPLETED_WITH_WARNINGS, FAILED -> false;
        };
    }

    private Team findTeamOrThrow(UUID teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.TEAM_NOT_FOUND,
                        "Team not found with id: " + teamId));
    }

    private Discussion findDiscussionOrThrow(UUID id) {
        return discussionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.DISCUSSION_NOT_FOUND,
                        "Discussion not found with id: " + id));
    }

    private DiscussionResponse toResponse(Discussion discussion) {
        return DiscussionResponse.builder()
                .id(discussion.getId())
                .teamId(discussion.getTeam().getId())
                .teamName(discussion.getTeam().getName())
                .topic(discussion.getTopic())
                .question(discussion.getQuestion())
                .discussionMode(discussion.getDiscussionMode())
                .status(discussion.getStatus())
                .warnings(discussion.getWarnings())
                .createdAt(discussion.getCreatedAt())
                .updatedAt(discussion.getUpdatedAt())
                .build();
    }

    private List<DiscussionAgentResult> loadAgentResponses(UUID discussionId) {
        return agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussionId).stream()
                .map(this::toAgentResult)
                .toList();
    }

    private DiscussionAgentResult toAgentResult(AgentExecution execution) {
        return DiscussionAgentResult.builder()
                .agentId(execution.getAgent().getId())
                .agentName(execution.getAgent().getName())
                .status(execution.getStatus())
                .response(execution.getResponse())
                .createdAt(execution.getCreatedAt())
                .build();
    }

    private DiscussionSummaryResponse toSummaryResponse(DiscussionSummary summary) {
        return DiscussionSummaryResponse.builder()
                .discussionId(summary.getDiscussion().getId())
                .summary(summary.getSummary())
                .recommendations(summary.getRecommendations())
                .risks(summary.getRisks())
                .actionItems(summary.getActionItems())
                .createdAt(summary.getCreatedAt())
                .build();
    }
}
