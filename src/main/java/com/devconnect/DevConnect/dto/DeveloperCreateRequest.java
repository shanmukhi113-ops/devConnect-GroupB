package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request body for POST /developers.
 * name, email, phoneNumber and bio are required. Other fields are optional.
 * skillIds replaces the developer's skills (null or [] => no skills). 
 * Generated id and timestamps are server-controlled and are not part of this contract.
 */
public record DeveloperCreateRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience,
        List<Long> skillIds
) {
}
