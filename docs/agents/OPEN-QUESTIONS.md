# Open questions — p55-gdpr

<!-- graffino-agentic:begin v1 -->
> Unknowns. Work that depends on an open question is out of scope until it is
> answered. Only the user answers; an agent never answers by guessing. An agent may
> write a `Proposed answer` the evidence supports; the question stays
> `investigating` until the user confirms it.
> Answered entries stay, with the answer and date, and usually become a D- or PATTERN-.
<!-- graffino-agentic:end -->

## Index
- Q-001 · What is the app for, who uses it, and where does it run?
- Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)? · _investigating_
- Q-003 · What are the install, build, run, test and lint commands?
- Q-004 · How do we screenshot this app, light and dark? · _investigating_
- Q-005 · Where is the remote, which branches do we use, and how is the app released? · _answered_
- Q-006 · What are the design tokens, supported sizes and themes, and is there a design board?
- Q-007 · Does the app process personal data, and which rules apply to it? · _answered_

---

## Q-001 · What is the app for, who uses it, and where does it run?
- **Status:** open
- **Blocks:** every feature, CONTEXT.md terms, ARCHITECTURE.md, AGENTS.md section 1
- **Who answers:** the project owner
- **Partial answer (user, 2026-12-09):** project P55 from the course catalog. The full sheet goes in `docs/brief.md`, the day plan in `TODO.md`. Neither file is in the repo yet. Add nothing that is not in the sheet.

## Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)?
- **Status:** investigating
- **Blocks:** all code, the layout, the design token source, the commands (Q-003)
- **Who answers:** the project owner
- **Proposed answer:** see D-001 (proposed, not approved).

## Q-003 · What are the install, build, run, test and lint commands?
- **Status:** open
- **Blocks:** the definition of done (AGENTS.md section 6), tests-first in /build
- **Who answers:** the project owner, once D-001 is approved
- **Note:** the user asked for the commands as a PROPOSAL after the stack is chosen.

## Q-004 · How do we screenshot this app, light and dark?
- **Status:** investigating
- **Blocks:** the UI step of /build, `docs/design/screens/`
- **Who answers:** the project owner
- **Proposed answer:** see D-002 (proposed, not approved).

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
- **Answer:** yes. The app processes personal data of applicants and of the organization's clients (details in `docs/brief.md`, not in the repo yet). Data security is priority 1.
- **Recorded as:** D-005
