package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.web.WebEndpointsSupplier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	WebEndpointsSupplier webEndpoints;

	@Test
	void healthIsUpWithTheDatabaseAndShowsNoDetails() throws Exception {
		// Actuator always lists the probe group names; they reveal nothing about the DB.
		mvc.perform(get("/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.components").doesNotExist())
			.andExpect(jsonPath("$.details").doesNotExist());
	}

	@Test
	void livenessIsPublicAndUp() throws Exception {
		mvc.perform(get("/health/liveness"))
			.andExpect(status().isOk())
			.andExpect(content().json("{\"status\":\"UP\"}", org.springframework.test.json.JsonCompareMode.STRICT));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/actuator/env", "/actuator/heapdump", "/env", "/heapdump" })
	@WithMockUser(roles = "ADMIN")
	void onlyHealthIsExposed(String path) throws Exception {
		// Was 404 only; since D-019 denies every path not listed, an admin gets 403 here.
		// Changed with the user's OK (2026-12-16): 403 or 404, never a 2xx. The exposure
		// itself is checked without security in actuatorExposesOnlyHealthOnTheWeb.
		mvc.perform(get(path)).andExpect(status().is(oneOf(403, 404)));
	}

	@Test
	void actuatorExposesOnlyHealthOnTheWeb() {
		assertThat(webEndpoints.getEndpoints())
			.extracting(endpoint -> endpoint.getEndpointId().toString())
			.containsExactly("health");
	}

}
