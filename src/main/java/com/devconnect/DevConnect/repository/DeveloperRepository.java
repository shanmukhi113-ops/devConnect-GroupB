package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Derived queries (used for duplicate checks)
    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    Optional<Developer> findByLinkedInURL(String linkedInURL);

    Optional<Developer> findByGithubInURL(String githubInURL);

    List<Developer> findByEmailContaining(String domainName);

    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /**
     * Skill search. JPQL uses entity/property names. The original query compared the whole
     * Skill entity to a String (LOWER(s)); it must compare the skill's name property.
     * DISTINCT avoids duplicate developers when a developer matches through several rows.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY d.developerId")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
