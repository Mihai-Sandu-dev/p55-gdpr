# Decisions — gdportal

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
- D-002 · Screenshots with Playwright, light and dark
- D-003 · Remote and release: public GitHub repo, deploy on merge to main
- D-004 · Every change after the initial commit goes through a branch and a PR
- D-005 · Personal data: security is priority 1
- D-006 · Build and test with the Maven wrapper (Java 21)
- D-007 · Hosting: Render free web service (Docker) and Neon Postgres
- D-008 · Persistent files go to object storage, never to the container disk · _proposed_
- D-009 · The first admin comes from ADMIN_EMAIL + ADMIN_PASSWORD, hashed by the app
- D-010 · CI gates the deploy: verify, ledger lint, Trivy audit on HIGH/CRITICAL
- D-011 · After /build: push, PR to main, wait for CI, merge only on the user's "merge"
- D-012 · The product is named "GDPoRtal"
- D-013 · Design tokens: the values in docs/design/DESIGN.md → Tokens
- D-014 · Retention rules are data only, with no screen to edit them
- D-015 · The public request form: one type, email required, validated on the server, rate-limited, unguessable links

---

## D-002 · Screenshots with Playwright, light and dark
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** UI screenshots are taken with Playwright, in light and dark, saved as `docs/design/screens/<DS-id>.<light|dark>.png`.
- **Why:** the user's choice for Q-004; approved by the user on 2026-12-09.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09 (no code yet)
- **Source:** user · confidence high

## D-003 · Remote and release: public GitHub repo, deploy on merge to main
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the remote is the public GitHub repo `Mihai-Sandu-dev/p55-gdpr`. A merge to `main` is a release and deploys automatically. No push, tag or deploy without the user's go.
- **Why:** the user's answer to Q-005.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09; `git remote -v` (origin)
- **Source:** user · confidence high

## D-004 · Every change after the initial commit goes through a branch and a PR
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** never commit to `main` directly. Work on `feat|fix|chore/<name>` branches and merge through a pull request.
- **Why:** the user's rule; `main` deploys on merge (D-003), so it must only change through review.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09; initial commit cdf27ae was the only direct commit
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-005 · Personal data: security is priority 1
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app processes personal data of applicants and of the organization's clients. Data security comes first when it conflicts with any other goal.
- **Why:** the user's answer to Q-007.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09; `docs/brief.md`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-006 · Build and test with the Maven wrapper (Java 21)
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app builds with the Maven wrapper on Java 21. Commands: build `./mvnw -B package`; test `./mvnw -B test`; full check `./mvnw -B verify`; run locally `docker compose up -d db` then `./mvnw spring-boot:run`. Integration tests use Testcontainers for PostgreSQL.
- **Why:** Maven wrapper is the Spring Initializr default and needs no global install; Java 21 is the current LTS that Spring Boot 4 (4.2.0 in `pom.xml`) supports; Testcontainers tests against real PostgreSQL (D-001); approved by the user on 2026-12-09.
- **Rejected:** Gradle (works too; no reason today to prefer it); an H2 in-memory database for tests (differs from PostgreSQL).
- **Evidence:** proposal for Q-003, approved by the user in chat 2026-12-09 (no code yet)
- **Source:** user · confidence medium
- **Confirmed:** 2026-12-10

## D-007 · Hosting: Render free web service (Docker) and Neon Postgres
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the stack stays Spring Boot + Thymeleaf + PostgreSQL. The app runs on a Render free web service built from the repo's `Dockerfile` and described in `render.yaml` (auto-deploy from `main`, TLS by Render, `healthCheckPath: /health`). The database is Neon Postgres. Flyway applies migrations at app startup. Secrets live only in Render's environment variables (names in `docs/DEPLOY.md`), never in a file. A Cloudflare Worker cron (`ops/keepalive/`, every 10 minutes) pings `/health/liveness` to keep the service awake. Local development uses Postgres from `docker-compose.yml`; tests use Testcontainers (D-006).
- **Why:** the AWS Lightsail account (D-001) and the Azure for Students account could not be activated; Render + Neon have free plans that fit the deploy-on-merge rule (D-003). Approved by the user on 2026-12-09.
- **Rejected:** AWS Lightsail and Azure for Students (accounts could not be activated); Render `preDeployCommand` for migrations (paid plans only).
- **Evidence:** user, chat 2026-12-09 (deploy skeleton plan)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-09

