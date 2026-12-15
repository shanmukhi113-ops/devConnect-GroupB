package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponse toResponse(Project p) {
        return new ProjectResponse(
                p.getProjectId(),
                p.getTitle(),
                p.getDescription(),
                p.getStatus(),
                developerMapper.toSummary(p.getOwner()),
                p.getMembers() == null ? 0 : p.getMembers().size(),
                p.getCreatedAt(),
                p.getUpdatedAt());
    }
}
