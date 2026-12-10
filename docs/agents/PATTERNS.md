# Patterns — gdportal

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Required secrets are validated at startup and named in the error · candidate
- PATTERN-002 · Scripts take secrets from the caller's environment and pass them on stdin · candidate

---

## PATTERN-001 · Required secrets are validated at startup and named in the error
- **Status:** candidate
- **How:** every secret is bound from an environment variable into a `@ConfigurationProperties` record with no default. The record's compact constructor checks it in plain code and throws an `IllegalStateException` that names the environment variable and never its value: no Bean Validation on secrets, because its errors print the rejected value. Anything that uses a secret (e.g. the DataSource) is built from the checked record, so a bad value is reported before anything connects. The record's `toString()` masks every field.
- **Example:** `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java`, `config/DataSourceConfig.java`; tests `RequiredSecretsTest`, `SecretValuesNotLoggedTest`

## PATTERN-002 · Scripts take secrets from the caller's environment and pass them on stdin
- **Status:** candidate
- **How:** an ops script reads a secret only from an environment variable the caller sets (never a file in the repo, never an argument). A missing one is a named failure (`ADMIN_PASSWORD is not set`), never its value. The secret reaches the child process on stdin (`printf '%s' "$X" | curl --data-urlencode 'password@-'`), so it is not in argv (`ps`); no `set -x`. Temporary state (cookies) lives in a `mktemp -d` directory with mode 700, removed by a `trap … EXIT`.
- **Example:** `scripts/smoke.sh` (admin login); docs `docs/DEPLOY.md` → "Smoke test pe live" (`read -rs` to set the variable without echo or shell history)