## D-008 · Persistent files go to object storage, never to the container disk
- **Status:** proposed
- **Date:** 2026-12-09
- **Rule:** nothing that must persist is written to the container disk. Uploaded identity documents and export packages go to Cloudflare R2 (private bucket, encrypted by the app before upload, deleted on a retention schedule); the requester downloads only through the app (expiring, audited link), never a public bucket URL.
- **Why:** Render's disk is ephemeral (D-007); M-02 and M-04 need storage.
- **Rejected:** Render disk (ephemeral; persistent disks are paid-only). Postgres bytea in Neon is still to be compared (Q-008).
- **Evidence:** deploy skeleton plan, 2026-12-09; the user kept it as a proposal until the comparison on 2026-12-15
- **Source:** agent · confidence medium

## D-009 · The first admin comes from ADMIN_EMAIL + ADMIN_PASSWORD, hashed by the app
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the first admin is created from the environment variables `ADMIN_EMAIL` and `ADMIN_PASSWORD`, only while the `users` table is empty. The app hashes the password with the same `PasswordEncoder` login uses; only the hash is stored. The app refuses to start if `ADMIN_PASSWORD` is missing or shorter than 12 characters; the error names the variable, never its value, and the password never reaches a log.
- **Why:** `ADMIN_PASSWORD_HASH` (deploy skeleton plan, 2026-12-09) made the admin set up a hash by hand with htpasswd; the user asked to simplify it after the admin login failed on live.
- **Rejected:** `ADMIN_PASSWORD_HASH`, a bcrypt hash made by hand (the deploy skeleton plan, not a ledger entry).
- **Evidence:** user, chat 2026-12-09; `RequiredSecrets.Admin`, `AdminBootstrap`; tests `RequiredSecretsTest`, `AdminBootstrapTest`, `AdminPasswordNotLoggedTest`, `SecretValuesNotLoggedTest`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-09

## D-010 · CI gates the deploy: verify, ledger lint, Trivy audit on HIGH/CRITICAL
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** `.github/workflows/ci.yml` runs on every push and pull request, one job, steps in this order: `./mvnw -B verify` (Testcontainers Postgres), `python3 docs/agents/tools/ledger-lint.py`, then a Trivy dependency audit of `pom.xml`: a report of every severity, then a gate that fails on any **HIGH** or **CRITICAL** vulnerability. Render deploys `main` with `autoDeployTrigger: checksPass`. An accepted vulnerability goes in `.trivyignore.yaml` with `statement` (the reason) and `expired_at` (the ignore-until date) **and** an explanation here, in this ledger; one without the other is not accepted. Supply chain: Trivy is installed from the release binary at a fixed version (never 0.69.4, 0.69.5 or 0.69.6), checked against a SHA-256 pinned in the workflow before it runs; `aquasecurity/trivy-action` and `aquasecurity/setup-trivy` are never used. Every action is pinned to a commit SHA, with its version in a comment. The workflow has `permissions: contents: read` and uses no secret.
- **Why:** D-003 deployed every merge, tested or not; D-005 puts data security first. The HIGH/CRITICAL threshold is the Lab 2 rule (user, 2026-12-10). Trivy over osv-scanner: osv-scanner 2.7.1 has no severity filter, and on this `pom.xml` it scanned only the 17 direct dependencies (no versions) and passed with 0 findings (a false green); Trivy 0.76.2 resolved 82 packages including transitive ones. trivy-action and setup-trivy were compromised in March 2026 (user, 2026-12-10), so the binary is fetched directly and checked; a tag can be moved to other code, a commit SHA cannot, hence the SHA pinning.
- **Rejected:** osv-scanner (no severity filter, false green on `pom.xml`); OWASP dependency-check (needs an NVD API key as a GitHub secret, slow); failing on every severity (the user chose HIGH/CRITICAL).
- **Evidence:** user, chat 2026-12-10; `.github/workflows/ci.yml`, `.trivyignore.yaml`, `render.yaml`; local runs 2026-12-10: repo `pom.xml` passes, log4j-core 2.14.1 fails (2 CRITICAL, 1 HIGH), MEDIUM-only passes, an expired ignore fails again
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

### Accepted vulnerabilities (`.trivyignore.yaml`)
None.

