package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.SkillSummaryResponse;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only helper so you can look up the skill IDs to use in developer requests. */
@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public ResponseEntity<List<SkillSummaryResponse>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }
}
