package com.koyala.repository;

import com.koyala.entity.DiscussionSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DiscussionSummaryRepository extends JpaRepository<DiscussionSummary, UUID> {

    Optional<DiscussionSummary> findByDiscussionId(UUID discussionId);

    boolean existsByDiscussionId(UUID discussionId);
}
