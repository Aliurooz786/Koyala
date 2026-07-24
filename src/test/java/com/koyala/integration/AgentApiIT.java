package com.koyala.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AgentApiIT {

    private static final String VALID_PROMPT =
            "You are a senior software architect focused on scalability and trade-offs.";

    private static UUID teamId;
    private static UUID agentId;

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        IntegrationTestSupport.registerLocalPostgres(registry);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void createTeamForAgents() throws Exception {
        String body = """
                {
                  "name": "Engineering Council",
                  "description": "Software Design Discussion Team"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        teamId = UUID.fromString(root.path("data").path("id").asText());
        assertThat(teamId).isNotNull();
    }

    @Test
    @Order(2)
    void createAgent_returnsCreated() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "name": "Architect",
                  "description": "System Design Expert",
                  "systemPrompt": "%s",
                  "status": "ACTIVE"
                }
                """.formatted(teamId, VALID_PROMPT);

        MvcResult result = mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Architect"))
                .andExpect(jsonPath("$.data.teamId").value(teamId.toString()))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.systemPrompt").value(VALID_PROMPT))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        agentId = UUID.fromString(root.path("data").path("id").asText());
    }

    @Test
    @Order(3)
    void getAgent_returnsAgent() throws Exception {
        mockMvc.perform(get("/api/agents/{id}", agentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(agentId.toString()))
                .andExpect(jsonPath("$.data.name").value("Architect"));
    }

    @Test
    @Order(4)
    void listTeamAgents_includesCreatedAgent() throws Exception {
        mockMvc.perform(get("/api/teams/{teamId}/agents", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data[0].teamId").value(teamId.toString()));
    }

    @Test
    @Order(5)
    void updateAgent_updatesFields() throws Exception {
        String body = """
                {
                  "name": "Backend Engineer",
                  "description": "API specialist",
                  "systemPrompt": "You are a senior backend engineer focused on Spring Boot APIs.",
                  "status": "INACTIVE"
                }
                """;

        mockMvc.perform(put("/api/agents/{id}", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Backend Engineer"))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    @Order(6)
    void createAgent_invalidTeam_returns404() throws Exception {
        UUID unknownTeamId = UUID.randomUUID();
        String body = """
                {
                  "teamId": "%s",
                  "name": "Architect",
                  "systemPrompt": "%s"
                }
                """.formatted(unknownTeamId, VALID_PROMPT);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("TEAM_NOT_FOUND"));
    }

    @Test
    @Order(7)
    void createAgent_invalidPrompt_returns400() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "name": "Architect",
                  "systemPrompt": "too short"
                }
                """.formatted(teamId);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(8)
    void createAgent_emptyName_returns400() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "name": "",
                  "systemPrompt": "%s"
                }
                """.formatted(teamId, VALID_PROMPT);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(9)
    void getAgent_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/agents/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("AGENT_NOT_FOUND"));
    }

    @Test
    @Order(10)
    void deleteAgent_removesAgent() throws Exception {
        mockMvc.perform(delete("/api/agents/{id}", agentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/agents/{id}", agentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("AGENT_NOT_FOUND"));
    }
}
