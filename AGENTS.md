# AGENTS.md — gdportal

<!-- graffino-agentic:begin v1 -->
## How we work here

**Before any work:** `git fetch --all --prune`, then `git pull --ff-only`. Stop on a
non-fast-forward or on uncommitted changes you did not make.

**Always load** (indexes; open the entry, or its topic file, before you rely on it):
`docs/agents/DECISIONS.md`, `docs/agents/PATTERNS.md`,
`docs/agents/CONTRACTS.md`, `docs/agents/OPEN-QUESTIONS.md`, `CONTEXT.md`.

**Load on demand:**

| When | Load |
|---|---|
| You rely on an entry | the entry, or its topic file under `docs/agents/<kind>/` |
| Structural work | `docs/agents/ARCHITECTURE.md` |
| Old code or a past decision needs explaining | `docs/agents/DECISIONS-SUPERSEDED.md`, `PATTERNS-SUPERSEDED.md` (never obeyed) |
| UI work | `docs/design/DESIGN.md`, `docs/design/registry.yaml` |

**Flow:** a change to more than a few lines, or one with a design choice, starts with
`/plan`. The approved plan runs with `/build`. Small fixes go straight to build, with
tests first where tests exist.

### The gate
Ask yourself: **does this change something already approved?**
- **Do, then report:** add a `candidate` pattern; add or answer an open question
  (only with an answer the user gave); write a `Proposed answer` the evidence
  supports (the question stays `investigating` until the user confirms it); fix a
  typo, link or moved path; code that follows the approved entries.
- **Propose and wait:** change, supersede or delete an `approved` pattern or
  decision; promote `candidate → approved`; add a decision; code that contradicts an
  entry. Use this shape, then stop:

```text
PROPOSAL: <add-decision | change | supersede | promote | delete>
- Existing: <ID and what it says, or "none">
- Proposed: <the new rule>
- Why now: <what changed>
- Impact: <files that follow the old rule>
- If approved: <old ID> → superseded-by <new ID> (kept, not deleted)
```
Before you propose, check `docs/agents/REJECTED.md`: never re-propose a rejected item
without new evidence. A rejected proposal is added there with the reason.

### Hard rules
- Build only from `approved` entries. Unanswered means out of scope: record a Q-,
  never invent a value, a requirement or a behaviour.
- Add nothing nobody asked for. Note it as a suggestion instead.
- Build the smallest change that meets the approved criteria, reusing existing code.
  A new abstraction, dependency, configuration option, extension point or broad
  refactor needs a concrete reason today. Never at the cost of tests or error handling.
- Tests first where the repo has tests. Never change what an existing test asserts
  to make code pass; an assertion you think is wrong goes to the user.
- Never write a secret, token, password or personal data into a file, commit or log.
- Never push, tag, release, or deploy without the user's go for that action.
- When you cite past work, label the intent: **replicate** (only for an `approved`
  pattern) or **for awareness only**. History is not a template.
- The code wins over any document. When they disagree, say so and fix the document.
- Report honestly: a failed check is reported with its output; a skipped step is
  named with its reason.

### Ledger rules
- IDs are one sequence per kind in this repo: `D-`, `PATTERN-`, `C-`, `Q-`. Never renumber.
- A provided contract (C-) lives here only; consumers link to it. Changing one is a
  PROPOSAL, and the plan names the consumer files too.
- Superseded entries stay (`status: superseded-by <ID>`) so old code stays explainable.
  Their index lines live in `DECISIONS-SUPERSEDED.md` / `PATTERNS-SUPERSEDED.md`, not
  in the always-loaded indexes; the lint (`--fix`) moves them.
- After any ledger change: `python3 docs/agents/tools/ledger-lint.py --fix` (next free
  ID: `--next D`). It must pass.
- **Confirmed:** when the user confirms an entry in a plan, set `- **Confirmed:** <date>`
  on it. Any edit to an entry removes its Confirmed line.
- A new reusable practice becomes a `candidate` pattern in the same session.
- A settled constraint becomes a decision PROPOSAL in the same session.
<!-- graffino-agentic:end -->

## 1. What this repo is
P55 · GDPR request portal (access / erasure) with deadlines and audit. Full sheet: `docs/brief.md`.
A real organization receives and resolves data subjects' requests: access, rectification, erasure,
portability, objection. Roles: requester (link, no account), operator, responsible (approval), admin.
It verifies identity, collects data from at least two systems, exports a package, erases with legal
exceptions, tracks 30-day deadlines, and keeps an append-only audit log. Runs live.

## 2. Stack and commands
Stack: Spring Boot 4 + Thymeleaf + PostgreSQL (Flyway); Render (Docker) + Neon Postgres (D-007).

```bash
# build, run, test, verify (D-006)
./mvnw -B package                                  # build
./mvnw -B test                                     # test
./mvnw -B verify                                   # full check
docker compose up -d db && ./mvnw spring-boot:run  # run locally (needs the DB_* and ADMIN_* env vars: docs/DEPLOY.md)
scripts/smoke.sh <url>                             # smoke test a live app (ADMIN_EMAIL, ADMIN_PASSWORD from your shell)
# screenshot:  Playwright, light and dark (D-002); command comes with the first UI code
```

## 3. Layout
- `src/main/java/ro/p55/gdpr/` — the app: `config/` (required secrets, DataSource), `security/`, `web/`.
- `src/main/resources/` — `application.yml`, `templates/` (Thymeleaf), `db/migration/` (Flyway).
- `src/test/java/ro/p55/gdpr/` — tests; integration tests use Testcontainers (D-006).
- `Dockerfile`, `render.yaml` — production image and Render Blueprint; `docker-compose.yml` — local DB only.
- `.github/workflows/ci.yml` — CI: verify, ledger lint, Trivy audit (D-010); `.trivyignore.yaml` — accepted vulnerabilities.
- `scripts/smoke.sh` — smoke test against a live URL.
- `ops/keepalive/` — Cloudflare Worker cron that keeps the Render service awake.
- `docs/DEPLOY.md` — deploy steps and the environment variable names.
- `docs/agents/` — the knowledge ledger (decisions, patterns, contracts, questions, architecture).
- `docs/design/` — design guardrails, tokens, registry, mocks and screenshots.
- `.claude/` — the `/plan` and `/build` skills and the planner and builder agents.

## 4. Rules for this repo
- Secrets come only from environment variables (names in `docs/DEPLOY.md`); none has a default, and a missing one stops the app at startup.
- Never commit to `main`; use a branch and a PR (D-004).

## 5. Release
Remote: public GitHub repo `Mihai-Sandu-dev/p55-gdpr` (D-003). A merge to `main` deploys automatically once CI passes (D-010).
After /build: push, PR with base `main`, wait for CI, report; merge only after the user writes "merge" (D-011).
Nothing else is pushed, tagged, merged or deployed without the user's go.

## 6. Definition of done
- The test command passes: `./mvnw -B test` (D-006).
- The build command passes: `./mvnw -B verify` (D-006).
- Screenshots of every changed screen, light and dark, compared with `docs/design/DESIGN.md` (command: Q-004).
- New practices recorded as candidate patterns; open points recorded as Q- entries.
