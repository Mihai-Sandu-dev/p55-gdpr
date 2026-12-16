package ro.p55.gdpr;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * The full role × route matrix (D-019, Lab 2: "matricea rol × rută (401 și 403)").
 * The expected table is written here, not read from SecurityConfig, so the test checks
 * the config instead of repeating it. Which role sees which page is provisional (Q-019).
 * Routes without a controller yet answer 404 to an allowed role: what counts is that
 * security lets the request through.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class RoleMatrixTest {

	static final String ANONYMOUS = "ANONYMOUS";
	static final List<String> ROLES = List.of(ANONYMOUS, "OPERATOR", "RESPONSIBLE", "ADMIN");
	static final Set<String> PUBLIC = Set.of(ANONYMOUS, "OPERATOR", "RESPONSIBLE", "ADMIN");
	static final Set<String> STAFF = Set.of("OPERATOR", "RESPONSIBLE", "ADMIN");

	record Route(String method, String path, Set<String> allowed) {
		@Override
		public String toString() {
			return method + " " + path;
		}
	}

	static final List<Route> ROUTES = List.of(
			new Route("GET", "/login", PUBLIC),
			new Route("GET", "/health", PUBLIC),
			new Route("GET", "/error", PUBLIC),
			new Route("GET", "/", STAFF),
			new Route("GET", "/requests", STAFF),
			new Route("GET", "/requests/42", STAFF),
			new Route("GET", "/audit", STAFF),
			new Route("GET", "/statistics", STAFF),
			new Route("GET", "/compliance", Set.of("RESPONSIBLE", "ADMIN")),
			new Route("GET", "/systems", Set.of("ADMIN")),
			new Route("GET", "/admin/users", Set.of("ADMIN")),
			new Route("POST", "/admin/users", Set.of("ADMIN")),
			new Route("POST", "/requests/42/erasure/approve", Set.of("RESPONSIBLE")),
			new Route("GET", "/not-a-listed-page", Set.of()));

	static Stream<Arguments> matrix() {
		List<Arguments> cases = new ArrayList<>();
		for (Route route : ROUTES) {
			for (String role : ROLES) {
				for (MediaType accept : List.of(MediaType.TEXT_HTML, MediaType.APPLICATION_JSON)) {
					cases.add(Arguments.of(route, role, accept));
				}
			}
		}
		return cases.stream();
	}

	@Autowired
	MockMvc mvc;

	@ParameterizedTest(name = "{0} as {1}, Accept {2}")
	@MethodSource("matrix")
	void eachRoleGetsOnlyItsRoutes(Route route, String role, MediaType accept) throws Exception {
		MockHttpServletRequestBuilder request = ("POST".equals(route.method()) ? post(route.path()).with(csrf())
				: get(route.path())).accept(accept);
		if (!ANONYMOUS.equals(role)) {
			request.with(user("staff@test.invalid").roles(role));
		}
		var result = mvc.perform(request);

		if (route.allowed().contains(role)) {
			result.andExpect(status().is(not(anyOf(oneOf(401, 403),
					both(greaterThanOrEqualTo(300)).and(lessThan(400))))));
		}
		else if (ANONYMOUS.equals(role) && accept.equals(MediaType.TEXT_HTML)) {
			result.andExpect(redirectedUrl("/login"));
		}
		else if (ANONYMOUS.equals(role)) {
			result.andExpect(status().isUnauthorized());
		}
		else {
			result.andExpect(status().isForbidden());
		}
	}

}
