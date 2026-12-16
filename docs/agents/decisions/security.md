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

## D-019 · Staff authorization is per path, with no role hierarchy and deny by default
- **Status:** approved
- **Date:** 2026-12-16
- **Rule:** `SecurityConfig` lists, per path, the staff roles allowed. Provisional table (Q-019, from the DS-002 navigation): `/requests/**`, `/audit/**`, `/statistics/**` → OPERATOR, RESPONSIBLE, ADMIN; `/compliance/**` → RESPONSIBLE, ADMIN; `/systems/**`, `/admin/**` → ADMIN; `/` → any staff; `/login`, `/health/**`, `/error` → public. The erasure approval (`/requests/*/erasure/approve`) is RESPONSIBLE only (M-09: "responsabil (aprobare)"). There is no role hierarchy: ADMIN does not inherit RESPONSIBLE's rights. Any path not listed is denied. Without a login, a browser (HTML) is redirected to `/login` and a non-HTML request gets 401; a role not allowed gets 403.
- **Why:** the user's answers at the roles and security plan; Lab 2 asks for a role × route matrix (401 and 403); D-005.
- **Rejected:** a role hierarchy (ADMIN would approve erasures); `@PreAuthorize` on controllers (most areas have no controller yet, so rules on paths can be tested today).
- **Evidence:** user, chat 2026-12-16 (roles and security plan); `SecurityConfig.java`; test `RoleMatrixTest`
- **Source:** user · confidence high

## D-020 · The login rate limit is kept in the app's database, per email + IP and per IP
- **Status:** approved
- **Date:** 2026-12-16
- **Rule:** failed logins are counted in the app's database (no external service). Key 1: SHA-256 of the normalized email + IP; 5 failures in 15 minutes lock it for 15 minutes. Key 2: SHA-256 of the IP; 20 failures in 15 minutes lock it for 15 minutes. An email is never locked across all IPs (so nobody can lock a colleague out). While locked, even the correct password is refused. The response is the same whether or not the account exists. The table never stores an email or an IP in clear. The address is `True-Client-IP` (set at Render's edge), never the first `X-Forwarded-For` value (Render appends to the client's header, so that value is forgeable). Without `True-Client-IP`: outside production, the connection's own address; in production, a warning in the log (without the address) and only the email limit, with a fixed fallback key in place of the address (Q-024).
- **Why:** the user's answers at the roles and security plan; Lab 2; D-005, TW-06 (no account enumeration).
- **Rejected:** a global lock per email (locks a colleague out); an external rate-limit service (D-015); the address Spring resolves from `X-Forwarded-For` (user, 2026-12-16, during the build).
- **Evidence:** user, chat 2026-12-16; `LoginRateLimit.java`, `ClientAddress.java`, `V6__rate_limits.sql`; tests `LoginRateLimitTest`, `ClientAddressTest`
- **Source:** user · confidence high

## D-021 · Security headers on every response, and CORS closed
- **Status:** approved
- **Date:** 2026-12-16
- **Rule:** every response carries `Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; font-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'` (so no inline script or style and no external origin), `Strict-Transport-Security: max-age=31536000; includeSubDomains` on HTTPS (no preload), `Referrer-Policy: no-referrer` (the requester's links carry tokens, D-015) and `X-Frame-Options: DENY`. CORS stays closed: no other origin is allowed.
- **Why:** the user's confirmation at the roles and security plan; Lab 2 (F); D-005.
- **Rejected:** `'unsafe-inline'`; external CDNs; HSTS preload.
- **Evidence:** user, chat 2026-12-16; `SecurityConfig.java`; test `SecurityHeadersTest`
- **Source:** user · confidence high

## D-022 · One test account per staff role comes from SEED_* variables; the admin types new passwords
- **Status:** approved
- **Date:** 2026-12-16
- **Rule:** `SEED_OPERATOR_EMAIL` / `SEED_OPERATOR_PASSWORD` and `SEED_RESPONSIBLE_EMAIL` / `SEED_RESPONSIBLE_PASSWORD` create one test account per role. They are required in the `prod` profile and optional elsewhere; a pair with only one value stops startup. An account is created only if its email does not exist yet; only the bcrypt hash is stored and the password never reaches a log. When an admin creates an OPERATOR or RESPONSIBLE account, the admin types the initial password (at least 12 characters, at most 72 bytes, as D-009). `scripts/smoke.sh` checks the login of every role, with passwords from the environment (PATTERN-002).
- **Why:** the user's answers at the roles and security plan; Lab 2 ("câte un cont de test pentru fiecare rol" in the production seed). AGENTS.md §4 still holds: in production a missing one stops the app.
- **Rejected:** passwords in the repo; a password generated by the app and shown once.
- **Evidence:** user, chat 2026-12-16
- **Source:** user · confidence high
