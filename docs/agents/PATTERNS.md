# Patterns — p55-gdpr

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Required secrets are validated at startup and named in the error · candidate

---

## PATTERN-001 · Required secrets are validated at startup and named in the error
- **Status:** candidate
- **How:** every secret is bound from an environment variable into a `@Validated` `@ConfigurationProperties` record with no default; each constraint's message names the environment variable. Anything that uses a secret (e.g. the DataSource) is built from the validated record, so a missing value is reported by name before anything connects. The record's `toString()` masks the secret.
- **Example:** `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java`, `config/DataSourceConfig.java`; test `RequiredSecretsTest`
