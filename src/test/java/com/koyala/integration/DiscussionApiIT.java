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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DiscussionApiIT {

    private static UUID teamId;
    private static UUID discussionId;

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        IntegrationTestSupport.registerLocalPostgres(registry);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Order(1)
    void createTeamForDiscussion() throws Exception {
        String body = """
                {
                  "name": "Architecture Council",
                  "description": "Discussion lifecycle verification team"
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
    void startDiscussion_returnsProcessing() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "topic": "Analyze attached PRD",
                  "question": "Suggest MVP scope for Koyala",
                  "discussionMode": "INDEPENDENT"
                }
                """.formatted(teamId);

        MvcResult result = mockMvc.perform(post("/api/discussions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.teamId").value(teamId.toString()))
                .andExpect(jsonPath("$.data.topic").value("Analyze attached PRD"))
                .andExpect(jsonPath("$.data.question").value("Suggest MVP scope for Koyala"))
                .andExpect(jsonPath("$.data.discussionMode").value("INDEPENDENT"))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        discussionId = UUID.fromString(root.path("data").path("id").asText());
    }

    @Test
    @Order(3)
    void getDiscussion_returnsCreatedDiscussion() throws Exception {
        mockMvc.perform(get("/api/discussions/{id}", discussionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(discussionId.toString()))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"))
                .andExpect(jsonPath("$.data.teamName").value("Architecture Council"));
    }

    @Test
    @Order(4)
    void getHistory_includesDiscussion() throws Exception {
        mockMvc.perform(get("/api/discussions/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    @Order(5)
    void getHistory_byTeam_filters() throws Exception {
        mockMvc.perform(get("/api/discussions/history").param("teamId", teamId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].teamId").value(teamId.toString()));
    }

    @Test
    @Order(6)
    void startDiscussion_unknownTeam_returns404() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "topic": "Analyze attached PRD",
                  "question": "Suggest MVP scope for Koyala"
                }
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/discussions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("TEAM_NOT_FOUND"));
    }

    @Test
    @Order(7)
    void startDiscussion_shortTopic_returnsValidationError() throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "topic": "Hi",
                  "question": "Suggest MVP scope for Koyala"
                }
                """.formatted(teamId);

        mockMvc.perform(post("/api/discussions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(8)
    void getDiscussion_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/discussions/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("DISCUSSION_NOT_FOUND"));
    }

    @Test
    @Order(9)
    void discussionPersistedInDatabase() {
        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM discussions
                        WHERE id = ?
                          AND status = 'PROCESSING'
                          AND discussion_mode = 'INDEPENDENT'
                        """,
                Integer.class,
                discussionId);
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Order(10)
    void flywayV5Applied() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '5' AND success = true",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }
}
