package com.iglooist.flatlet

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

/**
 * Smoke test: boots the full Spring application context (all beans, incl. the
 * MongoDB configuration) to catch wiring/startup regressions.
 *
 * Requires the `MONGO_*` environment variables to be set (see `application.yaml`) —
 * placeholders are resolved during context startup. This is currently the only test
 * in the project; controllers/helpers/DAOs have no unit or integration coverage.
 */
@SpringBootTest
class FlatletApplicationTests {

	@Test
	fun contextLoads() {
	}

}
