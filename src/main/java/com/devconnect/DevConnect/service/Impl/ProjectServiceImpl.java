package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional
    public ProjectResponse addProject(ProjectCreateRequest request) {
        requireBody(request);
        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.ownerId() == null) throw new BadRequestException("Field 'ownerId' is required");

        Developer owner = findDeveloper(request.ownerId());
        String title = request.title().trim();

        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new DuplicateResourceException("Owner already has a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(request.description().trim());
        project.setStatus(request.status() == null ? ProjectStatus.OPEN : request.status());
        project.setOwner(owner);
        addOrPromoteOwnerMember(project, owner);   // owner is also a member with role OWNER

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId")).stream()
                .map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectMapper.toResponse(findProject(projectId));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ProjectUpdateRequest request) {
        requireBody(request);
        Project project = findProject(projectId);

        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.status() == null) throw new BadRequestException("Field 'status' is required");
        if (request.ownerId() == null) throw new BadRequestException("Field 'ownerId' is required");

        Developer newOwner = findDeveloper(request.ownerId());
        String title = request.title().trim();
        assertTitleFree(newOwner.getDeveloperId(), title, projectId);

        project.setTitle(title);
        project.setDescription(request.description().trim());
        project.setStatus(request.status());
        changeOwnerIfNeeded(project, newOwner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest request) {
        requireBody(request);
        Project project = findProject(projectId);

        if (request.title() != null && request.title().isBlank())
            throw new BadRequestException("Field 'title' must not be blank");
        if (request.description() != null && request.description().isBlank())
            throw new BadRequestException("Field 'description' must not be blank");

        Developer newOwner = (request.ownerId() == null) ? project.getOwner() : findDeveloper(request.ownerId());
        String newTitle = (request.title() == null) ? project.getTitle() : request.title().trim();

        // Only re-check duplicates if title or owner is actually changing
        if (request.title() != null || request.ownerId() != null) {
            assertTitleFree(newOwner.getDeveloperId(), newTitle, projectId);
        }

        if (request.title() != null) project.setTitle(newTitle);
        if (request.description() != null) project.setDescription(request.description().trim());
        if (request.status() != null) project.setStatus(request.status());
        changeOwnerIfNeeded(project, newOwner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse).toList();
    }

    // ───────────────────────── helpers ─────────────────────────

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + id));
    }

    private void assertTitleFree(Long ownerId, String title, Long selfProjectId) {
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(ownerId, title, selfProjectId)) {
            throw new DuplicateResourceException("Owner already has a project titled '" + title + "'");
        }
    }

    /** Owner change: old owner's OWNER membership becomes ADMIN, new owner becomes OWNER member. */
    private void changeOwnerIfNeeded(Project project, Developer newOwner) {
        Developer oldOwner = project.getOwner();
        if (oldOwner.getDeveloperId().equals(newOwner.getDeveloperId())) {
            return;
        }
        for (ProjectMember m : project.getMembers()) {
            if (m.getDeveloper().getDeveloperId().equals(oldOwner.getDeveloperId())
                    && m.getMemberRole() == MemberRole.OWNER) {
                m.setMemberRole(MemberRole.ADMIN);
            }
        }
        project.setOwner(newOwner);
        addOrPromoteOwnerMember(project, newOwner);
    }

    /** Ensures the developer is a member (unique per project+developer) with role OWNER. */
    private void addOrPromoteOwnerMember(Project project, Developer owner) {
        for (ProjectMember m : project.getMembers()) {
            if (m.getDeveloper().getDeveloperId().equals(owner.getDeveloperId())) {
                m.setMemberRole(MemberRole.OWNER);
                return;
            }
        }
        ProjectMember member = new ProjectMember();
        member.setDeveloper(owner);
        member.setMemberRole(MemberRole.OWNER);
        project.addMember(member);
    }

    private void requireBody(Object body) {
        if (body == null) throw new BadRequestException("Request body is required");
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + field + "' is required");
        }
    }
}
