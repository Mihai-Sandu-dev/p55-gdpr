package ro.p55.gdpr.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Failed logins counted in the app's database (D-020): 5 failures in 15 minutes per email +
 * address, 20 per address, each locked for 15 minutes. Only SHA-256 hashes of the keys are
 * stored. Unknown emails are counted exactly like known ones, so the answers do not reveal
 * which accounts exist. An email alone is never locked, so nobody can lock a colleague out.
 */
@Component
public class LoginRateLimit {

	static final int MAX_PER_EMAIL_AND_ADDRESS = 5;
	static final int MAX_PER_ADDRESS = 20;
	static final String WINDOW = "15 minutes";
	static final String LOCK = "15 minutes";

	static final String EMAIL_AND_ADDRESS = "LOGIN_EMAIL_IP";
	static final String ADDRESS = "LOGIN_IP";

	/** Stands in for the address in production without True-Client-IP (D-020, Q-024). */
	private static final String NO_ADDRESS = "no-client-address";

	private final JdbcClient jdbc;

	LoginRateLimit(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public boolean isLocked(String email, Optional<String> address) {
		boolean locked = locked(EMAIL_AND_ADDRESS, emailAndAddress(email, address));
		return address.isPresent() ? locked || locked(ADDRESS, hash(address.get())) : locked;
	}

	@Transactional
	public void recordFailure(String email, Optional<String> address) {
		jdbc.sql("delete from rate_limits where window_start < now() - cast(? as interval)"
				+ " and (locked_until is null or locked_until < now())")
			.param(WINDOW)
			.update();
		count(EMAIL_AND_ADDRESS, emailAndAddress(email, address), MAX_PER_EMAIL_AND_ADDRESS);
		address.ifPresent(a -> count(ADDRESS, hash(a), MAX_PER_ADDRESS));
	}

	/** A successful login clears its email + address counter; the address counter stays. */
	public void recordSuccess(String email, Optional<String> address) {
		jdbc.sql("delete from rate_limits where scope = ? and key_hash = ?")
			.params(EMAIL_AND_ADDRESS, emailAndAddress(email, address))
			.update();
	}

	private boolean locked(String scope, byte[] key) {
		return jdbc.sql("select exists (select 1 from rate_limits where scope = ? and key_hash = ? and locked_until > now())")
			.params(scope, key)
			.query(Boolean.class)
			.single();
	}

	/** Counts one failure in the current window (a new one once 15 minutes have passed); the last allowed one locks. */
	private void count(String scope, byte[] key, int max) {
		int failures = jdbc.sql("""
				insert into rate_limits as r (scope, key_hash, window_start, failures)
				values (:scope, :key, now(), 1)
				on conflict (scope, key_hash) do update set
				    window_start = case when r.window_start < now() - cast(:window as interval) then now() else r.window_start end,
				    failures     = case when r.window_start < now() - cast(:window as interval) then 1 else r.failures + 1 end
				returning failures""")
			.param("scope", scope)
			.param("key", key)
			.param("window", WINDOW)
			.query(Integer.class)
			.single();
		if (failures >= max) {
			jdbc.sql("update rate_limits set locked_until = now() + cast(? as interval), failures = 0, window_start = now()"
					+ " where scope = ? and key_hash = ?")
				.params(LOCK, scope, key)
				.update();
		}
	}

	private static byte[] emailAndAddress(String email, Optional<String> address) {
		String normalized = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
		return hash(normalized + "\n" + address.orElse(NO_ADDRESS));
	}

	private static byte[] hash(String value) {
		try {
			return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 is not available", e);
		}
	}

}
