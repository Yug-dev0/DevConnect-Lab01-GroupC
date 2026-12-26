package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN FETCH p.projectOwner ORDER BY p.projectId ASC")
    List<Project> findAllWithOwner();

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN FETCH p.projectOwner WHERE p.projectId = :id")
    Optional<Project> findByIdWithOwner(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN FETCH p.projectOwner LEFT JOIN p.skills s LEFT JOIN p.techStack ts " +
           "WHERE LOWER(s) = LOWER(:skill) OR LOWER(ts.name) = LOWER(:skill) ORDER BY p.projectId ASC")
    List<Project> findDistinctBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN FETCH p.projectOwner WHERE p.projectOwner.id = :developerId ORDER BY p.projectId ASC")
    List<Project> findByProjectOwner_Id(@Param("developerId") Long developerId);
}
