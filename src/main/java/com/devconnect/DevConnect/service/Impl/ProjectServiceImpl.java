package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(ProjectResponse::fromEntity)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long id) {
        return projectRepository.findProjectsByDeveloperId(id).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request.getGithubUrl() != null && projectRepository.existsByGithubUrl(request.getGithubUrl())) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        project.setGithubUrl(request.getGithubUrl());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        if (request.getOwnerId() != null) {
            project.setOwner(resolveOwner(request.getOwnerId()));
        }

        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, ReplaceProjectRequest request) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        checkDuplicateGithubUrl(id, request.getGithubUrl());

        existing.setProjectTitle(request.getProjectTitle());
        existing.setDescription(request.getDescription());
        existing.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        existing.setGithubUrl(request.getGithubUrl());
        existing.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        if (request.getOwnerId() != null) {
            existing.setOwner(resolveOwner(request.getOwnerId()));
        } else {
            existing.setOwner(null);
        }

        return ProjectResponse.fromEntity(projectRepository.save(existing));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        checkDuplicateGithubUrl(id, request.getGithubUrl());

        if (request.getProjectTitle() != null) {
            existing.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            existing.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubUrl(request.getGithubUrl());
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getOwnerId() != null) {
            existing.setOwner(resolveOwner(request.getOwnerId()));
        }
        if (request.getSkills() != null) {
            existing.setSkills(new ArrayList<>(request.getSkills()));
        }

        return ProjectResponse.fromEntity(projectRepository.save(existing));
    }

    private Developer resolveOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id: " + ownerId));
    }

    private void checkDuplicateGithubUrl(Long currentProjectId, String githubUrl) {
        if (githubUrl != null) {
            projectRepository.findByGithubUrl(githubUrl)
                    .filter(other -> !other.getProjectId().equals(currentProjectId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "GitHub URL already in use");
                    });
        }
    }

    @Override
    @Transactional
    public boolean deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            return false;
        }
        projectRepository.deleteById(id);
        return true;
    }
}
