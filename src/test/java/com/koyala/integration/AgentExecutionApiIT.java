package com.koyala.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.koyala.ai.LlmClient;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AgentExecutionApiIT {

    private static final String VALID_PROMPT =
            "You are a senior software architect focused on scalability and trade-offs.";
    private static final String QUESTION =
            "Should Koyala MVP use PostgreSQL or MongoDB?";
    private static final String AI_ANSWER =
            "For Koyala MVP, prefer PostgreSQL for relational integrity and Flyway migrations.";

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private LlmClient llmClient;

    @Test
    @Order(1)
    void createTeamForExecution() throws Exception {
        String body = """
                {
                  "name": "Architecture Review Board",
                  "description": "Team for single-agent execution verification"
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
    void createArchitectAgent() throws Exception {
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
                .andExpect(jsonPath("$.data.name").value("Architect"))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        agentId = UUID.fromString(root.path("data").path("id").asText());
    }

    @Test
    @Order(3)
    void executeArchitectAgent_returnsAiResponse() throws Exception {
        when(llmClient.complete(anyString(), contains("PostgreSQL")))
                .thenReturn(AI_ANSWER);

        String body = """
                {
                  "question": "%s"
                }
                """.formatted(QUESTION);

        mockMvc.perform(post("/api/agents/{agentId}/execute", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.agentId").value(agentId.toString()))
                .andExpect(jsonPath("$.data.agentName").value("Architect"))
                .andExpect(jsonPath("$.data.question").value(QUESTION))
                .andExpect(jsonPath("$.data.response").value(AI_ANSWER))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.createdAt").isNotEmpty());
    }

    @Test
    @Order(4)
    void executeArchitectAgent_persistsExecutionHistory() {
        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM agent_executions
                        WHERE agent_id = ?
                          AND status = 'SUCCESS'
                          AND question = ?
                        """,
                Integer.class,
                agentId,
                QUESTION);

        assertThat(count).isGreaterThanOrEqualTo(1);

        Map<String, Object> row = jdbcTemplate.queryForMap(
                """
                        SELECT agent_id, question, response, status
                        FROM agent_executions
                        WHERE agent_id = ?
                        ORDER BY created_at DESC
                        LIMIT 1
                        """,
                agentId);

        assertThat(row.get("agent_id").toString()).isEqualTo(agentId.toString());
        assertThat(row.get("question")).isEqualTo(QUESTION);
        assertThat(row.get("response")).isEqualTo(AI_ANSWER);
        assertThat(row.get("status")).isEqualTo("SUCCESS");
    }

    @Test
    @Order(5)
    void executeAgent_unknownAgent_returns404() throws Exception {
        String body = """
                {
                  "question": "%s"
                }
                """.formatted(QUESTION);

        mockMvc.perform(post("/api/agents/{agentId}/execute", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("AGENT_NOT_FOUND"));
    }

    @Test
    @Order(6)
    void executeAgent_shortQuestion_returnsValidationError() throws Exception {
        String body = """
                {
                  "question": "Hi"
                }
                """;

        mockMvc.perform(post("/api/agents/{agentId}/execute", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(7)
    void flywayV4Applied() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '4' AND success = true",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }
}
