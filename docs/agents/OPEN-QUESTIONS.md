# Open questions — p55-gdpr

<!-- graffino-agentic:begin v1 -->
> Unknowns. Work that depends on an open question is out of scope until it is
> answered. Only the user answers; an agent never answers by guessing. An agent may
> write a `Proposed answer` the evidence supports; the question stays
> `investigating` until the user confirms it.
> Answered entries stay, with the answer and date, and usually become a D- or PATTERN-.
<!-- graffino-agentic:end -->

## Index
- Q-001 · What is the app for, who uses it, and where does it run? · _answered_
- Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)? · _answered_
- Q-003 · What are the install, build, run, test and lint commands? · _answered_
- Q-004 · How do we screenshot this app, light and dark? · _answered_
- Q-005 · Where is the remote, which branches do we use, and how is the app released? · _answered_
- Q-006 · What are the design tokens, supported sizes and themes, and is there a design board?
- Q-007 · Does the app process personal data, and which rules apply to it? · _answered_

---

## Q-001 · What is the app for, who uses it, and where does it run?
- **Status:** answered 2026-12-09
- **Blocks:** every feature, CONTEXT.md terms, ARCHITECTURE.md, AGENTS.md section 1
- **Who answers:** the project owner
- **Answer:** P55 from the course catalog: a portal where a real organization receives and resolves data subjects' requests (access, rectification, erasure, portability, objection), with identity verification, data from at least two systems, an export package, erasure with legal exceptions, 30-day deadlines with extension, and an append-only audit log. Source: `docs/brief.md`; day plan: `TODO.md`.
- **Recorded as:** AGENTS.md section 1

## Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)?
- **Status:** answered 2026-12-09
- **Blocks:** all code, the layout, the design token source, the commands (Q-003)
- **Who answers:** the project owner
- **Answer:** Spring Boot + Thymeleaf + PostgreSQL; deploy on AWS Lightsail with Docker Compose and Caddy.
- **Recorded as:** D-001

## Q-003 · What are the install, build, run, test and lint commands?
- **Status:** answered 2026-12-09
- **Blocks:** the definition of done (AGENTS.md section 6), tests-first in /build
- **Who answers:** the project owner
- **Answer:** the Maven wrapper on Java 21, as D-006 (approved by the user on 2026-12-09).
- **Recorded as:** D-006; AGENTS.md sections 2 and 6

## Q-004 · How do we screenshot this app, light and dark?
- **Status:** answered 2026-12-09
- **Blocks:** the UI step of /build, `docs/design/screens/`
- **Who answers:** the project owner
- **Answer:** Playwright, light and dark. The exact command comes with the first UI code.
- **Recorded as:** D-002

## Q-005 · Where is the remote, which branches do we use, and how is the app released?
- **Status:** answered 2026-12-09
- **Blocks:** AGENTS.md section 5, any push, tag or deploy
- **Who answers:** the project owner
- **Answer:** public GitHub repo `p55-gdpr`; a merge to `main` deploys automatically; no push, tag or deploy without the user's go.
- **Recorded as:** D-003, D-004

## Q-006 · What are the design tokens, supported sizes and themes, and is there a design board?
- **Status:** open
- **Blocks:** `docs/design/DESIGN.md` tokens, every screen mock
- **Who answers:** the project owner, at the style interview

## Q-007 · Does the app process personal data, and which rules apply to it?
- **Status:** answered 2026-12-09
- **Blocks:** storage, logging, data retention and consent features
- **Who answers:** the project owner
- **Answer:** yes. The app processes personal data of applicants and of the organization's clients (details in `docs/brief.md`). Data security is priority 1.
- **Recorded as:** D-005
