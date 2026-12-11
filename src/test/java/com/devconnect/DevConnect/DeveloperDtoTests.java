package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DeveloperDtoTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validCreateDeveloperRequestPassesValidation() {
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Dhinakar");
        request.setEmail("dhinakar@example.com");
        request.setPhoneNumber("+91 9876543210");
        request.setBio("Backend developer");
        request.setCity("Bengaluru");
        request.setYearsOfExperience(2.0);
        request.setSkills(List.of("Java", "Spring Boot"));

        Set<ConstraintViolation<CreateDeveloperRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), () -> "Expected no violations, got: " + violations);
    }

    @Test
    void invalidCreateDeveloperRequestFailsValidation() {
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("A");
        request.setEmail("not-an-email");
        request.setPhoneNumber("abc");
        request.setYearsOfExperience(-1.0);

        Set<ConstraintViolation<CreateDeveloperRequest>> violations = validator.validate(request);
        assertEquals(4, violations.size());
    }

    @Test
    void developerResponseFromEntityMapsAllFields() {
        Developer developer = new Developer("Dhinakar", "dhinakar@example.com", "9876543210");
        developer.setId(1L);
        developer.setBio("Backend dev");
        developer.setCity("Bengaluru");
        developer.setLinkedInURL("https://linkedin.com/in/dhinakar");
        developer.setGitHubURL("https://github.com/Dhinakarg");
        developer.setYearsOfExperience(2.5);
        developer.addSkill(new Skill("Java", "Backend"));
        developer.addSkill(new Skill("PostgreSQL", "Database"));

        DeveloperResponse response = DeveloperResponse.fromEntity(developer);

        assertEquals(1L, response.getId());
        assertEquals("Dhinakar", response.getName());
        assertEquals("dhinakar@example.com", response.getEmail());
        assertEquals("9876543210", response.getPhoneNumber());
        assertEquals("Backend dev", response.getBio());
        assertEquals("Bengaluru", response.getCity());
        assertEquals("https://linkedin.com/in/dhinakar", response.getLinkedInURL());
        assertEquals("https://github.com/Dhinakarg", response.getGitHubURL());
        assertEquals(2.5, response.getYearsOfExperience());
        assertEquals(List.of("Java", "PostgreSQL"), response.getSkills());
        assertNotNull(response.getCreatedAt());
    }
}

