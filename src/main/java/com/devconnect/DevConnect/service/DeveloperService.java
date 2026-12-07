package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Map;

public interface DeveloperService {

    List<Developer> getAllDevelopers();

    Developer getDeveloperById(Long developerId);

    List<Developer> getDevelopersBySkill(String skill);

    Developer createDeveloper(Developer newDeveloper);

    Developer getDeveloperByEmail(String email);

    Developer getDeveloperByPhone(String phoneNo);

    Developer replaceDeveloper(Long developerId, Developer newDeveloper);

    Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);
}
