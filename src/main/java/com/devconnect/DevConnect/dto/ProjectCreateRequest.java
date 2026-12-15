package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

/** POST /projects. title, description and ownerId are required; status defaults to OPEN. */
public record ProjectCreateRequest(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
