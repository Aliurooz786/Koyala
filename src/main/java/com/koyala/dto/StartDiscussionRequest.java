package com.koyala.dto;

import com.koyala.entity.DiscussionMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartDiscussionRequest {

    @NotNull(message = "Team id is required")
    private UUID teamId;

    @NotBlank(message = "Topic is required")
    @Size(min = 3, max = 200, message = "Topic must be between 3 and 200 characters")
    private String topic;

    @NotBlank(message = "Question is required")
    @Size(min = 5, max = 5000, message = "Question must be between 5 and 5000 characters")
    private String question;

    private DiscussionMode discussionMode;
}
