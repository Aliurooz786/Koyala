package com.koyala.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.koyala.ai.LlmClient;
import com.koyala.dto.DiscussionSummaryResponse;
import com.koyala.entity.Agent;
import com.koyala.entity.AgentExecution;
import com.koyala.entity.AgentExecutionStatus;
import com.koyala.entity.AgentStatus;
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
import com.koyala.service.DiscussionSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscussionSummaryServiceTest {

    @Mock
    private DiscussionRepository discussionRepository;

    @Mock
    private AgentExecutionRepository agentExecutionRepository;

    @Mock
    private DiscussionSummaryRepository discussionSummaryRepository;

    @Mock
    private LlmClient llmClient;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private DiscussionSummaryService discussionSummaryService;

    private Discussion discussion;
    private Agent architect;

    @BeforeEach
    void setUp() {
        Team team = Team.builder()
                .id(UUID.randomUUID())
                .name("Council")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        discussion = Discussion.builder()
                .id(UUID.randomUUID())
                .team(team)
                .topic("Koyala MVP Architecture")
                .question("Design MVP architecture for Koyala.")
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.COMPLETED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        architect = Agent.builder()
                .id(UUID.randomUUID())
                .team(team)
                .name("Architect")
                .systemPrompt("You are a senior software architect focused on scalable MVP design.")
                .status(AgentStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void generateSummary_discussionNotFound_throws() {
        UUID unknown = UUID.randomUUID();
        when(discussionRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> discussionSummaryService.generateSummary(unknown))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.DISCUSSION_NOT_FOUND));
    }

    @Test
    void generateSummary_noResponses_throws() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionSummaryRepository.findByDiscussionId(discussion.getId())).thenReturn(Optional.empty());
        when(agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussion.getId()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> discussionSummaryService.generateSummary(discussion.getId()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.NO_AGENT_RESPONSES));

        verify(llmClient, never()).complete(anyString(), anyString());
    }

    @Test
    void generateSummary_success_persistsStructuredFields() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionSummaryRepository.findByDiscussionId(discussion.getId())).thenReturn(Optional.empty());
        when(agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussion.getId()))
                .thenReturn(List.of(AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .discussion(discussion)
                        .question("Design MVP architecture for Koyala.")
                        .response("Use Spring Boot and PostgreSQL.")
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build()));
        when(llmClient.complete(eq(DiscussionSummaryService.SUMMARY_SYSTEM_PROMPT), anyString()))
                .thenReturn("""
                        {
                          "summary": "Koyala MVP should be modular.",
                          "recommendations": "Use Spring Boot and PostgreSQL.",
                          "risks": "Over-engineering early.",
                          "actionItems": "Ship team/agent/discussion APIs first."
                        }
                        """);
        when(discussionSummaryRepository.saveAndFlush(any(DiscussionSummary.class)))
                .thenAnswer(inv -> {
                    DiscussionSummary saved = inv.getArgument(0);
                    saved.setId(UUID.randomUUID());
                    saved.setCreatedAt(Instant.now());
                    return saved;
                });

        DiscussionSummaryResponse response = discussionSummaryService.generateSummary(discussion.getId());

        assertThat(response.getDiscussionId()).isEqualTo(discussion.getId());
        assertThat(response.getSummary()).isEqualTo("Koyala MVP should be modular.");
        assertThat(response.getRecommendations()).isEqualTo("Use Spring Boot and PostgreSQL.");
        assertThat(response.getRisks()).isEqualTo("Over-engineering early.");
        assertThat(response.getActionItems()).isEqualTo("Ship team/agent/discussion APIs first.");

        ArgumentCaptor<DiscussionSummary> captor = ArgumentCaptor.forClass(DiscussionSummary.class);
        verify(discussionSummaryRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getSummary()).contains("modular");
    }

    @Test
    void generateSummary_arrayJsonValues_areNormalizedToStrings() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionSummaryRepository.findByDiscussionId(discussion.getId())).thenReturn(Optional.empty());
        when(agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussion.getId()))
                .thenReturn(List.of(AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .discussion(discussion)
                        .question("Design MVP architecture for Koyala.")
                        .response("Use Spring Boot and PostgreSQL.")
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build()));
        when(llmClient.complete(eq(DiscussionSummaryService.SUMMARY_SYSTEM_PROMPT), anyString()))
                .thenReturn("""
                        {
                          "summary": "MVP should stay modular.",
                          "recommendations": ["Use Spring Boot", "Use PostgreSQL"],
                          "risks": ["Over-engineering"],
                          "actionItems": ["Ship summary API"]
                        }
                        """);
        when(discussionSummaryRepository.saveAndFlush(any(DiscussionSummary.class)))
                .thenAnswer(inv -> {
                    DiscussionSummary saved = inv.getArgument(0);
                    saved.setId(UUID.randomUUID());
                    saved.setCreatedAt(Instant.now());
                    return saved;
                });

        DiscussionSummaryResponse response = discussionSummaryService.generateSummary(discussion.getId());

        assertThat(response.getSummary()).isEqualTo("MVP should stay modular.");
        assertThat(response.getRecommendations()).contains("- Use Spring Boot").contains("- Use PostgreSQL");
        assertThat(response.getRisks()).isEqualTo("- Over-engineering");
        assertThat(response.getActionItems()).isEqualTo("- Ship summary API");
    }

    @Test
    void generateSummary_llmFailure_mapsToSummaryGenerationFailed() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionSummaryRepository.findByDiscussionId(discussion.getId())).thenReturn(Optional.empty());
        when(agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussion.getId()))
                .thenReturn(List.of(AgentExecution.builder()
                        .id(UUID.randomUUID())
                        .agent(architect)
                        .discussion(discussion)
                        .question("q")
                        .response("response")
                        .status(AgentExecutionStatus.SUCCESS)
                        .createdAt(Instant.now())
                        .build()));
        when(llmClient.complete(anyString(), anyString()))
                .thenThrow(new ApiException(ErrorCode.LLM_UNAVAILABLE, "down"));

        assertThatThrownBy(() -> discussionSummaryService.generateSummary(discussion.getId()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.SUMMARY_GENERATION_FAILED));
    }
}
