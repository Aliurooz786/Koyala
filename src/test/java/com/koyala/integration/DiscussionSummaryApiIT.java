package com.koyala.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.koyala.ai.LlmClient;
import com.koyala.service.DiscussionExecutionService;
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

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DiscussionSummaryApiIT {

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

    @Autowired
    private DiscussionExecutionService discussionExecutionService;

    @MockBean
    private LlmClient llmClient;

    @Test
    @Order(1)
    void createTeamAndFourAgents() throws Exception {
        MvcResult teamResult = mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Summary Review Council",
                                  "description": "Team for summary engine verification"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        teamId = UUID.fromString(objectMapper.readTree(teamResult.getResponse().getContentAsString())
                .path("data").path("id").asText());

        createAgent("Architect", "You are a senior software architect focused on scalable MVP design.");
        createAgent("Backend Engineer", "You are a senior backend engineer focused on Spring Boot APIs.");
        createAgent("QA Engineer", "You are a senior QA engineer focused on test strategy and risk.");
        createAgent("Critic", "You are a critical reviewer who challenges weak assumptions.");
    }

    @Test
    @Order(2)
    void executeDiscussionWithFourAgents() throws Exception {
        AtomicInteger counter = new AtomicInteger();
        when(llmClient.complete(anyString(), anyString())).thenAnswer(inv -> {
            int n = counter.incrementAndGet();
            // First 4 calls are agent executions; later call is summary.
            if (n <= 4) {
                return "Agent response #" + n + " for Koyala MVP architecture.";
            }
            return """
                    {
                      "summary": "Koyala MVP should stay modular with Spring Boot and PostgreSQL.",
                      "recommendations": "Prioritize teams, agents, discussions, then summary.",
                      "risks": "Overbuilding debate and RAG too early.",
                      "actionItems": "Ship summary API, verify persistence, then polish UI."
                    }
                    """;
        });

        MvcResult start = mockMvc.perform(post("/api/discussions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamId": "%s",
                                  "topic": "Koyala MVP Architecture",
                                  "question": "Design MVP architecture for Koyala.",
                                  "discussionMode": "INDEPENDENT"
                                }
                                """.formatted(teamId)))
                .andExpect(status().isCreated())
                .andReturn();
        discussionId = UUID.fromString(objectMapper.readTree(start.getResponse().getContentAsString())
                .path("data").path("id").asText());

        var result = discussionExecutionService.executeDiscussionSync(discussionId);
        assertThat(result.getStatus().name()).isIn("COMPLETED", "COMPLETED_WITH_WARNINGS");
    }

    @Test
    @Order(3)
    void generateSummary_persistsAndReturnsFields() throws Exception {
        when(llmClient.complete(anyString(), anyString())).thenReturn("""
                {
                  "summary": "Koyala MVP should stay modular with Spring Boot and PostgreSQL.",
                  "recommendations": "Prioritize teams, agents, discussions, then summary.",
                  "risks": "Overbuilding debate and RAG too early.",
                  "actionItems": "Ship summary API, verify persistence, then polish UI."
                }
                """);

        MvcResult result = mockMvc.perform(post("/api/discussions/{id}/summary", discussionId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.discussionId").value(discussionId.toString()))
                .andExpect(jsonPath("$.data.summary").value(
                        "Koyala MVP should stay modular with Spring Boot and PostgreSQL."))
                .andExpect(jsonPath("$.data.recommendations").value(
                        "Prioritize teams, agents, discussions, then summary."))
                .andExpect(jsonPath("$.data.risks").value(
                        "Overbuilding debate and RAG too early."))
                .andExpect(jsonPath("$.data.actionItems").value(
                        "Ship summary API, verify persistence, then polish UI."))
                .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("createdAt").asText()).isNotBlank();

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM discussion_summaries WHERE discussion_id = ?",
                Integer.class,
                discussionId);
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Order(4)
    void getDiscussion_includesSummary() throws Exception {
        mockMvc.perform(get("/api/discussions/{id}", discussionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.agentResponses.length()").value(4))
                .andExpect(jsonPath("$.data.summary.discussionId").value(discussionId.toString()))
                .andExpect(jsonPath("$.data.summary.summary").isNotEmpty())
                .andExpect(jsonPath("$.data.summary.recommendations").isNotEmpty())
                .andExpect(jsonPath("$.data.summary.risks").isNotEmpty())
                .andExpect(jsonPath("$.data.summary.actionItems").isNotEmpty());
    }

    @Test
    @Order(5)
    void generateSummary_unknownDiscussion_returns404() throws Exception {
        mockMvc.perform(post("/api/discussions/{id}/summary", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("DISCUSSION_NOT_FOUND"));
    }

    @Test
    @Order(6)
    void flywayV7Applied() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '7' AND success = true",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }

    private void createAgent(String name, String prompt) throws Exception {
        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamId": "%s",
                                  "name": "%s",
                                  "description": "%s",
                                  "systemPrompt": "%s",
                                  "status": "ACTIVE"
                                }
                                """.formatted(teamId, name, name + " role", prompt)))
                .andExpect(status().isCreated());
    }
}
