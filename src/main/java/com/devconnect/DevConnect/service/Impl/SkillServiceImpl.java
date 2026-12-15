package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.SkillSummaryResponse;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillSummaryResponse> getAllSkills() {
        return skillRepository.findAll(Sort.by("id")).stream()
                .map(s -> new SkillSummaryResponse(s.getSkillId(), s.getName(), s.getCategory()))
                .toList();
    }
}
