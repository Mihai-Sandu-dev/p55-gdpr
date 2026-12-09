package ro.p55.gdpr.config;

import java.util.regex.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * The secrets the app cannot run without. They come only from environment variables
 * (DB_URL → db.url, ADMIN_PASSWORD_HASH → admin.password-hash, …); a missing or invalid
 * one stops the app at startup with a message that names the variable and never its
 * value. That is why the checks are plain code here and not Bean Validation, whose
 * errors print the rejected value.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ RequiredSecrets.Db.class, RequiredSecrets.Admin.class })
public class RequiredSecrets {

	private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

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
	public record Admin(String email, String passwordHash) {

		public Admin {
			require(email, "ADMIN_EMAIL");
			require(passwordHash, "ADMIN_PASSWORD_HASH");
			if (!BCRYPT.matcher(passwordHash).matches()) {
				throw new IllegalStateException(
						"ADMIN_PASSWORD_HASH must be a bcrypt hash, not a password: see docs/DEPLOY.md");
			}
		}

		@Override
		public String toString() {
			return "Admin[email=***, passwordHash=***]";
		}
	}

	private static void require(String value, String variable) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException(variable + " is missing: set the " + variable + " environment variable");
		}
	}

}
