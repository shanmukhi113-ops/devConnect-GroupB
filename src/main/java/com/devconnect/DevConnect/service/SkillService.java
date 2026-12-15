package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.SkillSummaryResponse;

import java.util.List;

public interface SkillService {
    List<SkillSummaryResponse> getAllSkills();
}
