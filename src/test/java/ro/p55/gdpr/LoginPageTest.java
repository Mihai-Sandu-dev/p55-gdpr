package ro.p55.gdpr;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
class LoginPageTest {

	@Autowired
	MockMvc mvc;

	@Test
	void everyInputHasALabel() throws Exception {
		mvc.perform(get("/login"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("<label for=\"username\">")))
			.andExpect(content().string(containsString("id=\"username\"")))
			.andExpect(content().string(containsString("<label for=\"password\">")))
			.andExpect(content().string(containsString("id=\"password\"")))
			.andExpect(content().string(not(containsString("role=\"alert\""))));
	}

	@Test
	void aFailedLoginShowsTheErrorToScreenReaders() throws Exception {
		mvc.perform(get("/login").param("error", ""))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("role=\"alert\"")));
	}


	@Test
	void anExpiredFormExplainsWhatToDo() throws Exception {
		mvc.perform(get("/login").param("expired", ""))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("role=\"alert\"")))
			.andExpect(content().string(containsString("Pagina de autentificare a expirat")));
	}

}
