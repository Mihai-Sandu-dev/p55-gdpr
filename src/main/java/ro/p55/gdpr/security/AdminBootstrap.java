package ro.p55.gdpr.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ro.p55.gdpr.config.RequiredSecrets;

/**
 * Creates the first admin from ADMIN_EMAIL and ADMIN_PASSWORD, only while the users table
 * is empty. The password is hashed with the same encoder login uses.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

	private final JdbcClient jdbc;
	private final RequiredSecrets.Admin admin;
	private final PasswordEncoder passwordEncoder;

	AdminBootstrap(JdbcClient jdbc, RequiredSecrets.Admin admin, PasswordEncoder passwordEncoder) {
		this.jdbc = jdbc;
		this.admin = admin;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		Long users = jdbc.sql("select count(*) from users").query(Long.class).single();
		if (users > 0) {
			return;
		}
		jdbc.sql("insert into users (email, password_hash, role) values (?, ?, 'ADMIN')")
			.params(admin.email(), passwordEncoder.encode(admin.password()))
			.update();
		log.info("Created the first admin account from ADMIN_EMAIL");
	}

}
