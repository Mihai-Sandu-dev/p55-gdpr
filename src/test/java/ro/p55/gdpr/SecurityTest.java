package ro.p55.gdpr;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

	@Autowired
	MockMvc mvc;

	@Test
	void aProtectedPageRedirectsToLogin() throws Exception {
		mvc.perform(get("/"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login"));
	}

	@Test
	void theAdminCanLogIn() throws Exception {
		mvc.perform(formLogin("/login")
				.user(TestcontainersConfiguration.ADMIN_EMAIL)
				.password(TestcontainersConfiguration.ADMIN_PASSWORD))
			.andExpect(redirectedUrl("/"));
	}

	@Test
	void aWrongPasswordReturnsToLoginWithAnError() throws Exception {
		mvc.perform(formLogin("/login")
				.user(TestcontainersConfiguration.ADMIN_EMAIL)
				.password("wrong-" + TestcontainersConfiguration.ADMIN_PASSWORD))
			.andExpect(redirectedUrl("/login?error"));
	}


	// Bug on live: a login form opened before a restart (redeploy, sleep, expired
	// session) carries a stale CSRF token and ended on a Whitelabel 403 page.
	@Test
	void aLoginFormWithAStaleCsrfTokenGoesBackToLogin() throws Exception {
		mvc.perform(post("/login")
				.param("username", TestcontainersConfiguration.ADMIN_EMAIL)
				.param("password", TestcontainersConfiguration.ADMIN_PASSWORD)
				.with(csrf().useInvalidToken()))
			.andExpect(redirectedUrl("/login?expired"));
	}

	@Test
	void aLoginFormWithoutACsrfTokenGoesBackToLogin() throws Exception {
		mvc.perform(post("/login")
				.param("username", TestcontainersConfiguration.ADMIN_EMAIL)
				.param("password", TestcontainersConfiguration.ADMIN_PASSWORD))
			.andExpect(redirectedUrl("/login?expired"));
	}

	@Test
	void theErrorPageIsReachableWithoutLogin() throws Exception {
		mvc.perform(get("/error"))
			.andExpect(status().is(not(anyOf(
					both(greaterThanOrEqualTo(300)).and(lessThan(400)), // any redirect, not only 302
					oneOf(401, 403)))));
	}


	@Test
	void aLogoutWithAStaleCsrfTokenGoesBackToLogin() throws Exception {
		mvc.perform(post("/logout").with(csrf().useInvalidToken()))
			.andExpect(redirectedUrl("/login?logout"));
	}

	@Test
	void aLogoutWithoutACsrfTokenGoesBackToLogin() throws Exception {
		mvc.perform(post("/logout"))
			.andExpect(redirectedUrl("/login?logout"));
	}

}
