package com.koyala.integration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@ActiveProfiles("test")
class KoyalaApplicationIT {

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        IntegrationTestSupport.registerLocalPostgres(registry);
    }

    @Test
    void contextLoads() {
        // Spring context + Flyway + AI beans load successfully
    }
}
