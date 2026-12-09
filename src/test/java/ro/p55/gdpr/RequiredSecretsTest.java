package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import ro.p55.gdpr.config.RequiredSecrets;

class RequiredSecretsTest {

	static final String BCRYPT = "$2a$10$abcdefghijklmnopqrstuuJ0Y1nIuA5bH3Qm0dCq0xS0dJ0kq3yqe";

	static final List<String> ALL = List.of(
			"db.url=jdbc:postgresql://localhost:5432/p55",
			"db.username=p55",
			"db.password=not-a-real-password",
			"admin.email=admin@test.invalid",
			"admin.password-hash=" + BCRYPT);

	final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
		.withUserConfiguration(RequiredSecrets.class);

	@Test
	void startsWhenEverySecretIsSet() {
		runner.withPropertyValues(ALL.toArray(String[]::new))
			.run(context -> assertThat(context).hasNotFailed());
	}

	@ParameterizedTest
	@CsvSource({
			"db.url, DB_URL",
			"db.username, DB_USERNAME",
			"db.password, DB_PASSWORD",
			"admin.email, ADMIN_EMAIL",
			"admin.password-hash, ADMIN_PASSWORD_HASH" })
	void refusesToStartWhenASecretIsMissing(String property, String envName) {
		List<String> values = new ArrayList<>(ALL);
		values.removeIf(v -> v.startsWith(property + "="));
		runner.withPropertyValues(values.toArray(String[]::new)).run(context -> {
			assertThat(context).hasFailed();
			assertThat(rootMessages(context.getStartupFailure())).contains(envName);
		});
	}

	@Test
	void refusesAPlainPasswordInsteadOfABcryptHash() {
		List<String> values = new ArrayList<>(ALL);
		values.removeIf(v -> v.startsWith("admin.password-hash="));
		values.add("admin.password-hash=plain-text-password");
		runner.withPropertyValues(values.toArray(String[]::new)).run(context -> {
			assertThat(context).hasFailed();
			assertThat(rootMessages(context.getStartupFailure())).contains("ADMIN_PASSWORD_HASH");
		});
	}

	private static String rootMessages(Throwable failure) {
		StringBuilder all = new StringBuilder();
		for (Throwable t = failure; t != null; t = t.getCause()) {
			all.append(t.getMessage()).append('\n');
		}
		return all.toString();
	}

}
