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
- **Confirmed:** 2026-12-10

## D-009 · The first admin comes from ADMIN_EMAIL + ADMIN_PASSWORD, hashed by the app
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the first admin is created from the environment variables `ADMIN_EMAIL` and `ADMIN_PASSWORD`, only while the `users` table is empty. The app hashes the password with the same `PasswordEncoder` login uses; only the hash is stored. The app refuses to start if `ADMIN_PASSWORD` is missing or shorter than 12 characters; the error names the variable, never its value, and the password never reaches a log.
- **Why:** `ADMIN_PASSWORD_HASH` (deploy skeleton plan, 2026-12-09) made the admin set up a hash by hand with htpasswd; the user asked to simplify it after the admin login failed on live.
- **Rejected:** `ADMIN_PASSWORD_HASH`, a bcrypt hash made by hand (the deploy skeleton plan, not a ledger entry).
- **Evidence:** user, chat 2026-12-09; `RequiredSecrets.Admin`, `AdminBootstrap`; tests `RequiredSecretsTest`, `AdminBootstrapTest`, `AdminPasswordNotLoggedTest`, `SecretValuesNotLoggedTest`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-09
