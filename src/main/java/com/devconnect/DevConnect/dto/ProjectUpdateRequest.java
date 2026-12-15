package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

/** PUT /projects/{id}: full replace. title, description, status and ownerId are all required. */
public record ProjectUpdateRequest(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
