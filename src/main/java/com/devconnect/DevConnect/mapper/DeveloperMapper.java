package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    // ---------- entity -> response ----------
    public DeveloperResponse toResponse(Developer d) {
        List<SkillSummaryResponse> skills = (d.getSkills() == null) ? List.of()
                : d.getSkills().stream().map(this::toSkillSummary).toList();

        return new DeveloperResponse(
                d.getDeveloperId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(),
                d.getCity(), d.getLinkedInURL(), d.getGithubInURL(), d.getYearsOfExperience(),
                skills, d.getCreatedAt(), d.getUpdatedAt());
    }

    public DeveloperSummaryResponse toSummary(Developer d) {
        return new DeveloperSummaryResponse(d.getDeveloperId(), d.getName(), d.getEmail());
    }

    public SkillSummaryResponse toSkillSummary(Skill s) {
        return new SkillSummaryResponse(s.getSkillId(), s.getName(), s.getCategory());
    }

    // ---------- request -> entity ----------
    public Developer toEntity(DeveloperCreateRequest r, List<Skill> skills) {
        Developer d = new Developer();
        d.setName(r.name().trim());
        d.setEmail(r.email().trim());
        d.setPhoneNumber(r.phoneNumber().trim());
        d.setBio(r.bio().trim());
        d.setCity(r.city());
        d.setLinkedInURL(blankToNull(r.linkedInUrl()));
        d.setGithubInURL(blankToNull(r.githubUrl()));
        d.setYearsOfExperience(r.yearsOfExperience());
        d.setSkills(skills);
        return d;
    }

    /** Full replace: every client-controllable field is overwritten. id and createdAt are untouched. */
    public void applyFull(Developer d, DeveloperUpdateRequest r, List<Skill> skills) {
        d.setName(r.name().trim());
        d.setEmail(r.email().trim());
        d.setPhoneNumber(r.phoneNumber().trim());
        d.setBio(r.bio().trim());
        d.setCity(r.city());
        d.setLinkedInURL(blankToNull(r.linkedInUrl()));
        d.setGithubInURL(blankToNull(r.githubUrl()));
        d.setYearsOfExperience(r.yearsOfExperience());
        d.setSkills(skills);
    }

    /** Partial update: only non-null fields are applied; skills only if skillsToApply != null. */
    public void applyPatch(Developer d, DeveloperPatchRequest r, List<Skill> skillsToApply) {
        if (r.name() != null) d.setName(r.name().trim());
        if (r.email() != null) d.setEmail(r.email().trim());
        if (r.phoneNumber() != null) d.setPhoneNumber(r.phoneNumber().trim());
        if (r.bio() != null) d.setBio(r.bio().trim());
        if (r.city() != null) d.setCity(r.city());
        if (r.linkedInUrl() != null) d.setLinkedInURL(blankToNull(r.linkedInUrl()));
        if (r.githubUrl() != null) d.setGithubInURL(blankToNull(r.githubUrl()));
        if (r.yearsOfExperience() != null) d.setYearsOfExperience(r.yearsOfExperience());
        if (skillsToApply != null) d.setSkills(skillsToApply);
    }

    // Unique columns: store "" as NULL so two blank URLs don't collide on the unique constraint
    private String blankToNull(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }
}
