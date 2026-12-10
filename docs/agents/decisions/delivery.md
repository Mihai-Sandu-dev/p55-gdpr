# Decisions · Delivery: build, CI, branches and release

> Topic file of `docs/agents/DECISIONS.md` (the index). Entries keep their IDs.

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

## D-006 · Build and test with the Maven wrapper (Java 21)
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app builds with the Maven wrapper on Java 21. Commands: build `./mvnw -B package`; test `./mvnw -B test`; full check `./mvnw -B verify`; run locally `docker compose up -d db` then `./mvnw spring-boot:run`. Integration tests use Testcontainers for PostgreSQL.
- **Why:** Maven wrapper is the Spring Initializr default and needs no global install; Java 21 is the current LTS that Spring Boot 4 (4.2.0 in `pom.xml`) supports; Testcontainers tests against real PostgreSQL (D-001); approved by the user on 2026-12-09.
- **Rejected:** Gradle (works too; no reason today to prefer it); an H2 in-memory database for tests (differs from PostgreSQL).
- **Evidence:** proposal for Q-003, approved by the user in chat 2026-12-09 (no code yet)
- **Source:** user · confidence medium
- **Confirmed:** 2026-12-10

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
