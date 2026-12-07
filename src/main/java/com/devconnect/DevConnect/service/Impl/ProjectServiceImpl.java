package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillsContaining(skill);
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        return projectRepository.findByOwner_IdOrMembersContaining(id, id);
    }

    @Override
    public Project createProject(Project project) {
        if (project.getGithubUrl() != null && projectRepository.existsByGithubUrl(project.getGithubUrl())) {
            return null;
        }

        if (project.getCreatedAt() == null) {
            project.setCreatedAt(LocalDateTime.now());
        }
        return projectRepository.save(project);
    }

    @Override
    public Project replaceProject(Long id, Project project) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        project.setProjectId(id);
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(existing.getCreatedAt());
        }
        return projectRepository.save(project);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        if (updatedValues.containsKey("projectTitle")) {
            existing.setProjectTitle((String) updatedValues.get("projectTitle"));
        }
        if (updatedValues.containsKey("description")) {
            existing.setDescription((String) updatedValues.get("description"));
        }
        if (updatedValues.containsKey("githubUrl")) {
            existing.setGithubUrl((String) updatedValues.get("githubUrl"));
        }
        if (updatedValues.containsKey("ownerId")) {
            Object ownerObj = updatedValues.get("ownerId");
            if (ownerObj != null) {
                Long ownerId = ((Number) ownerObj).longValue();
                existing.setOwner(developerRepository.findById(ownerId).orElse(null));
            } else {
                existing.setOwner(null);
            }
        }
        if (updatedValues.containsKey("skills")) {
            existing.setSkills((List<String>) updatedValues.get("skills"));
        }
        if (updatedValues.containsKey("members")) {
            List<?> rawMembers = (List<?>) updatedValues.get("members");
            if (rawMembers == null) {
                existing.setMembers(null);
            } else {
                List<Long> members = new ArrayList<>();
                for (Object member : rawMembers) {
                    if (member instanceof Number) {
                        members.add(((Number) member).longValue());
                    }
                }
                existing.setMembers(members);
            }
        }

        return projectRepository.save(existing);
    }

    @Override
    public boolean deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            return false;
        }
        projectRepository.deleteById(id);
        return true;
    }
}
