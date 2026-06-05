package com.barhop.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test — verifies the Spring application context loads correctly.
 *
 * Uses the "test" profile which swaps PostgreSQL for H2 and disables Flyway,
 * so this test runs without a real database (CI-friendly).
 *
 * For full integration tests with PostgreSQL, run docker-compose first:
 *   docker-compose up -d postgres
 */
@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Test
    void contextLoads() {
        // Passes if the application context starts successfully
    }
}
