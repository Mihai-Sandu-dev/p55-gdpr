# Decisions — p55-gdpr

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
- D-001 · Stack: Spring Boot, Thymeleaf, PostgreSQL; deploy on AWS Lightsail with Docker Compose and Caddy · _proposed_
- D-002 · Screenshots with Playwright, light and dark · _proposed_
- D-003 · Remote and release: public GitHub repo, deploy on merge to main
- D-004 · Every change after the initial commit goes through a branch and a PR
- D-005 · Personal data: security is priority 1

---

## D-001 · Stack: Spring Boot, Thymeleaf, PostgreSQL; deploy on AWS Lightsail with Docker Compose and Caddy
- **Status:** proposed
- **Date:** 2026-12-09
- **Rule:** the app uses Spring Boot with Thymeleaf views and PostgreSQL, and runs on AWS Lightsail via Docker Compose behind Caddy.
- **Why:** the user's choice for Q-002; written as a PROPOSAL at the user's request.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09 (no code yet)
- **Source:** user · confidence medium

## D-002 · Screenshots with Playwright, light and dark
- **Status:** proposed
- **Date:** 2026-12-09
- **Rule:** UI screenshots are taken with Playwright, in light and dark, saved as `docs/design/screens/<DS-id>.<light|dark>.png`.
- **Why:** the user's choice for Q-004; written as a PROPOSAL at the user's request.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09 (no code yet)
- **Source:** user · confidence medium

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
- **Evidence:** user, chat 2026-12-09; `docs/brief.md` (not in the repo yet)
- **Source:** user · confidence high
