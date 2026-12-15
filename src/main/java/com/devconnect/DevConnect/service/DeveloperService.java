package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.*;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperByID(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse addDeveloper(DeveloperCreateRequest request);

    DeveloperResponse replaceDeveloper(Long developerId, DeveloperUpdateRequest request);

    DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest request);
}
