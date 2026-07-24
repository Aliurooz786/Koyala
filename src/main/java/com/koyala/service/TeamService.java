package com.koyala.service;

import com.koyala.dto.CreateTeamRequest;
import com.koyala.dto.TeamResponse;
import com.koyala.dto.UpdateTeamRequest;
import com.koyala.entity.Team;
import com.koyala.exception.ErrorCode;
import com.koyala.exception.ResourceNotFoundException;
import com.koyala.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    @Transactional
    public TeamResponse createTeam(CreateTeamRequest request) {
        Team team = Team.builder()
                .name(request.getName().trim())
                .description(normalizeDescription(request.getDescription()))
                .build();

        Team saved = teamRepository.saveAndFlush(team);
        log.info("Created team id={} name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeam(UUID id) {
        return toResponse(findTeamOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TeamResponse updateTeam(UUID id, UpdateTeamRequest request) {
        Team team = findTeamOrThrow(id);
        team.setName(request.getName().trim());
        team.setDescription(normalizeDescription(request.getDescription()));

        Team saved = teamRepository.saveAndFlush(team);
        log.info("Updated team id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteTeam(UUID id) {
        Team team = findTeamOrThrow(id);
        teamRepository.delete(team);
        log.info("Deleted team id={}", id);
    }

    private Team findTeamOrThrow(UUID id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.TEAM_NOT_FOUND,
                        "Team not found with id: " + id));
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String trimmed = description.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private TeamResponse toResponse(Team team) {
        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .createdAt(team.getCreatedAt())
                .updatedAt(team.getUpdatedAt())
                .build();
    }
}
