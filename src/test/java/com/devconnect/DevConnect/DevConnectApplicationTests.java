package com.devconnect.DevConnect;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:devconnect_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class DevConnectApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void fullDeveloperAndProjectCrudFlowWorksEndToEnd() throws Exception {
        // 1. Create developer
        String devPayload = """
                {
                  "name": "Asha Rao",
                  "email": "asha.lab1@example.test",
                  "phoneNumber": "+91-9876543210",
                  "bio": "Backend engineer working with Java and Spring Boot",
                  "city": "Bengaluru",
                  "yearsOfExperience": 4,
                  "githubUrl": "https://github.com/asha",
                  "linkedInUrl": "https://linkedin.com/in/asha",
                  "skills": ["Java", "Spring Boot", "java"]
                }
                """;
        MvcResult devCreateResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(devPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").isNumber())
                .andExpect(jsonPath("$.developerName").value("Asha Rao"))
                .andExpect(jsonPath("$.developerEmail").value("asha.lab1@example.test"))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andExpect(jsonPath("$.ownedProjects").doesNotExist())
                .andReturn();

        JsonNode devJson = objectMapper.readTree(devCreateResult.getResponse().getContentAsString());
        long devId = devJson.get("developerId").asLong();

        // 2. Duplicate developer email returns 409
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(devPayload))
                .andExpect(status().isConflict());

        // 3. Get developer by ID + unknown ID (404)
        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(devId))
                .andExpect(jsonPath("$.city").value("Bengaluru"));

        mockMvc.perform(get("/api/v1/developers/99999"))
                .andExpect(status().isNotFound());

        // 4. List developers and search by skill (case-insensitive)
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].developerId", hasItem((int) devId)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].developerId", hasItem((int) devId)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "nonexistent-skill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // 5. Partial PATCH developer preserves untouched fields and rejects explicit null for required fields
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Pune\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.developerName").value("Asha Rao"))
                .andExpect(jsonPath("$.skills", hasItem("Java")));

        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest());

        // 6. Full PUT replace developer
        String devReplace = """
                {
                  "name": "Asha Rao Updated",
                  "email": "asha.lab1@example.test",
                  "phoneNumber": "+91-9876543210",
                  "bio": "Staff Java architect",
                  "city": "Hyderabad",
                  "yearsOfExperience": 5.5,
                  "githubUrl": "https://github.com/asha-v2",
                  "linkedInUrl": "https://linkedin.com/in/asha-v2",
                  "skills": ["Kotlin", "PostgreSQL"]
                }
                """;
        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(devReplace))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerName").value("Asha Rao Updated"))
                .andExpect(jsonPath("$.city").value("Hyderabad"))
                .andExpect(jsonPath("$.skills", contains("Kotlin", "PostgreSQL")));

        // 7. Create project under developer + unknown owner (404)
        String projectPayload = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Collaboration platform for developers",
                  "ownerId": %d,
                  "skills": ["Java", "Spring Boot", "java"],
                  "gitHubUrl": "https://github.com/asha/devconnect",
                  "memberIds": [%d]
                }
                """.formatted(devId, devId);

        MvcResult projCreateResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isNumber())
                .andExpect(jsonPath("$.ownerId").value(devId))
                .andExpect(jsonPath("$.ownerName").value("Asha Rao Updated"))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andExpect(jsonPath("$.projectOwner").doesNotExist())
                .andReturn();

        long projectId = objectMapper.readTree(projCreateResult.getResponse().getContentAsString())
                .get("projectId").asLong();

        // Duplicate project title for same owner -> 409
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload))
                .andExpect(status().isConflict());

        // Unknown owner -> 404
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Orphan Project",
                                  "projectDescription": "Missing owner",
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // 8. Project reads, search by skill, and lookup by developer ID
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"));

        mockMvc.perform(get("/api/v1/projects/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/developer/99999"))
                .andExpect(status().isNotFound());

        // 9. Project PATCH & PUT
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gitHubUrl\":\"https://github.com/asha/devconnect-v2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gitHubUrl").value("https://github.com/asha/devconnect-v2"))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"));

        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect API v2",
                                  "projectDescription": "Updated full description",
                                  "ownerId": %d,
                                  "skills": ["Docker", "PostgreSQL"],
                                  "gitHubUrl": "https://github.com/asha/devconnect-final",
                                  "memberIds": [%d]
                                }
                                """.formatted(devId, devId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API v2"))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Docker", "PostgreSQL")));
    }
}
