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

	static final List<String> ALL = List.of(
			"db.url=jdbc:postgresql://localhost:5432/p55",
			"db.username=p55",
			"db.password=not-a-real-password",
			"admin.email=admin@test.invalid",
			"admin.password=a-long-test-password");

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
			"admin.password, ADMIN_PASSWORD" })
	void refusesToStartWhenASecretIsMissing(String property, String envName) {
		List<String> values = new ArrayList<>(ALL);
		values.removeIf(v -> v.startsWith(property + "="));
		runner.withPropertyValues(values.toArray(String[]::new)).run(context -> {
			assertThat(context).hasFailed();
			assertThat(rootMessages(context.getStartupFailure())).contains(envName);
		});
	}

	@Test
	void refusesAnAdminPasswordShorterThan12Characters() {
		List<String> values = new ArrayList<>(ALL);
		values.removeIf(v -> v.startsWith("admin.password="));
		values.add("admin.password=elevenchars");
		runner.withPropertyValues(values.toArray(String[]::new)).run(context -> {
			assertThat(context).hasFailed();
			assertThat(rootMessages(context.getStartupFailure())).contains("ADMIN_PASSWORD").doesNotContain("elevenchars");
		});
	}

	@Test
	void acceptsAnAdminPasswordOfExactly12Characters() {
		List<String> values = new ArrayList<>(ALL);
		values.removeIf(v -> v.startsWith("admin.password="));
		values.add("admin.password=twelve-chars");
		runner.withPropertyValues(values.toArray(String[]::new)).run(context -> assertThat(context).hasNotFailed());
	}

	private static String rootMessages(Throwable failure) {
		StringBuilder all = new StringBuilder();
		for (Throwable t = failure; t != null; t = t.getCause()) {
			all.append(t.getMessage()).append('\n');
		}
		return all.toString();
	}

}
