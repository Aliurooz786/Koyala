package com.koyala.unit.service;

import com.koyala.dto.DiscussionResponse;
import com.koyala.dto.StartDiscussionRequest;
import com.koyala.entity.Discussion;
import com.koyala.entity.DiscussionMode;
import com.koyala.entity.DiscussionStatus;
import com.koyala.entity.Team;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.AgentExecutionRepository;
import com.koyala.repository.DiscussionRepository;
import com.koyala.repository.DiscussionSummaryRepository;
import com.koyala.repository.TeamRepository;
import com.koyala.service.DiscussionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscussionServiceTest {

    @Mock
    private DiscussionRepository discussionRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private AgentExecutionRepository agentExecutionRepository;

    @Mock
    private DiscussionSummaryRepository discussionSummaryRepository;

    @InjectMocks
    private DiscussionService discussionService;

    private Team team;
    private Discussion discussion;

    @BeforeEach
    void setUp() {
        team = Team.builder()
                .id(UUID.randomUUID())
                .name("Engineering Council")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        discussion = Discussion.builder()
                .id(UUID.randomUUID())
                .team(team)
                .topic("Analyze attached PRD")
                .question("Suggest MVP scope for Koyala")
                .discussionMode(DiscussionMode.INDEPENDENT)
                .status(DiscussionStatus.PROCESSING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void startDiscussion_createsAndMovesToProcessing() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(discussionRepository.saveAndFlush(any(Discussion.class))).thenAnswer(invocation -> {
            Discussion saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(UUID.randomUUID());
            }
            if (saved.getCreatedAt() == null) {
                saved.setCreatedAt(Instant.now());
            }
            saved.setUpdatedAt(Instant.now());
            return saved;
        });

        StartDiscussionRequest request = StartDiscussionRequest.builder()
                .teamId(team.getId())
                .topic("Analyze attached PRD")
                .question("Suggest MVP scope for Koyala")
                .build();

        DiscussionResponse response = discussionService.startDiscussion(request);

        assertThat(response.getTeamId()).isEqualTo(team.getId());
        assertThat(response.getTeamName()).isEqualTo("Engineering Council");
        assertThat(response.getTopic()).isEqualTo("Analyze attached PRD");
        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.PROCESSING);
        assertThat(response.getDiscussionMode()).isEqualTo(DiscussionMode.INDEPENDENT);
        verify(discussionRepository, times(2)).saveAndFlush(any(Discussion.class));
    }

    @Test
    void startDiscussion_unknownTeam_throwsNotFound() {
        UUID unknownTeamId = UUID.randomUUID();
        when(teamRepository.findById(unknownTeamId)).thenReturn(Optional.empty());

        StartDiscussionRequest request = StartDiscussionRequest.builder()
                .teamId(unknownTeamId)
                .topic("Analyze attached PRD")
                .question("Suggest MVP scope for Koyala")
                .build();

        assertThatThrownBy(() -> discussionService.startDiscussion(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.TEAM_NOT_FOUND));
    }

    @Test
    void getDiscussion_returnsDiscussion() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(agentExecutionRepository.findByDiscussionIdOrderByCreatedAtAsc(discussion.getId()))
                .thenReturn(List.of());
        when(discussionSummaryRepository.findByDiscussionId(discussion.getId()))
                .thenReturn(Optional.empty());

        DiscussionResponse response = discussionService.getDiscussion(discussion.getId());

        assertThat(response.getId()).isEqualTo(discussion.getId());
        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.PROCESSING);
        assertThat(response.getAgentResponses()).isEmpty();
        assertThat(response.getSummary()).isNull();
    }

    @Test
    void getDiscussion_unknownId_throwsNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(discussionRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> discussionService.getDiscussion(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> assertThat(((ResourceNotFoundException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.DISCUSSION_NOT_FOUND));
    }

    @Test
    void getHistory_returnsOrderedList() {
        when(discussionRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(discussion));

        List<DiscussionResponse> history = discussionService.getHistory(null);

        assertThat(history).hasSize(1);
        assertThat(history.getFirst().getTopic()).isEqualTo("Analyze attached PRD");
    }

    @Test
    void markCompleted_fromProcessing_succeeds() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionRepository.saveAndFlush(any(Discussion.class))).thenAnswer(inv -> inv.getArgument(0));

        DiscussionResponse response = discussionService.markCompleted(discussion.getId());

        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.COMPLETED);
    }

    @Test
    void markCompleted_fromTerminal_throwsInvalidState() {
        discussion.setStatus(DiscussionStatus.COMPLETED);
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));

        assertThatThrownBy(() -> discussionService.markCompleted(discussion.getId()))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.DISCUSSION_INVALID_STATE));
    }

    @Test
    void markFailed_setsWarnings() {
        when(discussionRepository.findById(discussion.getId())).thenReturn(Optional.of(discussion));
        when(discussionRepository.saveAndFlush(any(Discussion.class))).thenAnswer(inv -> inv.getArgument(0));

        DiscussionResponse response = discussionService.markFailed(
                discussion.getId(), "Orchestrator placeholder failure");

        assertThat(response.getStatus()).isEqualTo(DiscussionStatus.FAILED);
        assertThat(response.getWarnings()).isEqualTo("Orchestrator placeholder failure");
    }
}
