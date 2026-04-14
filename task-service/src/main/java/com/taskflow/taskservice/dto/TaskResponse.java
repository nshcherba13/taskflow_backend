package com.taskflow.taskservice.dto;

import com.taskflow.taskservice.entity.TaskStatus;

import java.time.LocalDateTime;
import java.util.List;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long userId,
        LocalDateTime createdAt,
        List<CommentResponse> comments,
        List<String> tags
) {
}
