package com.koyala.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Optional Testcontainers smoke test.
 * Enable with: TESTCONTAINERS_ENABLED=true mvn test
 * Requires a working Docker daemon.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "TESTCONTAINERS_ENABLED", matches = "true")
class PostgresTestcontainersIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("koyala")
            .withUsername("koyala")
            .withPassword("koyala");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.ai.openai.api-key", () -> "not-configured");
    }

    @Test
    void contextLoadsWithTestcontainersPostgres() {
        // Verifies Flyway + JPA against an ephemeral Postgres container
    }
}
