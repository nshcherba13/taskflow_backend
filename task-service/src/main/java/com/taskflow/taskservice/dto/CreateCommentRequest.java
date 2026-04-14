package com.taskflow.taskservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest(
        @NotBlank(message = "content is required")
        String content
) {
}
