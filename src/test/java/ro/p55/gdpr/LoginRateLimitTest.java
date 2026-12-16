package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import ro.p55.gdpr.security.LoginRateLimit;

/**
 * The login rate limit of D-020: 5 failures per email + IP, 20 per IP, both locked for
 * 15 minutes, kept in the database as hashes, the same answer for every email. Each test
 * uses its own client addresses (True-Client-IP), so the tests do not lock each other.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class LoginRateLimitTest {

	static final String ADMIN = TestcontainersConfiguration.ADMIN_EMAIL;
	static final String PASSWORD = TestcontainersConfiguration.ADMIN_PASSWORD;
	static final String WRONG = "wrong-" + PASSWORD;

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcClient jdbc;

	@Autowired
	LoginRateLimit rateLimit;

	MockHttpServletResponse login(String email, String password, String ip) throws Exception {
		return mvc.perform(post("/login")
				.param("username", email)
				.param("password", password)
				.header("True-Client-IP", ip)
				.with(csrf()))
			.andReturn()
			.getResponse();
	}

	@Test
	void fiveFailuresLockTheEmailFromThatAddressEvenForTheRightPassword() throws Exception {
		for (int i = 1; i <= 5; i++) {
			assertThat(login(ADMIN, WRONG, "10.1.0.1").getRedirectedUrl()).isEqualTo("/login?error");
		}
		assertThat(login(ADMIN, PASSWORD, "10.1.0.1").getRedirectedUrl()).isEqualTo("/login?locked");
	}

	@Test
	void theSameEmailFromAnotherAddressIsNotLocked() throws Exception {
		for (int i = 1; i <= 5; i++) {
			login(ADMIN, WRONG, "10.2.0.1");
		}
		assertThat(login(ADMIN, PASSWORD, "10.2.0.1").getRedirectedUrl()).isEqualTo("/login?locked");
		assertThat(login(ADMIN, PASSWORD, "10.2.0.2").getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void twentyFailuresFromOneAddressLockThatAddressForEveryEmail() throws Exception {
		for (int i = 1; i <= 20; i++) {
			assertThat(login("person" + i + "@test.invalid", WRONG, "10.3.0.1").getRedirectedUrl())
				.isEqualTo("/login?error");
		}
		assertThat(login(ADMIN, PASSWORD, "10.3.0.1").getRedirectedUrl()).isEqualTo("/login?locked");
		assertThat(login(ADMIN, PASSWORD, "10.3.0.2").getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void anExistingAndAnUnknownEmailGetTheSameAnswers() throws Exception {
		List<String> existing = new ArrayList<>();
		List<String> unknown = new ArrayList<>();
		for (int i = 1; i <= 7; i++) {
			existing.add(answer(login(ADMIN, WRONG, "10.4.0.1")));
			unknown.add(answer(login("nobody@test.invalid", WRONG, "10.4.0.2")));
		}
		assertThat(existing).isEqualTo(unknown);
		assertThat(existing).contains("302 /login?error", "302 /login?locked");
	}

	private static String answer(MockHttpServletResponse response) throws Exception {
		return response.getStatus() + " " + response.getRedirectedUrl() + response.getContentAsString();
	}

	@Test
	void aSuccessfulLoginClearsTheFailuresOfThatEmailAndAddress() throws Exception {
		for (int i = 1; i <= 4; i++) {
			login(ADMIN, WRONG, "10.5.0.1");
		}
		assertThat(login(ADMIN, PASSWORD, "10.5.0.1").getRedirectedUrl()).isEqualTo("/");
		for (int i = 1; i <= 4; i++) {
			login(ADMIN, WRONG, "10.5.0.1");
		}
		assertThat(login(ADMIN, PASSWORD, "10.5.0.1").getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void theLockEndsAfterFifteenMinutes() throws Exception {
		for (int i = 1; i <= 5; i++) {
			login(ADMIN, WRONG, "10.6.0.1");
		}
		assertThat(login(ADMIN, PASSWORD, "10.6.0.1").getRedirectedUrl()).isEqualTo("/login?locked");

		jdbc.sql("""
				update rate_limits
				   set locked_until = now() - interval '1 second',
				       window_start = now() - interval '16 minutes'
				 where locked_until is not null""").update();

		assertThat(login(ADMIN, PASSWORD, "10.6.0.1").getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void theCountersHoldOnlyHashesNeverAnEmailOrAnAddress() throws Exception {
		login("hashme@test.invalid", WRONG, "10.7.0.1");

		List<String> columns = jdbc.sql("""
				select column_name from information_schema.columns
				 where table_name = 'rate_limits' order by column_name""").query(String.class).list();
		assertThat(columns).containsExactly("failures", "key_hash", "locked_until", "scope", "window_start");

		List<Map<String, Object>> rows = jdbc.sql("select scope, key_hash from rate_limits").query().listOfRows();
		assertThat(rows).isNotEmpty();
		for (Map<String, Object> row : rows) {
			assertThat((byte[]) row.get("key_hash")).hasSize(32);
			assertThat(new String((byte[]) row.get("key_hash"), java.nio.charset.StandardCharsets.ISO_8859_1))
				.doesNotContain("hashme", "10.7.0.1");
		}
	}

	@Test
	void forgedForwardedForHeadersDoNotEscapeTheLimit() throws Exception {
		// Without True-Client-IP, outside production, the key is the connection's own
		// address: a different X-Forwarded-For on every try must not reset the count.
		for (int i = 1; i <= 5; i++) {
			mvc.perform(post("/login")
					.param("username", "forged@test.invalid")
					.param("password", WRONG)
					.header("X-Forwarded-For", "203.0.113." + i)
					.with(csrf()));
		}
		mvc.perform(post("/login")
				.param("username", "forged@test.invalid")
				.param("password", WRONG)
				.header("X-Forwarded-For", "203.0.113.99")
				.with(csrf()))
			.andExpect(redirectedUrl("/login?locked"));
	}

	@Test
	void withoutAClientAddressOnlyTheEmailLimitApplies() {
		// Production without True-Client-IP (D-020): a fixed fallback key per email,
		// and no per-address counter.
		for (int i = 1; i <= 25; i++) {
			rateLimit.recordFailure("fallback" + i + "@test.invalid", Optional.empty());
		}
		assertThat(rateLimit.isLocked("fallback1@test.invalid", Optional.empty())).isFalse();
		assertThat(rateLimit.isLocked("other@test.invalid", Optional.empty())).isFalse();

		for (int i = 1; i <= 4; i++) {
			rateLimit.recordFailure("fallback1@test.invalid", Optional.empty());
		}
		assertThat(rateLimit.isLocked("fallback1@test.invalid", Optional.empty())).isTrue();
		assertThat(rateLimit.isLocked("FallBack1@Test.Invalid ", Optional.empty())).isTrue();
	}

	@Test
	void theLockedPageSaysWhatToDoWithoutNamingTheAccount() throws Exception {
		mvc.perform(get("/login").param("locked", ""))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("role=\"alert\"")))
			.andExpect(content().string(containsString("Prea multe încercări de autentificare")))
			.andExpect(content().string(containsString("15 minute")));
	}

}
