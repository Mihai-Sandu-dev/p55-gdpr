package ro.p55.gdpr.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * The secrets the app cannot run without. They come only from environment variables
 * (DB_URL → db.url, ADMIN_PASSWORD_HASH → admin.password-hash, …); a missing one stops
 * the app at startup with a message that names the variable.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ RequiredSecrets.Db.class, RequiredSecrets.Admin.class })
public class RequiredSecrets {

	@Validated
	@ConfigurationProperties("db")
	public record Db(
			@NotBlank(message = "is missing: set the DB_URL environment variable") String url,
			@NotBlank(message = "is missing: set the DB_USERNAME environment variable") String username,
			@NotBlank(message = "is missing: set the DB_PASSWORD environment variable") String password) {

		@Override
		public String toString() {
			return "Db[url=" + url + ", username=" + username + ", password=***]";
		}
	}

	@Validated
	@ConfigurationProperties("admin")
	public record Admin(
			@NotBlank(message = "is missing: set the ADMIN_EMAIL environment variable") String email,
			@NotBlank(message = "is missing: set the ADMIN_PASSWORD_HASH environment variable")
			@Pattern(regexp = "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$",
					message = "must be a bcrypt hash, not a password: see ADMIN_PASSWORD_HASH in docs/DEPLOY.md")
			String passwordHash) {

		@Override
		public String toString() {
			return "Admin[email=" + email + ", passwordHash=***]";
		}
	}

}
