package com.barhop.backend;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Full-context smoke test. Requires a running PostgreSQL instance (via Docker
 * Compose or Testcontainers). Disabled in unit-test phase to avoid CI failures
 * when the database is not available.
 *
 * <p>TODO (shared task): Replace with Testcontainers-based setup so this runs
 * automatically in CI alongside the unit tests.
 */
@SpringBootTest
@Disabled("Requires PostgreSQL – run manually or after Testcontainers is wired up")
class BackendApplicationTests {

	@Test
	void contextLoads() {
		// verifies that the Spring application context starts without errors
	}
}