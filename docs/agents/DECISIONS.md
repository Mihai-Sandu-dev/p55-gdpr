# Decisions — p55-gdpr

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
- D-001 · Stack: Spring Boot, Thymeleaf, PostgreSQL; deploy on AWS Lightsail with Docker Compose and Caddy
- D-002 · Screenshots with Playwright, light and dark
- D-003 · Remote and release: public GitHub repo, deploy on merge to main
- D-004 · Every change after the initial commit goes through a branch and a PR
- D-005 · Personal data: security is priority 1
- D-006 · Build and test with the Maven wrapper (Java 21)

---

## D-001 · Stack: Spring Boot, Thymeleaf, PostgreSQL; deploy on AWS Lightsail with Docker Compose and Caddy
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app uses Spring Boot with Thymeleaf views and PostgreSQL, and runs on AWS Lightsail via Docker Compose behind Caddy.
- **Why:** the user's choice for Q-002; approved by the user on 2026-12-09.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09 (no code yet)
- **Source:** user · confidence high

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

## D-005 · Personal data: security is priority 1
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app processes personal data of applicants and of the organization's clients. Data security comes first when it conflicts with any other goal.
- **Why:** the user's answer to Q-007.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09; `docs/brief.md`
- **Source:** user · confidence high

## D-006 · Build and test with the Maven wrapper (Java 21)
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the app builds with the Maven wrapper on Java 21. Commands: build `./mvnw -B package`; test `./mvnw -B test`; full check `./mvnw -B verify`; run locally `docker compose up -d db` then `./mvnw spring-boot:run`. Integration tests use Testcontainers for PostgreSQL.
- **Why:** Maven wrapper is the Spring Initializr default and needs no global install; Java 21 is the current LTS that Spring Boot 3 supports; Testcontainers tests against real PostgreSQL (D-001); approved by the user on 2026-12-09.
- **Rejected:** Gradle (works too; no reason today to prefer it); an H2 in-memory database for tests (differs from PostgreSQL).
- **Evidence:** proposal for Q-003, approved by the user in chat 2026-12-09 (no code yet)
- **Source:** user · confidence medium
