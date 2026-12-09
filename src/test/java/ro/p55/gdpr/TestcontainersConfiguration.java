package ro.p55.gdpr;

import java.util.UUID;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Real PostgreSQL for integration tests (D-006). The app reads its connection and
 * admin values from the same names it uses in production (DB_*, ADMIN_*), so the
 * tests go through the real wiring. The admin password is random per run.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

	static final String ADMIN_EMAIL = "admin@test.invalid";
	static final String ADMIN_PASSWORD = UUID.randomUUID().toString();
	static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(ADMIN_PASSWORD);

	@Bean
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:17"));
	}

	@Bean
	DynamicPropertyRegistrar requiredSecrets(PostgreSQLContainer db) {
		return registry -> {
			registry.add("db.url", db::getJdbcUrl);
			registry.add("db.username", db::getUsername);
			registry.add("db.password", db::getPassword);
			registry.add("admin.email", () -> ADMIN_EMAIL);
			registry.add("admin.password-hash", () -> ADMIN_PASSWORD_HASH);
		};
	}

}
