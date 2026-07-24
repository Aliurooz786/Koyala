package com.koyala.repository;

import com.koyala.entity.Discussion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DiscussionRepository extends JpaRepository<Discussion, UUID> {

    List<Discussion> findAllByOrderByCreatedAtDesc();

    List<Discussion> findByTeamIdOrderByCreatedAtDesc(UUID teamId);
}
