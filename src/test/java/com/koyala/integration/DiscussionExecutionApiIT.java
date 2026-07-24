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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DiscussionExecutionApiIT {

    private static UUID teamId;
    private static UUID discussionTwoAgentsId;
    private static UUID discussionFourAgentsId;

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
    void createTeam() throws Exception {
        String body = """
                {
                  "name": "Multi Agent Council",
                  "description": "Team for multi-agent execution verification"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        teamId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText());
    }

    @Test
    @Order(2)
    void createTwoAgents() throws Exception {
        createAgent("Architect", "You are a senior software architect focused on scalable MVP design.");
        createAgent("Backend Engineer", "You are a senior backend engineer focused on Spring Boot APIs.");
    }

    @Test
    @Order(3)
    void startAndExecuteTwoAgentDiscussion() throws Exception {
        when(llmClient.complete(contains("architect"), anyString()))
                .thenReturn("Architect: use modular Spring Boot services.");
        when(llmClient.complete(contains("backend engineer"), anyString()))
                .thenReturn("Backend: expose REST APIs with PostgreSQL.");

        discussionTwoAgentsId = startDiscussion("Two agent design", "Design MVP architecture for Koyala.");

        mockMvc.perform(post("/api/discussions/{id}/execute", discussionTwoAgentsId))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.discussionId").value(discussionTwoAgentsId.toString()))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"));

        awaitTerminal(discussionTwoAgentsId);

        mockMvc.perform(get("/api/discussions/{id}", discussionTwoAgentsId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.agentResponses.length()").value(2));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM agent_executions WHERE discussion_id = ? AND status = 'SUCCESS'",
                Integer.class,
                discussionTwoAgentsId);
        assertThat(count).isEqualTo(2);
    }

    @Test
    @Order(4)
    void createFourAgentsAndExecuteSync() throws Exception {
        createAgent("QA Engineer", "You are a senior QA engineer focused on test strategy and risk.");
        createAgent("Critic", "You are a critical reviewer who challenges weak assumptions.");

        when(llmClient.complete(contains("architect"), anyString()))
                .thenReturn("Architect recommends clear bounded contexts.");
        when(llmClient.complete(contains("backend engineer"), anyString()))
                .thenReturn("Backend recommends PostgreSQL and Flyway.");
        when(llmClient.complete(contains("QA engineer"), anyString()))
                .thenReturn("QA recommends contract tests and chaos checks.");
        when(llmClient.complete(contains("critical reviewer"), anyString()))
                .thenReturn("Critic warns against over-engineering the MVP.");

        discussionFourAgentsId = startDiscussion(
                "Four agent MVP",
                "Design MVP architecture for Koyala.");

        var result = discussionExecutionService.executeDiscussionSync(discussionFourAgentsId);
        assertThat(result.getStatus().name()).isEqualTo("COMPLETED");

        mockMvc.perform(get("/api/discussions/{id}", discussionFourAgentsId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.agentResponses").isArray())
                .andExpect(jsonPath("$.data.agentResponses.length()").value(4));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM agent_executions WHERE discussion_id = ? AND status = 'SUCCESS'",
                Integer.class,
                discussionFourAgentsId);
        assertThat(count).isEqualTo(4);
    }

    @Test
    @Order(5)
    void executeUnknownDiscussion_returns404() throws Exception {
        mockMvc.perform(post("/api/discussions/{id}/execute", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("DISCUSSION_NOT_FOUND"));
    }

    @Test
    @Order(6)
    void flywayV6Applied() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '6' AND success = true",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }

    private void createAgent(String name, String prompt) throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "name": "%s",
                  "description": "%s",
                  "systemPrompt": "%s",
                  "status": "ACTIVE"
                }
                """.formatted(teamId, name, name + " role", prompt);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value(name));
    }

    private UUID startDiscussion(String topic, String question) throws Exception {
        String body = """
                {
                  "teamId": "%s",
                  "topic": "%s",
                  "question": "%s",
                  "discussionMode": "INDEPENDENT"
                }
                """.formatted(teamId, topic, question);

        MvcResult result = mockMvc.perform(post("/api/discussions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PROCESSING"))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(root.path("data").path("id").asText());
    }

    private void awaitTerminal(UUID discussionId) throws Exception {
        for (int i = 0; i < 40; i++) {
            MvcResult result = mockMvc.perform(get("/api/discussions/{id}", discussionId))
                    .andExpect(status().isOk())
                    .andReturn();
            String status = objectMapper.readTree(result.getResponse().getContentAsString())
                    .path("data").path("status").asText();
            if (!"PROCESSING".equals(status) && !"CREATED".equals(status)) {
                return;
            }
            Thread.sleep(100);
        }
        throw new AssertionError("Discussion did not reach terminal status: " + discussionId);
    }
}
