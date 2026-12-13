# Decisions · Security and personal data

> Topic file of `docs/agents/DECISIONS.md` (the index). Entries keep their IDs.

## D-005 · Personal data: security is priority 1
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app processes personal data of applicants and of the organization's clients. Data security comes first when it conflicts with any other goal.
- **Why:** the user's answer to Q-007.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09; `docs/brief.md`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-13

## D-009 · The first admin comes from ADMIN_EMAIL + ADMIN_PASSWORD, hashed by the app
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the first admin is created from the environment variables `ADMIN_EMAIL` and `ADMIN_PASSWORD`, only while the `users` table is empty. The app hashes the password with the same `PasswordEncoder` login uses; only the hash is stored. The app refuses to start if `ADMIN_PASSWORD` is missing or shorter than 12 characters; the error names the variable, never its value, and the password never reaches a log.
- **Why:** `ADMIN_PASSWORD_HASH` (deploy skeleton plan, 2026-12-09) made the admin set up a hash by hand with htpasswd; the user asked to simplify it after the admin login failed on live.
- **Rejected:** `ADMIN_PASSWORD_HASH`, a bcrypt hash made by hand (the deploy skeleton plan, not a ledger entry).
- **Evidence:** user, chat 2026-12-09; `RequiredSecrets.Admin`, `AdminBootstrap`; tests `RequiredSecretsTest`, `AdminBootstrapTest`, `AdminPasswordNotLoggedTest`, `SecretValuesNotLoggedTest`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-09

## D-018 · The audit log is append-only and hash-chained in the database, not in the app
- **Status:** approved
- **Date:** 2026-12-13
- **Rule:** `audit_log` (M-07) is protected by PostgreSQL triggers: a `BEFORE INSERT` trigger takes an advisory lock, sets a contiguous `id`, `occurred_at = now()`, `prev_hash` (the previous entry's hash; 32 zero bytes for the first) and `hash = sha256(prev_hash || canonical row)`, overriding any value the app sends; `BEFORE UPDATE OR DELETE` and `BEFORE TRUNCATE` triggers raise "audit_log is append-only". The canonical row is `id|request_id|occurred_at (UTC, microseconds)|actor_kind|actor_user_id|action|details`, with an empty string for a null (`V5__audit_log.sql`). `details` holds ids and facts, never names or emails. Foreign keys to the log are `ON DELETE RESTRICT`.
- **Why:** a hash computed in Java is bypassed by any plain INSERT, and two parallel transactions would fork the chain; PostgreSQL's built-in `sha256()` needs no extension. Confirmed by the user at the schema plan.
- **Rejected:** the hash computed by the app; an identity `id` (ids taken before the lock could chain out of order).
- **Evidence:** user, chat 2026-12-13 (schema plan); `V5__audit_log.sql`; tests `SchemaTest.theAuditLogRefusesUpdateDeleteAndTruncate`, `SchemaTest.everyAuditEntryChainsToThePreviousOne`. Limit: the table owner can still disable triggers (Q-021).
- **Source:** user · confidence high
- **Confirmed:** 2026-12-13
