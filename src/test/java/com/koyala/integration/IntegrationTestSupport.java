package com.koyala.integration;

import org.springframework.test.context.DynamicPropertyRegistry;

/**
 * Shared datasource wiring for integration tests.
 * Prefers Testcontainers when Docker is available; otherwise uses local PostgreSQL.
 */
final class IntegrationTestSupport {

    private IntegrationTestSupport() {
    }

    static void registerLocalPostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/koyala"));
        registry.add("spring.datasource.username",
                () -> System.getenv().getOrDefault("DB_USERNAME", "koyala"));
        registry.add("spring.datasource.password",
                () -> System.getenv().getOrDefault("DB_PASSWORD", "koyala"));
        registry.add("spring.ai.openai.api-key", () -> "not-configured");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }
}
