package com.koyala.dto;

import com.koyala.entity.DiscussionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteDiscussionResponse {

    private UUID discussionId;
    private DiscussionStatus status;
}
