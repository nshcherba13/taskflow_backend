package com.taskflow.taskservice.dto;

import jakarta.validation.constraints.NotBlank;

public record AddTagRequest(
        @NotBlank(message = "name is required")
        String name
) {
}
