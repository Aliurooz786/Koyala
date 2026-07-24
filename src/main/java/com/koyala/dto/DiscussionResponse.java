package com.koyala.dto;

import com.koyala.entity.DiscussionMode;
import com.koyala.entity.DiscussionStatus;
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
public class DiscussionResponse {

    private UUID id;
    private UUID teamId;
    private String teamName;
    private String topic;
    private String question;
    private DiscussionMode discussionMode;
    private DiscussionStatus status;
    private String warnings;
    private Instant createdAt;
    private Instant updatedAt;
}
