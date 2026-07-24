package com.koyala.unit.service;

import com.koyala.dto.CreateTeamRequest;
import com.koyala.dto.TeamResponse;
import com.koyala.dto.UpdateTeamRequest;
import com.koyala.entity.Team;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.TeamRepository;
import com.koyala.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @InjectMocks
    private TeamService teamService;

    private Team existingTeam;

    @BeforeEach
    void setUp() {
        existingTeam = Team.builder()
                .id(UUID.randomUUID())
                .name("Engineering Council")
                .description("Software Design Discussion Team")
                .createdAt(Instant.parse("2026-07-25T00:00:00Z"))
                .updatedAt(Instant.parse("2026-07-25T00:00:00Z"))
                .build();
    }

    @Test
    void createTeam_persistsTrimmedFields() {
        when(teamRepository.saveAndFlush(any(Team.class))).thenAnswer(invocation -> {
            Team team = invocation.getArgument(0);
            team.setId(UUID.randomUUID());
            team.setCreatedAt(Instant.now());
            team.setUpdatedAt(Instant.now());
            return team;
        });

        CreateTeamRequest request = CreateTeamRequest.builder()
                .name("  Engineering Council  ")
                .description("  Software Design Discussion Team  ")
                .build();

        TeamResponse response = teamService.createTeam(request);

        ArgumentCaptor<Team> captor = ArgumentCaptor.forClass(Team.class);
        verify(teamRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Engineering Council");
        assertThat(captor.getValue().getDescription()).isEqualTo("Software Design Discussion Team");
        assertThat(response.getName()).isEqualTo("Engineering Council");
        assertThat(response.getId()).isNotNull();
    }

    @Test
    void getTeam_returnsTeam() {
        when(teamRepository.findById(existingTeam.getId())).thenReturn(Optional.of(existingTeam));

        TeamResponse response = teamService.getTeam(existingTeam.getId());

        assertThat(response.getId()).isEqualTo(existingTeam.getId());
        assertThat(response.getName()).isEqualTo("Engineering Council");
    }

    @Test
    void getTeam_unknownId_throwsNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(teamRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.getTeam(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(ex -> {
                    ResourceNotFoundException notFound = (ResourceNotFoundException) ex;
                    assertThat(notFound.getErrorCode()).isEqualTo(ErrorCode.TEAM_NOT_FOUND);
                });
    }

    @Test
    void getAllTeams_returnsOrderedList() {
        when(teamRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(existingTeam));

        List<TeamResponse> teams = teamService.getAllTeams();

        assertThat(teams).hasSize(1);
        assertThat(teams.getFirst().getName()).isEqualTo("Engineering Council");
    }

    @Test
    void updateTeam_updatesFields() {
        when(teamRepository.findById(existingTeam.getId())).thenReturn(Optional.of(existingTeam));
        when(teamRepository.saveAndFlush(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateTeamRequest request = UpdateTeamRequest.builder()
                .name("RCA Team")
                .description("Root cause analysis")
                .build();

        TeamResponse response = teamService.updateTeam(existingTeam.getId(), request);

        assertThat(response.getName()).isEqualTo("RCA Team");
        assertThat(response.getDescription()).isEqualTo("Root cause analysis");
    }

    @Test
    void deleteTeam_removesEntity() {
        when(teamRepository.findById(existingTeam.getId())).thenReturn(Optional.of(existingTeam));

        teamService.deleteTeam(existingTeam.getId());

        verify(teamRepository).delete(existingTeam);
    }

    @Test
    void deleteTeam_unknownId_throwsNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(teamRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.deleteTeam(unknownId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
