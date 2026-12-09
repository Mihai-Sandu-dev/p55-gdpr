package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import ro.p55.gdpr.security.AdminBootstrap;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AdminBootstrapTest {

	@Autowired
	JdbcClient jdbc;

	@Autowired
	AdminBootstrap bootstrap;

	@Test
	void createsTheAdminFromTheEnvironmentOnlyOnce() throws Exception {
		bootstrap.run(new DefaultApplicationArguments());

		List<Map<String, Object>> users = jdbc.sql("select email, password_hash, role from users").query().listOfRows();
		assertThat(users).hasSize(1);
		assertThat(users.get(0))
			.containsEntry("email", TestcontainersConfiguration.ADMIN_EMAIL)
			.containsEntry("password_hash", TestcontainersConfiguration.ADMIN_PASSWORD_HASH)
			.containsEntry("role", "ADMIN");
	}

}
