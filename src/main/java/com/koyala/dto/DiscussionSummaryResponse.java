package com.koyala.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionSummaryResponse {

    private UUID discussionId;
    private String summary;
    private String recommendations;
    private String risks;
    private String actionItems;
    private Instant createdAt;
}
