package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findBySkillsContaining(String skill);
    List<Project> findByOwner_IdOrMembersContaining(Long ownerId, Long memberId);
    boolean existsByGithubUrl(String githubUrl);
}

