package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

/** The security headers of D-021, on every kind of response, and CORS closed (Lab 2, F). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SecurityHeadersTest {

	static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
			+ "font-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

	static final String EVIL_ORIGIN = "https://evil.example";

	@Autowired
	MockMvc mvc;

	/** A page, a redirect to login, a 403 and the health check. */
	List<RequestBuilder> responses() {
		return List.of(
				get("/login"),
				get("/"),
				get("/admin/users").with(user("op@test.invalid").roles("OPERATOR")),
				get("/health"));
	}

	@Test
	void everyResponseHasTheContentSecurityPolicy() throws Exception {
		for (RequestBuilder request : responses()) {
			mvc.perform(request).andExpect(header().string("Content-Security-Policy", CSP));
		}
	}

	@Test
	void theContentSecurityPolicyAllowsNoInlineScriptAndNoOtherOrigin() throws Exception {
		String csp = mvc.perform(get("/login")).andReturn().getResponse().getHeader("Content-Security-Policy");
		assertThat(csp)
			.contains("script-src 'self'")
			.doesNotContain("unsafe-inline", "unsafe-eval", "http:", "https:", "*");
	}

	@Test
	void httpsResponsesHaveHsts() throws Exception {
		for (RequestBuilder request : List.of(get("/login").secure(true), get("/").secure(true), get("/health").secure(true))) {
			mvc.perform(request)
				.andExpect(header().string("Strict-Transport-Security", "max-age=31536000 ; includeSubDomains"));
		}
	}

	@Test
	void plainHttpResponsesHaveNoHsts() throws Exception {
		mvc.perform(get("/login")).andExpect(header().doesNotExist("Strict-Transport-Security"));
	}

	@Test
	void everyResponseSendsNoReferrer() throws Exception {
		for (RequestBuilder request : responses()) {
			mvc.perform(request).andExpect(header().string("Referrer-Policy", "no-referrer"));
		}
	}

	@Test
	void noPageCanBeFramed() throws Exception {
		for (RequestBuilder request : responses()) {
			ResultActions result = mvc.perform(request);
			result.andExpect(header().string("X-Frame-Options", "DENY"));
			String csp = result.andReturn().getResponse().getHeader("Content-Security-Policy");
			assertThat(csp).contains("frame-ancestors 'none'");
		}
	}

	@Test
	void aPreflightFromAnotherOriginIsNotAllowed() throws Exception {
		mvc.perform(options("/login")
				.header("Origin", EVIL_ORIGIN)
				.header("Access-Control-Request-Method", "POST"))
			.andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
			.andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
	}

	@Test
	void aRequestFromAnotherOriginGetsNoCorsHeaders() throws Exception {
		mvc.perform(get("/login").header("Origin", EVIL_ORIGIN))
			.andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
			.andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
		mvc.perform(get("/").with(user("op@test.invalid").roles("OPERATOR")).header("Origin", EVIL_ORIGIN))
			.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}

}
