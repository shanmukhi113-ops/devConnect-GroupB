package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId")).stream()
                .map(developerMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperByID(Long developerId) {
        return developerMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse addDeveloper(DeveloperCreateRequest request) {
        requireBody(request);
        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");

        assertNoDuplicate(null, request.email().trim(), request.phoneNumber().trim(),
                trimOrNull(request.linkedInUrl()), trimOrNull(request.githubUrl()));

        Developer saved = developerRepository.save(
                developerMapper.toEntity(request, resolveSkills(request.skillIds())));
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, DeveloperUpdateRequest request) {
        requireBody(request);
        Developer existing = findDeveloper(developerId);

        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");

        assertNoDuplicate(developerId, request.email().trim(), request.phoneNumber().trim(),
                trimOrNull(request.linkedInUrl()), trimOrNull(request.githubUrl()));

        developerMapper.applyFull(existing, request, resolveSkills(request.skillIds()));
        return developerMapper.toResponse(developerRepository.saveAndFlush(existing));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest request) {
        requireBody(request);
        Developer existing = findDeveloper(developerId);

        // Required columns can't be blanked out: a provided value must not be blank.
        rejectBlankIfPresent(request.name(), "name");
        rejectBlankIfPresent(request.email(), "email");
        rejectBlankIfPresent(request.phoneNumber(), "phoneNumber");
        rejectBlankIfPresent(request.bio(), "bio");

        assertNoDuplicate(developerId,
                trimOrNull(request.email()), trimOrNull(request.phoneNumber()),
                trimOrNull(request.linkedInUrl()), trimOrNull(request.githubUrl()));

        // null => leave skills alone; [] => clear; [ids] => replace
        List<Skill> skills = (request.skillIds() == null) ? null : resolveSkills(request.skillIds());

        developerMapper.applyPatch(existing, request, skills);
        return developerMapper.toResponse(developerRepository.saveAndFlush(existing));
    }

    // ───────────────────────── helpers ─────────────────────────

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + id));
    }

    /** Resolves skill IDs through the repository; any unknown ID => 404. */
    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> distinctIds = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(distinctIds);
        if (found.size() != distinctIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(distinctIds);
            found.forEach(s -> missing.remove(s.getSkillId()));
            throw new ResourceNotFoundException("Skill(s) not found with id(s) " + missing);
        }
        return found;
    }

    /**
     * Duplicate rules: email, phone number, LinkedIn URL and GitHub URL are unique.
     * selfId is the developer being updated (null on create) so a record doesn't conflict with itself.
     * Null arguments are skipped (nothing to check).
     */
    private void assertNoDuplicate(Long selfId, String email, String phone, String linkedIn, String github) {
        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(o -> !o.getDeveloperId().equals(selfId))
                    .ifPresent(o -> { throw new DuplicateResourceException("Email already in use: " + email); });
        }
        if (phone != null) {
            developerRepository.findByPhoneNumber(phone)
                    .filter(o -> !o.getDeveloperId().equals(selfId))
                    .ifPresent(o -> { throw new DuplicateResourceException("Phone number already in use: " + phone); });
        }
        if (linkedIn != null) {
            developerRepository.findByLinkedInURL(linkedIn)
                    .filter(o -> !o.getDeveloperId().equals(selfId))
                    .ifPresent(o -> { throw new DuplicateResourceException("LinkedIn URL already in use"); });
        }
        if (github != null) {
            developerRepository.findByGithubInURL(github)
                    .filter(o -> !o.getDeveloperId().equals(selfId))
                    .ifPresent(o -> { throw new DuplicateResourceException("GitHub URL already in use"); });
        }
    }

    private void requireBody(Object body) {
        if (body == null) throw new BadRequestException("Request body is required");
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + field + "' is required");
        }
    }

    private void rejectBlankIfPresent(String value, String field) {
        if (value != null && value.isBlank()) {
            throw new BadRequestException("Field '" + field + "' must not be blank");
        }
    }

    private String trimOrNull(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }
}
