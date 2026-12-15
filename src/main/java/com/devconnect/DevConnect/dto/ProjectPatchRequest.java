package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

/** PATCH /projects/{id}: every field optional. Omitted OR explicit null => unchanged. */
public record ProjectPatchRequest(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
