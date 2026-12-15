package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request body for PATCH /developers/{id} (partial update).
 * Every field is optional. Omitted OR explicit null => field is left unchanged.
 * skillIds: null => unchanged, [] => remove all skills, [1,2] => replace skills with these. 
 * Generated id and timestamps are server-controlled and are not part of this contract.
 */
public record DeveloperPatchRequest(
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
