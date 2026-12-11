package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    Developer getDeveloperByEmail(String email);

    Developer getDeveloperByPhone(String phoneNo);

    DeveloperResponse replaceDeveloper(Long developerId, ReplaceDeveloperRequest request);

    DeveloperResponse updateDeveloper(Long developerId, UpdateDeveloperRequest request);
}
