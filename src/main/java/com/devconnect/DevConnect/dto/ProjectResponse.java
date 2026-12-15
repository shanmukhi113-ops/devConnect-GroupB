package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

public record ProjectResponse(
        Long projectId,
        String title,
        String description,
        ProjectStatus status,
        DeveloperSummaryResponse owner,
        int memberCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
