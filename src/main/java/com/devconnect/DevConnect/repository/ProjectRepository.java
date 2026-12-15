package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate rule: one owner cannot have two projects with the same title (case-insensitive)
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    /**
     * Projects a developer owns OR is a member of.
     * LEFT JOIN on members can repeat a project, so DISTINCT is required.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Project has no skills of its own, so skill search follows the relationships:
     * a project matches when its owner or any member has the skill.
     * EXISTS sub-queries return each project once and avoid multi-collection join blow-up.
     */
    @Query("SELECT p FROM Project p WHERE " +
            "EXISTS (SELECT s.id FROM Developer d JOIN d.skills s " +
            "        WHERE d.developerId = p.owner.developerId AND LOWER(s.name) = LOWER(:skillName)) " +
            "OR EXISTS (SELECT s2.id FROM ProjectMember pm JOIN pm.developer md JOIN md.skills s2 " +
            "        WHERE pm.project = p AND LOWER(s2.name) = LOWER(:skillName)) " +
            "ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
