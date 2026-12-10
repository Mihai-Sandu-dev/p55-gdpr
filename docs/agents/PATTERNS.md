# Patterns — gdportal

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Required secrets are validated at startup and named in the error · candidate

---

## PATTERN-001 · Required secrets are validated at startup and named in the error
- **Status:** candidate
- **How:** every secret is bound from an environment variable into a `@ConfigurationProperties` record with no default. The record's compact constructor checks it in plain code and throws an `IllegalStateException` that names the environment variable and never its value: no Bean Validation on secrets, because its errors print the rejected value. Anything that uses a secret (e.g. the DataSource) is built from the checked record, so a bad value is reported before anything connects. The record's `toString()` masks every field.
- **Example:** `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java`, `config/DataSourceConfig.java`; tests `RequiredSecretsTest`, `SecretValuesNotLoggedTest`
