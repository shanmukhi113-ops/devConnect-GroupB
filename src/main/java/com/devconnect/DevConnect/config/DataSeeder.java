package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * There is no Skill endpoint in this lab, so developers reference skills by ID.
 * On first start (empty skills table) this inserts a few skills so those IDs exist.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public DataSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Backend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("React", "Frontend"),
                new Skill("PostgreSQL", "Database"),
                new Skill("Docker", "DevOps")
        ));
    }
}
