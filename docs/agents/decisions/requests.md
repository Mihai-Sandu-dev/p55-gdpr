# Decisions · Requests: the public form and retention rules

> Topic file of `docs/agents/DECISIONS.md` (the index). Entries keep their IDs.

## D-014 · Retention rules are data only, with no screen to edit them
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** the retention rules and legal exceptions (TW-07) are data loaded by a seed or a Flyway migration from the interview. There is no screen to edit them. Revisit if the interview asks for one.
- **Why:** the user's answer to Q-014; the brief asks only that they be "modelled as data".
- **Rejected:** a RetentionRules admin screen (not asked for by the brief).
- **Evidence:** user, chat 2026-12-10; `docs/brief.md` (TW-07)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-13

## D-015 · The public request form: one type, email required, validated on the server, rate-limited, unguessable links
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** a public request (M-01) has exactly one type: access, rectification, erasure, portability or objection; for two types the requester sends two requests (the confirmation offers "Trimite și o cerere de alt tip", prefilled on the server, never through the URL). Email is required (provisional until Q-015); phone and client number are optional. The free text is optional, at most 2000 characters, and required for rectification. Every rule is checked on the server too, answering 4xx with a clear message. The free text is always rendered escaped (an XSS test at build). The response never depends on whether the person is in the records (TW-06). Submissions are rate-limited, with the counters kept in the app's database and no external service. The request number is for display only; the requester's link uses a random token, never the number, so other people's requests cannot be guessed (TW-05, TW-06). Every page, public and staff, addresses the reader as "dumneavoastră" (user, 2026-12-10).
- **Why:** the user's answers, 2026-12-10; the brief says "tip" in the singular and each type has its own deadline and flow; Lab 2 asks for server-side validation and rate limiting without an external service.
- **Rejected:** "tu" on staff pages; several types per request; validation in the browser only; an external rate-limit or captcha service (D-005); links built from the request number.
- **Evidence:** user, chat 2026-12-10; `docs/brief.md`, `docs/REQUIREMENTS.md` (M-01, TW-05, TW-06)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-017 · The requester has no account: staff roles are OPERATOR, RESPONSIBLE, ADMIN; the requester is a link
- **Status:** approved
- **Date:** 2026-12-13
- **Rule:** `users` holds staff only, with `role` limited by a CHECK to `OPERATOR`, `RESPONSIBLE`, `ADMIN`. The fourth role of M-09, the requester ("solicitant (link)"), has no account and no `users` row: it reaches its request through a random link token, of which only the SHA-256 is stored (`requests.access_token_hash`, D-015). What each staff role may do is Q-019.
- **Why:** the brief names the requester's role as "solicitant (link)" and the public form works without an account (M-01); the user confirmed it at the schema plan.
- **Rejected:** a `REQUESTER` row in `users` (an account nobody asked for; more personal data to protect, D-005).
- **Evidence:** user, chat 2026-12-13 (schema plan); `docs/brief.md` (M-09); `V2__users_roles.sql`, `V4__requests.sql`; test `SchemaTest`
- **Source:** user · confidence high
- **Confirmed:** 2026-12-13
