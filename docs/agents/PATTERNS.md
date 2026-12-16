# Patterns — gdportal

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Required secrets are validated at startup and named in the error · candidate
- PATTERN-002 · Scripts take secrets from the caller's environment and pass them on stdin · candidate
- PATTERN-003 · Generated design assets keep their generator in the repo, standard library only · candidate
- PATTERN-004 · Every mock is reachable from the gallery, with each of its states · candidate
- PATTERN-005 · A mock drawn before its open questions are answered carries a visible PROVISIONAL banner naming them · candidate
- PATTERN-006 · A database value that depends on an open question is left open or named with a `-- Q-` comment, never seeded · candidate
- PATTERN-007 · Values invented before the interview live only in test fixtures, marked TEST DATA in their own `source` · candidate
- PATTERN-008 · Authorization is tested by a role × route matrix written in the test, never read from the config · candidate

---

## PATTERN-001 · Required secrets are validated at startup and named in the error
- **Status:** candidate
- **How:** every secret is bound from an environment variable into a `@ConfigurationProperties` record with no default. The record's compact constructor checks it in plain code and throws an `IllegalStateException` that names the environment variable and never its value: no Bean Validation on secrets, because its errors print the rejected value. Anything that uses a secret (e.g. the DataSource) is built from the checked record, so a bad value is reported before anything connects. The record's `toString()` masks every field.
- **Example:** `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java`, `config/DataSourceConfig.java`; tests `RequiredSecretsTest`, `SecretValuesNotLoggedTest`
- **Confirmed:** 2026-12-16

## PATTERN-002 · Scripts take secrets from the caller's environment and pass them on stdin
- **Status:** candidate
- **How:** an ops script reads a secret only from an environment variable the caller sets (never a file in the repo, never an argument). A missing one is a named failure (`ADMIN_PASSWORD is not set`), never its value. The secret reaches the child process on stdin (`printf '%s' "$X" | curl --data-urlencode 'password@-'`), so it is not in argv (`ps`); no `set -x`. Temporary state (cookies) lives in a `mktemp -d` directory with mode 700, removed by a `trap … EXIT`.
- **Example:** `scripts/smoke.sh` (admin login); docs `docs/DEPLOY.md` → "Smoke test pe live" (`read -rs` to set the variable without echo or shell history)
- **Confirmed:** 2026-12-16

## PATTERN-003 · Generated design assets keep their generator in the repo, standard library only
- **Status:** candidate
- **How:** an asset made by a program (e.g. text drawn as SVG shapes from a font) is committed together with the script that made it, next to it. The script uses only the Python standard library, so it runs with the system `python3` and adds no dependency; its inputs (fonts, source files) are named with their exact source and version in the script's docstring and in `docs/design/DESIGN.md`, and their licenses are committed. Third-party inputs that are not needed at runtime are not committed. The script refuses inputs it cannot handle (a missing glyph, a script in a source SVG) instead of writing a wrong asset.
- **Example:** `docs/design/logo/build_logo.py` → `docs/design/logo/*.svg`; `docs/design/logo/OFL-Montserrat.txt`; DESIGN.md → Logo

## PATTERN-004 · Every mock is reachable from the gallery, with each of its states
- **Status:** candidate
- **Confirmed:** 2026-12-10
- **How:** each mock is its own file `docs/design/mocks/<DS-id>.html` (the registry points to it). Its states are switched with `?state=…` and its theme with `?theme=light|dark`, listed in a comment at the top of the mock. `docs/design/mocks/index.html` links to every mock and every state, and passes on the theme chosen there. A new mock or a new state is added to the gallery's `MOCKS` list in the same change.
- **Example:** `docs/design/mocks/index.html`; `DS-001.html` … `DS-005.html`; DESIGN.md → Source (user, 2026-12-10)

## PATTERN-005 · A mock drawn before its open questions are answered carries a visible PROVISIONAL banner naming them
- **Status:** candidate
- **How:** a screen drawn ahead of the interview gets, under the header, a warning banner "PROVIZORIU – până la interviu." that names every open question it depends on (Q-…). A choice that depends on an open question is drawn as a labelled variant ("variantă (Q-…)"), never as settled. Low fidelity: the main state, plus empty / error where they are obvious. The registry notes say PROVISIONAL; the banner goes when the questions are answered and the full states are drawn. Staff mocks share their header, navigation and role switch (`?role=`) through `mocks/staff.js` and `components.css`.
- **Example:** `docs/design/mocks/DS-010.html`, `DS-011.html`, `DS-002.html`; `components.css` → Staff shell (user, 2026-12-10)
- **Confirmed:** 2026-12-16

## PATTERN-006 · A database value that depends on an open question is left open or named with a `-- Q-` comment, never seeded
- **Status:** candidate
- **Confirmed:** 2026-12-13
- **How:** a fixed list the brief names becomes a `CHECK (col in (…))`; a list the interview will settle is either a plain column with no CHECK (when nothing is known) or a CHECK with the values known so far and a `-- Q-xxx` comment above it. A value the server computes under an open rule (a deadline) has no DB default. Data that comes from the interview (systems, retention rules, D-014) is never seeded with invented rows; it arrives later as its own migration. A new value is one small migration.
- **Example:** `src/main/resources/db/migration/V4__requests.sql` (`status` → Q-017, `method` without a CHECK → Q-015, `deadline_on` → Q-018); `V3__systems_and_retention.sql` (empty tables, D-014)

## PATTERN-007 · Values invented before the interview live only in test fixtures, marked TEST DATA in their own `source`
- **Status:** candidate
- **How:** logic that runs on interview data (retention rules, D-014) is tested on invented values kept in a test fixture class, never in a migration or in `src/main`. The class header says "TEST DATA, invented until the interview" with the Q- entries that will replace it; every row carries it in its own data too (`source`, and `legalBasis` starting with "TEST DATA"), so a copied row stays marked. A value that the brief itself names (invoices 10 years, TW-01) says so and that it still needs the interview. A test asserts the marking.
- **Example:** `src/test/java/ro/p55/gdpr/erasure/ErasureFixtures.java`; test `ErasurePlannerTest.fixtureRulesAreMarkedAsTestData`

## PATTERN-008 · Authorization is tested by a role × route matrix written in the test, never read from the config
- **Status:** candidate
- **How:** one parameterized test lists every route (method + path) with the set of roles allowed, written out in the test itself so it checks `SecurityConfig` instead of repeating it. Every route runs as anonymous and as each role, with `Accept: text/html` and `application/json`: allowed → neither 401/403 nor a redirect (404 is fine for an area with no controller yet); anonymous → redirect to `/login` for HTML, 401 otherwise; any other role → 403. A route not listed in the config is in the matrix with no role allowed. A new page or role is one new row.
- **Example:** `src/test/java/ro/p55/gdpr/RoleMatrixTest.java` (D-019)