## D-011 · After /build: push, PR to main, wait for CI, merge only on the user's "merge"
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** after /build the agent pushes the branch and opens a PR with base `main`, checking the base explicitly. It waits for CI (`gh pr checks --watch`) and reports: what changed, the tests, the CI result, what it did not verify. It merges with `gh pr merge --delete-branch` only after the user writes "merge" in chat. If CI is red or the base is not `main`, it does not merge and tells the user.
- **Why:** a merge to `main` is a deploy (D-003, D-010), so the user's go is required (AGENTS.md); push and PR are the standing go for the review step only.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-10
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-012 · The product is named "GDPoRtal"
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** the product name is "GDPoRtal" (without "365") in page titles, the header and emails. Until the header has a logo that fits the navy header and the dark theme (Q-009), it shows the name as text in the app font (`docs/design/DESIGN.md` → Logo).
- **Why:** the user's answer to Q-009.
- **Rejected:** "GDPoRtal 365" (the name in the logo files).
- **Evidence:** user, chat 2026-12-10; `login.html` title "Autentificare · GDPoRtal"
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-013 · Design tokens: the values in docs/design/DESIGN.md → Tokens
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** every UI value (color light and dark, typography, spacing, sizes, radius, shadow, motion, breakpoints) comes from `docs/design/DESIGN.md` → Tokens, as CSS custom properties. Font: IBM Plex Sans, self-hosted, never from a CDN (D-005). The logo is the one exception: an SVG with the shield from `imageFiles/gdportal365-logo.svg` and the text "GDPoRtal" and the slogan drawn as shapes from Montserrat 700 / 500 (OFL 1.1), so no second font loads at runtime; `role="img"`, accessible name "GDPoRtal". Header: shield + "GDPoRtal". Login and public pages: the full logo with the slogan. Favicon: the shield. Lift: the login card, the public request form card and the theme toggle rise by `motion-lift` (3 px) with `shadow-raised` (light: a soft navy shadow; dark: a glow in `color-accent`) on hover (pointer devices only) and while focus is inside; no movement with reduced motion; every other surface stays flat. Themes: follow `prefers-color-scheme`, with a toggle saved in `localStorage`. Supported widths: 360 px and up; requester pages work on phone and desktop, staff pages are tuned for ≥ 1024 px. A change to a token is a PROPOSAL.
- **Why:** the style interview of 2026-12-10 (logo colors, institutional and calm but a tool; references GOV.UK, ANAF / ghiseul.ro, Linear / GitHub); approved by the user after viewing `docs/design/tokens-preview.html`. The colors may be adjusted later to the organization's brand. The logo rule: the user's request to recreate the logo text as close to the original as possible; Montserrat was the closest of ten fonts compared (2026-12-10); approved the same day. Lift: the user's request (2026-12-10), with a brighter, accent-blue shadow in dark; approved the same day.
- **Rejected:** system fonts, self-hosted Inter (the user chose IBM Plex Sans); Google Fonts CDN (sends visitors' IPs to a third party, D-005). For the logo: the original SVG's live `<text>` (renders per device, not in the app font, invisible on the navy header and in dark); Montserrat as a runtime web font (~80 KB more per visitor, only for the logo).
- **Evidence:** user, chat 2026-12-10; `docs/design/DESIGN.md`, `docs/design/tokens-preview.html`; WCAG contrast computed for every text, border and focus pair
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-014 · Retention rules are data only, with no screen to edit them
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** the retention rules and legal exceptions (TW-07) are data loaded by a seed or a Flyway migration from the interview. There is no screen to edit them. Revisit if the interview asks for one.
- **Why:** the user's answer to Q-014; the brief asks only that they be "modelled as data".
- **Rejected:** a RetentionRules admin screen (not asked for by the brief).
- **Evidence:** user, chat 2026-12-10; `docs/brief.md` (TW-07)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-015 · The public request form: one type, email required, validated on the server, rate-limited, unguessable links
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** a public request (M-01) has exactly one type: access, rectification, erasure, portability or objection; for two types the requester sends two requests (the confirmation offers "Trimite și o cerere de alt tip", prefilled on the server, never through the URL). Email is required (provisional until Q-015); phone and client number are optional. The free text is optional, at most 2000 characters, and required for rectification. Every rule is checked on the server too, answering 4xx with a clear message. The free text is always rendered escaped (an XSS test at build). The response never depends on whether the person is in the records (TW-06). Submissions are rate-limited, with the counters kept in the app's database and no external service. The request number is for display only; the requester's link uses a random token, never the number, so other people's requests cannot be guessed (TW-05, TW-06). Every page, public and staff, addresses the reader as "dumneavoastră" (user, 2026-12-10).
- **Why:** the user's answers, 2026-12-10; the brief says "tip" in the singular and each type has its own deadline and flow; Lab 2 asks for server-side validation and rate limiting without an external service.
- **Rejected:** "tu" on staff pages; several types per request; validation in the browser only; an external rate-limit or captcha service (D-005); links built from the request number.
- **Evidence:** user, chat 2026-12-10; `docs/brief.md`, `docs/REQUIREMENTS.md` (M-01, TW-05, TW-06)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10
