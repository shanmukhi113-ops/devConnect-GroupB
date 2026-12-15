package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponse(
        Long developerId,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience,
        List<SkillSummaryResponse> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
