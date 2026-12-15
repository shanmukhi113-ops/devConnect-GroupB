package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.*;

import java.util.List;

public interface ProjectService {

    ProjectResponse addProject(ProjectCreateRequest request);

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    ProjectResponse replaceProject(Long projectId, ProjectUpdateRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);
}
