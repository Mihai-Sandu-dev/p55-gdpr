package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * The schema's own guarantees: real relations, CHECK constraints on the fixed lists, and the
 * append-only, hash-chained audit log (D-018). The audit log cannot be cleaned between tests,
 * so every test adds its own rows and the chain test checks the whole table.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class SchemaTest {

	@Autowired
	JdbcClient jdbc;

	@Autowired
	Flyway flyway;

	@Test
	void allMigrationsAreApplied() throws IOException {
		// Was a fixed version ("5"); changed once, with the user's OK (2026-12-16), so a new
		// migration does not need a test edit: the newest file in db/migration must be applied.
		assertThat(flyway.info().pending()).isEmpty();
		assertThat(flyway.info().all()).noneMatch(migration -> migration.getState() == MigrationState.FAILED);
		assertThat(flyway.info().current().getVersion()).isEqualTo(newestMigrationFile());
	}

	private static MigrationVersion newestMigrationFile() throws IOException {
		Pattern name = Pattern.compile("V([0-9._]+)__.+\\.sql");
		return Arrays.stream(new PathMatchingResourcePatternResolver().getResources("classpath:db/migration/V*__*.sql"))
			.map(resource -> name.matcher(resource.getFilename()))
			.filter(Matcher::matches)
			.map(matcher -> MigrationVersion.fromVersion(matcher.group(1)))
			.max(Comparator.naturalOrder())
			.orElseThrow();
	}

	@Test
	void theTablesAreLinkedByForeignKeys() {
		List<String> links = jdbc.sql("""
				select tc.table_name || ' -> ' || ccu.table_name
				from information_schema.table_constraints tc
				join information_schema.constraint_column_usage ccu
				  on ccu.constraint_name = tc.constraint_name and ccu.table_schema = tc.table_schema
				where tc.constraint_type = 'FOREIGN KEY' and tc.table_schema = 'public'
				""").query(String.class).list();

		assertThat(links).contains(
				"retention_rules -> connected_systems",
				"requests -> users",
				"request_identifiers -> requests",
				"identity_verification_steps -> requests",
				"identity_verification_steps -> users",
				"connector_results -> requests",
				"connector_results -> connected_systems",
				"audit_log -> requests",
				"audit_log -> users");
	}

	@Test
	void unknownValuesInTheFixedListsAreRejected() {
		assertThatThrownBy(() -> insertRequest("ACCESS_AND_ERASURE", "NEW"))
			.isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> insertRequest("ACCESS", "SOMETHING_ELSE"))
			.isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> jdbc.sql("insert into users (email, password_hash, role) values (?, 'x', 'REQUESTER')")
			.param(UUID.randomUUID() + "@test.invalid").update())
			.isInstanceOf(DataIntegrityViolationException.class);

		long request = insertRequest("ERASURE", "NEW");
		assertThatThrownBy(() -> jdbc.sql("insert into request_identifiers (request_id, kind, value) values (?, 'PASSPORT', 'x')")
			.param(request).update())
			.isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> jdbc.sql("insert into connected_systems (code, name, connector_kind) values (?, 'x', 'FTP')")
			.param(UUID.randomUUID().toString()).update())
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void anExtensionNeedsAReasonAndALaterDate() {
		long request = insertRequest("ACCESS", "COLLECTING");
		LocalDate deadline = jdbc.sql("select deadline_on from requests where id = ?").param(request)
			.query(LocalDate.class).single();

		assertThatThrownBy(() -> extend(request, deadline.plusMonths(2), null))
			.isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> extend(request, deadline.plusMonths(2), "  "))
			.isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> extend(request, deadline, "complexitate"))
			.isInstanceOf(DataIntegrityViolationException.class);

		assertThat(extend(request, deadline.plusMonths(2), "complexitate")).isEqualTo(1);
	}

	@Test
	void theAuditLogRefusesUpdateDeleteAndTruncate() {
		long entry = audit(insertRequest("ACCESS", "NEW"), "REQUEST_RECEIVED");
		Long before = jdbc.sql("select count(*) from audit_log").query(Long.class).single();

		assertThatThrownBy(() -> jdbc.sql("update audit_log set action = 'X' where id = ?").param(entry).update())
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("append-only");
		assertThatThrownBy(() -> jdbc.sql("delete from audit_log where id = ?").param(entry).update())
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("append-only");
		assertThatThrownBy(() -> jdbc.sql("truncate audit_log cascade").update())
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("append-only");

		assertThat(jdbc.sql("select count(*) from audit_log").query(Long.class).single()).isEqualTo(before);
		assertThat(jdbc.sql("select action from audit_log where id = ?").param(entry).query(String.class).single())
			.isEqualTo("REQUEST_RECEIVED");
	}

	@Test
	void everyAuditEntryChainsToThePreviousOne() throws Exception {
		long request = insertRequest("ERASURE", "NEW");
		audit(request, "REQUEST_RECEIVED");
		audit(request, "IDENTITY_STEP");
		audit(null, "SYSTEM_EVENT");

		List<Map<String, Object>> rows = jdbc.sql("""
				select id, coalesce(request_id::text, '') as request_id,
				       to_char(occurred_at at time zone 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"') as occurred_at,
				       actor_kind, coalesce(actor_user_id::text, '') as actor_user_id, action,
				       coalesce(details::text, '') as details, prev_hash, hash
				from audit_log order by id
				""").query().listOfRows();

		assertThat(rows).hasSizeGreaterThanOrEqualTo(3);
		assertThat((byte[]) rows.get(0).get("prev_hash")).isEqualTo(new byte[32]);
		byte[] previous = new byte[32];
		long previousId = 0;
		for (Map<String, Object> row : rows) {
			long id = ((Number) row.get("id")).longValue();
			assertThat(id).isEqualTo(previousId + 1);
			assertThat((byte[]) row.get("prev_hash")).isEqualTo(previous);
			String canonical = String.join("|", String.valueOf(id), (String) row.get("request_id"),
					(String) row.get("occurred_at"), (String) row.get("actor_kind"),
					(String) row.get("actor_user_id"), (String) row.get("action"), (String) row.get("details"));
			MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
			sha256.update(previous);
			sha256.update(canonical.getBytes(StandardCharsets.UTF_8));
			assertThat((byte[]) row.get("hash")).isEqualTo(sha256.digest());
			previous = (byte[]) row.get("hash");
			previousId = id;
		}
	}

	@Test
	void aRequestWithIdentifiersOrAuditEntriesCannotBeDeleted() {
		long withIdentifier = insertRequest("ACCESS", "NEW");
		jdbc.sql("insert into request_identifiers (request_id, kind, value) values (?, 'EMAIL', 'a@test.invalid')")
			.param(withIdentifier).update();
		assertThatThrownBy(() -> jdbc.sql("delete from requests where id = ?").param(withIdentifier).update())
			.isInstanceOf(DataIntegrityViolationException.class);

		long withAudit = insertRequest("ACCESS", "NEW");
		audit(withAudit, "REQUEST_RECEIVED");
		assertThatThrownBy(() -> jdbc.sql("delete from requests where id = ?").param(withAudit).update())
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private long insertRequest(String type, String status) {
		return jdbc.sql("""
				insert into requests (public_number, access_token_hash, type, status, deadline_on)
				values (?, sha256(convert_to(?, 'UTF8')), ?, ?, current_date + 30)
				returning id
				""")
			.params(UUID.randomUUID().toString().substring(0, 12), UUID.randomUUID().toString(), type, status)
			.query(Long.class).single();
	}

	private int extend(long request, LocalDate until, String reason) {
		return jdbc.sql("update requests set extended_deadline_on = ?, extension_reason = ? where id = ?")
			.params(until, reason, request).update();
	}

	private long audit(Long request, String action) {
		return jdbc.sql("""
				insert into audit_log (request_id, actor_kind, action, details)
				values (?, 'SYSTEM', ?, '{"step": 1}'::jsonb)
				returning id
				""")
			.params(request, action)
			.query(Long.class).single();
	}

}
