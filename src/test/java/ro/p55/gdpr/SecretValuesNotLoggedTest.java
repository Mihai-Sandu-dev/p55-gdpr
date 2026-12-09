package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import ro.p55.gdpr.config.RequiredSecrets;

/** Bug on live: an invalid ADMIN_PASSWORD_HASH was printed in the startup error. */
@ExtendWith(OutputCaptureExtension.class)
class SecretValuesNotLoggedTest {

	static final String SECRET = "plain-password-that-must-not-be-logged";

	@Configuration(proxyBeanMethods = false)
	@Import(RequiredSecrets.class)
	@ImportAutoConfiguration(ValidationAutoConfiguration.class)
	static class OnlySecrets {
	}

	@Test
	void anInvalidPasswordHashIsNamedButNotPrinted(CapturedOutput output) {
		assertThatThrownBy(() -> new SpringApplicationBuilder(OnlySecrets.class)
				.web(WebApplicationType.NONE)
				.properties(
						"db.url=jdbc:postgresql://localhost:5432/p55",
						"db.username=p55",
						"db.password=not-a-real-password",
						"admin.email=admin@test.invalid",
						"admin.password-hash=" + SECRET)
				.run())
			.satisfies(failure -> {
				for (Throwable t = failure; t != null; t = t.getCause()) {
					assertThat(String.valueOf(t.getMessage())).doesNotContain(SECRET);
				}
			});

		assertThat(output).contains("ADMIN_PASSWORD_HASH").doesNotContain(SECRET);
	}

}
