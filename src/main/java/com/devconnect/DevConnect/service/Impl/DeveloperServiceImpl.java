package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).orElse(null);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill);
    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {
        if ((newDeveloper.getEmail() != null && getDeveloperByEmail(newDeveloper.getEmail()) != null) ||
                (newDeveloper.getPhoneNumber() != null && getDeveloperByPhone(newDeveloper.getPhoneNumber()) != null)) {
            return null;
        }

        if (newDeveloper.getCreatedAt() == null) {
            newDeveloper.setCreatedAt(LocalDateTime.now());
        }
        return developerRepository.save(newDeveloper);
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
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }

        newDeveloper.setId(developerId);
        if (newDeveloper.getCreatedAt() == null) {
            newDeveloper.setCreatedAt(existing.getCreatedAt());
        }
        return developerRepository.save(newDeveloper);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }

        if (updatedValues.containsKey("name")) {
            existing.setName((String) updatedValues.get("name"));
        }
        if (updatedValues.containsKey("email")) {
            existing.setEmail((String) updatedValues.get("email"));
        }
        if (updatedValues.containsKey("phoneNumber")) {
            existing.setPhoneNumber((String) updatedValues.get("phoneNumber"));
        }
        if (updatedValues.containsKey("bio")) {
            existing.setBio((String) updatedValues.get("bio"));
        }
        if (updatedValues.containsKey("city")) {
            existing.setCity((String) updatedValues.get("city"));
        }
        if (updatedValues.containsKey("linkedInURL")) {
            existing.setLinkedInURL((String) updatedValues.get("linkedInURL"));
        }
        if (updatedValues.containsKey("gitHubURL")) {
            existing.setGitHubURL((String) updatedValues.get("gitHubURL"));
        }
        if (updatedValues.containsKey("yearsOfExperience")) {
            Object yoe = updatedValues.get("yearsOfExperience");
            existing.setYearsOfExperience(yoe != null ? ((Number) yoe).doubleValue() : null);
        }
        if (updatedValues.containsKey("skills")) {
            Object rawSkills = updatedValues.get("skills");
            if (rawSkills instanceof List<?> list) {
                List<Skill> skillList = new ArrayList<>();
                for (Object item : list) {
                    if (item instanceof Skill s) {
                        skillList.add(s);
                    } else if (item instanceof Map<?, ?> map) {
                        Object name = map.get("name");
                        Object category = map.get("category");
                        if (name != null) {
                            skillList.add(new Skill(name.toString(), category != null ? category.toString() : "General"));
                        }
                    }
                }
                existing.setSkills(skillList);
            }
        }

        return developerRepository.save(existing);
    }
}
