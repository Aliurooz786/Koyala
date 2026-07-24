package com.koyala.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteAgentRequest {

    @NotBlank(message = "Question is required")
    @Size(min = 5, max = 5000, message = "Question must be between 5 and 5000 characters")
    private String question;
}
