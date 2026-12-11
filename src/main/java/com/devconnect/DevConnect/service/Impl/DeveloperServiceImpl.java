package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId)
                .map(DeveloperResponse::fromEntity)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream()
                .map(DeveloperResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if ((request.getEmail() != null && getDeveloperByEmail(request.getEmail()) != null) ||
                (request.getPhoneNumber() != null && getDeveloperByPhone(request.getPhoneNumber()) != null)) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGitHubURL(request.getGitHubURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponse.fromEntity(developerRepository.save(developer));
    }

    @Override
    public Developer getDeveloperByEmail(String email) {
        return developerRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Developer getDeveloperByPhone(String phoneNo) {
        return developerRepository.findByPhoneNumber(phoneNo).orElse(null);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, ReplaceDeveloperRequest request) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }
        checkDuplicateContact(developerId, request.getEmail(), request.getPhoneNumber());

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGitHubURL(request.getGitHubURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponse.fromEntity(developerRepository.save(existing));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, UpdateDeveloperRequest request) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }
        checkDuplicateContact(developerId, request.getEmail(), request.getPhoneNumber());

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getLinkedInURL() != null) {
            existing.setLinkedInURL(request.getLinkedInURL());
        }
        if (request.getGitHubURL() != null) {
            existing.setGitHubURL(request.getGitHubURL());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkills() != null) {
            existing.setSkills(resolveSkills(request.getSkills()));
        }

        return DeveloperResponse.fromEntity(developerRepository.save(existing));
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> skills = new ArrayList<>();
        if (skillNames == null) {
            return skills;
        }
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                continue;
            }
            String trimmed = skillName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            skills.add(skill);
        }
        return skills;
    }

    private void checkDuplicateContact(Long currentDeveloperId, String email, String phoneNumber) {
        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(other -> !other.getId().equals(currentDeveloperId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
                    });
        }
        if (phoneNumber != null) {
            developerRepository.findByPhoneNumber(phoneNumber)
                    .filter(other -> !other.getId().equals(currentDeveloperId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use");
                    });
        }
    }
}
