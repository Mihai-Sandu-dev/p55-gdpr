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
- Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)?
- Q-003 · What are the install, build, run, test and lint commands?
- Q-004 · How do we screenshot this app, light and dark?
- Q-005 · Where is the remote, which branches do we use, and how is the app released?
- Q-006 · What are the design tokens, supported sizes and themes, and is there a design board?
- Q-007 · Does the app process personal data, and which rules apply to it?

---

## Q-001 · What is the app for, who uses it, and where does it run?
- **Status:** open
- **Blocks:** every feature, CONTEXT.md terms, ARCHITECTURE.md, AGENTS.md section 1
- **Who answers:** the project owner

## Q-002 · Which stack does the app use (language, framework, UI toolkit, storage)?
- **Status:** open
- **Blocks:** all code, the layout, the design token source, the commands (Q-003)
- **Who answers:** the project owner

## Q-003 · What are the install, build, run, test and lint commands?
- **Status:** open
- **Blocks:** the definition of done (AGENTS.md section 6), tests-first in /build
- **Who answers:** the project owner, once Q-002 is answered

## Q-004 · How do we screenshot this app, light and dark?
- **Status:** open
- **Blocks:** the UI step of /build, `docs/design/screens/`
- **Who answers:** the project owner, once Q-002 is answered

## Q-005 · Where is the remote, which branches do we use, and how is the app released?
- **Status:** open
- **Blocks:** AGENTS.md section 5, any push, tag or deploy
- **Who answers:** the project owner

## Q-006 · What are the design tokens, supported sizes and themes, and is there a design board?
- **Status:** open
- **Blocks:** `docs/design/DESIGN.md` tokens, every screen mock
- **Who answers:** the project owner

## Q-007 · Does the app process personal data, and which rules apply to it?
- **Status:** open
- **Blocks:** storage, logging, data retention and consent features
- **Who answers:** the project owner
