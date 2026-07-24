package com.koyala.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.koyala.ai.LlmClient;
import com.koyala.dto.DiscussionSummaryResponse;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.Discussion;
import com.koyala.entity.DiscussionSummary;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.DiscussionRepository;
import com.koyala.repository.DiscussionSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscussionSummaryService {

    public static final String SUMMARY_SYSTEM_PROMPT = """
            You are a Lead Architect summarizing a multi-agent design discussion.

            Analyze all agent responses carefully.
            Return ONLY valid JSON with exactly these keys.
            Every value MUST be a plain string (use newlines and "- " bullets inside strings).
            Do NOT use JSON arrays or nested objects for values.
            {
              "summary": "executive summary of the discussion",
              "recommendations": "prioritized recommendations as a single string",
              "risks": "key risks and concerns as a single string",
              "actionItems": "concrete next actions as a single string"
            }

            Do not wrap the JSON in markdown fences.
            Do not include any text outside the JSON object.
            """.stripIndent().trim();

    private final DiscussionRepository discussionRepository;
    private final AgentExecutionRepository agentExecutionRepository;
    private final DiscussionSummaryRepository discussionSummaryRepository;
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public DiscussionSummaryResponse generateSummary(UUID discussionId) {
        Discussion discussion = findDiscussionOrThrow(discussionId);

        Optional<DiscussionSummary> existing = discussionSummaryRepository.findByDiscussionId(discussionId);
        if (existing.isPresent()) {
            log.info("Returning existing summary for discussionId={}", discussionId);
            return toResponse(existing.get());
        }

        List<AgentExecution> successfulResponses = agentExecutionRepository
                .findByDiscussionIdOrderByCreatedAtAsc(discussionId)
                .stream()
                .filter(execution -> execution.getStatus() == AgentExecutionStatus.SUCCESS)
                .filter(execution -> execution.getResponse() != null && !execution.getResponse().isBlank())
                .toList();

        if (successfulResponses.isEmpty()) {
            throw new ApiException(
                    ErrorCode.NO_AGENT_RESPONSES,
                    "No successful agent responses available to summarize");
        }

        String userPrompt = buildUserPrompt(discussion, successfulResponses);

        String aiRaw;
        try {
            aiRaw = llmClient.complete(SUMMARY_SYSTEM_PROMPT, userPrompt);
        } catch (ApiException ex) {
            throw new ApiException(
                    ErrorCode.SUMMARY_GENERATION_FAILED,
                    "Summary generation failed: " + ex.getMessage(),
                    ex);
        } catch (Exception ex) {
            throw new ApiException(
                    ErrorCode.SUMMARY_GENERATION_FAILED,
                    "Summary generation failed: " + ex.getMessage(),
                    ex);
        }

        if (aiRaw == null || aiRaw.isBlank()) {
            throw new ApiException(
                    ErrorCode.SUMMARY_GENERATION_FAILED,
                    "Summary generation returned an empty response");
        }

        ParsedSummary parsed = parseSummary(aiRaw);

        DiscussionSummary saved = discussionSummaryRepository.saveAndFlush(DiscussionSummary.builder()
                .discussion(discussion)
                .summary(parsed.summary())
                .recommendations(parsed.recommendations())
                .risks(parsed.risks())
                .actionItems(parsed.actionItems())
                .build());

        log.info("Generated summary id={} for discussionId={}", saved.getId(), discussionId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Optional<DiscussionSummaryResponse> findSummary(UUID discussionId) {
        return discussionSummaryRepository.findByDiscussionId(discussionId).map(this::toResponse);
    }

    private String buildUserPrompt(Discussion discussion, List<AgentExecution> responses) {
        String agentBlock = responses.stream()
                .map(execution -> """
                        ### Agent: %s
                        Status: %s
                        Response:
                        %s
                        """.formatted(
                        execution.getAgent().getName(),
                        execution.getStatus(),
                        execution.getResponse()))
                .collect(Collectors.joining("\n"));

        return """
                Discussion Topic: %s
                Discussion Question: %s

                Agent Responses:
                %s

                Produce the JSON summary now.
                """.formatted(discussion.getTopic(), discussion.getQuestion(), agentBlock).trim();
    }

    private ParsedSummary parseSummary(String aiRaw) {
        try {
            String json = extractJsonObject(aiRaw);
            JsonNode root = objectMapper.readTree(json);
            String summary = requiredText(root, "summary");
            String recommendations = requiredText(root, "recommendations");
            String risks = requiredText(root, "risks");
            String actionItems = firstNonBlank(
                    textOrNull(root, "actionItems"),
                    textOrNull(root, "action_items"));
            if (actionItems == null || actionItems.isBlank()) {
                throw new IllegalArgumentException("Missing actionItems");
            }
            return new ParsedSummary(summary, recommendations, risks, actionItems);
        } catch (Exception ex) {
            log.warn("Failed to parse summary JSON, falling back to section split: {}", ex.getMessage());
            return fallbackParse(aiRaw);
        }
    }

    private ParsedSummary fallbackParse(String aiRaw) {
        String cleaned = aiRaw.replace("```json", "").replace("```", "").trim();
        return new ParsedSummary(
                cleaned,
                "See executive summary for recommendations.",
                "See executive summary for risks.",
                "See executive summary for action items.");
    }

    private String extractJsonObject(String raw) {
        String cleaned = raw.replace("```json", "").replace("```", "").trim();
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalArgumentException("No JSON object found");
        }
        return cleaned.substring(start, end + 1);
    }

    private String requiredText(JsonNode root, String field) {
        String value = textOrNull(root, field);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing field: " + field);
        }
        return value.trim();
    }

    private String textOrNull(JsonNode root, String field) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isTextual()) {
            return node.asText();
        }
        if (node.isArray()) {
            StringBuilder joined = new StringBuilder();
            for (JsonNode item : node) {
                String line = item.isTextual() ? item.asText().trim() : item.toString().trim();
                if (line.isBlank()) {
                    continue;
                }
                if (!joined.isEmpty()) {
                    joined.append('\n');
                }
                joined.append("- ").append(line);
            }
            return joined.isEmpty() ? null : joined.toString();
        }
        if (node.isObject() || node.isNumber() || node.isBoolean()) {
            return node.toString();
        }
        String value = node.asText();
        return value == null || value.isBlank() ? null : value;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private Discussion findDiscussionOrThrow(UUID discussionId) {
        return discussionRepository.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.DISCUSSION_NOT_FOUND,
                        "Discussion not found with id: " + discussionId));
    }

    private DiscussionSummaryResponse toResponse(DiscussionSummary summary) {
        return DiscussionSummaryResponse.builder()
                .discussionId(summary.getDiscussion().getId())
                .summary(summary.getSummary())
                .recommendations(summary.getRecommendations())
                .risks(summary.getRisks())
                .actionItems(summary.getActionItems())
                .createdAt(summary.getCreatedAt())
                .build();
    }

    private record ParsedSummary(
            String summary,
            String recommendations,
            String risks,
            String actionItems) {
    }
}
