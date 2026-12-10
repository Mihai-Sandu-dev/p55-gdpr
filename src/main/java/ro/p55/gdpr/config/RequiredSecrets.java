package ro.p55.gdpr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * The secrets the app cannot run without. They come only from environment variables
 * (DB_URL → db.url, ADMIN_PASSWORD → admin.password, …); a missing or invalid
 * one stops the app at startup with a message that names the variable and never its
 * value. That is why the checks are plain code here and not Bean Validation, whose
 * errors print the rejected value.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ RequiredSecrets.Db.class, RequiredSecrets.Admin.class })
public class RequiredSecrets {

	static final int ADMIN_PASSWORD_MIN_LENGTH = 12;

	@ConfigurationProperties("db")
	public record Db(String url, String username, String password) {

		public Db {
			require(url, "DB_URL");
			require(username, "DB_USERNAME");
			require(password, "DB_PASSWORD");
		}

		@Override
		public String toString() {
			return "Db[url=***, username=***, password=***]";
		}
	}

	@ConfigurationProperties("admin")
	public record Admin(String email, String password) {

		public Admin {
			require(email, "ADMIN_EMAIL");
			require(password, "ADMIN_PASSWORD");
			if (password.length() < ADMIN_PASSWORD_MIN_LENGTH) {
				throw new IllegalStateException("ADMIN_PASSWORD must have at least " + ADMIN_PASSWORD_MIN_LENGTH
						+ " characters: see docs/DEPLOY.md");
			}
		}

		@Override
		public String toString() {
			return "Admin[email=***, password=***]";
		}
	}

	private static void require(String value, String variable) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException(variable + " is missing: set the " + variable + " environment variable");
		}
	}

}
