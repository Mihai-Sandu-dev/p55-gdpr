package ro.p55.gdpr;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
			.andExpect(redirectedUrlPattern("**/login"));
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

}
