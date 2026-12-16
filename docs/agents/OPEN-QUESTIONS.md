# Open questions — gdportal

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
- Q-006 · What are the design tokens, supported sizes and themes, and is there a design board? · _answered_
- Q-007 · Does the app process personal data, and which rules apply to it? · _answered_
- Q-008 · Where do identity documents and export packages persist: Cloudflare R2 or bytea in Neon?
- Q-009 · Which transparent or SVG logo files does the app use? · _answered_
- Q-010 · Is there a design board, and where?
- Q-011 · Which Playwright command takes the screenshots on this machine?
- Q-012 · Where do the deadline alerts at 20 / 25 / 29 days appear: in the app, by email, or both?
- Q-013 · Does the requester get the erasure proof as a page, an email, or both?
- Q-014 · Do the retention rules need a screen, or are they data loaded from the interview? · _answered_
- Q-015 · Which identifiers does the organization keep, and which identity verification method does the portal use?
- Q-016 · Where do staff land after login: the request register (DS-010) or a separate home page?
- Q-017 · What happens to a request when identity cannot be verified or the request is unfounded?
- Q-018 · Which deadline rule applies while the requester's identity is not verified?
- Q-019 · Which pages and actions does each staff role (operator, responsible, admin) have?
- Q-020 · How long are closed requests, their identifiers and their audit log kept?
- Q-021 · Should the app connect to Neon with a role that cannot alter tables or disable triggers?
- Q-022 · From which date does a retention period count, and is its last day still kept?
- Q-023 · How do you recognize a running contract ("contract în derulare") in the data?
- Q-024 · Does every request on live carry a True-Client-IP that the client cannot forge?

---

## Q-001 · What is the app for, who uses it, and where does it run?
- **Status:** answered 2026-12-09
- **Blocks:** every feature, CONTEXT.md terms, ARCHITECTURE.md, AGENTS.md section 1
- **Who answers:** the project owner
- **Answer:** P55 from the course catalog: a portal where a real organization receives and resolves data subjects' requests (access, rectification, erasure, portability, objection), with identity verification, data from at least two systems, an export package, erasure with legal exceptions, 30-day deadlines with extension, and an append-only audit log. Source: `docs/brief.md`.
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
- **Status:** answered 2026-12-10
- **Blocks:** `docs/design/DESIGN.md` tokens, every screen mock
- **Who answers:** the project owner, at the style interview
- **Interview (user, chat 2026-12-10):** the organization is fictional; the user made a logo and a favicon (`imageFiles/`). Colors that fit the logo and inspire trust and seriousness; accent: a blue that fits the logo. Tone: institutional and calm, but still a tool. Font: self-hosted IBM Plex Sans. References: GOV.UK, ANAF / ghiseul.ro, Linear / GitHub. Themes: follow the system, with a toggle. Sizes: 360 px to 1440 px+; requesters must be able to use it on mobile and desktop.
- **Answer:** the tokens in `docs/design/DESIGN.md` → Tokens, approved by the user on 2026-12-10 after viewing the preview. The design board is not settled here: Q-010.
- **Note (user, 2026-12-10):** the colors may be adjusted to the organization's brand after the interview.
- **Preview:** `docs/design/tokens-preview.html` (light and dark side by side); the user approves the tokens after viewing it.
- **Recorded as:** D-013

## Q-007 · Does the app process personal data, and which rules apply to it?
- **Status:** answered 2026-12-09
- **Blocks:** storage, logging, data retention and consent features
- **Who answers:** the project owner
- **Answer:** yes. The app processes personal data of applicants and of the organization's clients (details in `docs/brief.md`). Data security is priority 1.
- **Recorded as:** D-005
- **Confirmed:** 2026-12-09


## Q-008 · Where do identity documents and export packages persist: Cloudflare R2 or bytea in Neon?
- **Status:** open
- **Blocks:** D-008; M-02 (identity documents, 15 Dec) and M-04 (export packages, 18 Dec)
- **Who answers:** the project owner, on 2026-12-15
- **Context:** retention is short: the identity document is deleted after verification, a package when its link expires. Compare R2 with bytea in Neon on that basis.
- **Found so far (2026-12-09):** the R2 docs say an R2 subscription is needed ("Complete the checkout flow to add an R2 subscription to your account"; https://developers.cloudflare.com/r2/get-started/). They do not say whether a card is required for the free tier; check the checkout screen in the Cloudflare dashboard. R2 free tier: 10 GB-month storage, 1M Class A and 10M Class B operations a month, free egress (https://developers.cloudflare.com/r2/pricing/).

## Q-009 · Which transparent or SVG logo files does the app use?
- **Status:** answered 2026-12-10
- **Blocks:** the logo in the header and the favicon of every screen
- **Who answers:** the project owner
- **Context:** `imageFiles/GDPoRtal_Logo.png` (967 × 264) and `GDPoRtal_Favicon.png` (233 × 223) are PNGs on a white background, so they do not sit on the navy header or the dark theme; an SVG or a transparent PNG with a light-on-dark variant would.
- **Answered in part (user, 2026-12-10):** the product is named "GDPoRtal" (without "365"). There is no transparent or SVG logo yet; until there is, the header shows the name "GDPoRtal" as text in the app font. The logo files stay open here.
- **Found (2026-12-10):** the user supplied `imageFiles/gdportal365-logo.svg` (transparent background, no script or external link). Rendered on the header and the dark theme: the shield reads on every background, but the wordmark is navy `#102D59` text and disappears on `color-brand` and in dark; it says "GDPoRtal 365" (D-012 says "GDPoRtal"); it is live `<text>` in Inter / Montserrat / Arial, so it renders differently per device and not in IBM Plex Sans (D-013).
- **Answer (user, 2026-12-10):** the shield from the SVG, plus "GDPoRtal" and the slogan drawn as shapes from Montserrat 700 / 500 (OFL), no runtime font; header = shield + "GDPoRtal"; full logo on login and public pages; favicon = the shield; `role="img"`, accessible name "GDPoRtal".
- **Recorded as:** D-013


## Q-010 · Is there a design board, and where?
- **Status:** open
- **Confirmed:** 2026-12-16
- **Blocks:** publishing mocks for confirmation (`docs/design/DESIGN.md` → Publishing to the board)
- **Who answers:** the project owner
- **Context:** split from Q-006 on 2026-12-10, when the tokens were approved.

## Q-011 · Which Playwright command takes the screenshots on this machine?
- **Status:** open
- **Confirmed:** 2026-12-16
- **Blocks:** the screenshot command in AGENTS.md section 2 (D-002)
- **Who answers:** the project owner
- **Context:** in WSL there is no Node (`npx` is the Windows one), no `pip` and no `python3-venv`; installing a tool runner (uv) was blocked by the permission check on 2026-12-10. Playwright's browsers are in `~/.cache/ms-playwright` (chromium_headless_shell-1248). The DS-001 / DS-002 screenshots of 2026-12-10 were taken with that browser directly: `chrome-headless-shell --no-sandbox --hide-scrollbars --allow-file-access-from-files --window-size=<w>,<h> --screenshot=<file> "file://…/mocks/<DS-id>.html?theme=<light|dark>&state=<state>"`. Options: install Node in WSL (then `npx playwright screenshot`), or `python3-venv` / `pip` (then the Python Playwright), or keep the headless shell as the command.

## Q-012 · Where do the deadline alerts at 20 / 25 / 29 days appear: in the app, by email, or both?
- **Status:** open
- **Blocks:** an alerts table in the schema; the alert part of DS-010 RequestRegister and DS-011 RequestDetail; any alert screen or email
- **Who answers:** the project owner
- **Context:** M-06 asks for alerts at 20 / 25 / 29 days but does not say the channel. Listed on 2026-12-10 with the screen list; no alert screen is listed until this is answered.

## Q-013 · Does the requester get the erasure proof as a page, an email, or both?
- **Status:** open
- **Confirmed:** 2026-12-13
- **Blocks:** DS-009 ErasureProof; an erasure proof table in the schema
- **Who answers:** the project owner
- **Context:** M-05 says the proof is "sent to the requester" (what was erased, anonymized, kept and why).

## Q-014 · Do the retention rules need a screen, or are they data loaded from the interview?
- **Status:** answered 2026-12-10
- **Blocks:** whether the registry gets a RetentionRules screen
- **Who answers:** the project owner
- **Context:** TW-07 says the retention rules come from the interview and are modelled as data; it does not ask for a screen to edit them. Not listed in `docs/design/registry.yaml` until answered.
- **Answer (user, 2026-12-10):** the retention rules are data only (seed / migration from the interview), with no screen to edit them; the brief asks only that they be "modelled as data". Revisit if the interview asks for something else.
- **Recorded as:** D-014

## Q-015 · Which identifiers does the organization keep, and which identity verification method does the portal use?
- **Status:** open
- **Confirmed:** 2026-12-13
- **Blocks:** a CHECK on `identity_verification_steps.method` and more `request_identifiers.kind` values; DS-006 RequesterIdentityCheck; M-02; whether email stays the only required identifier on the public form (D-015)
- **Who answers:** the project owner, at the interview (the method is one of the brief's variables)
- **Context:** email is required on the public form provisionally (D-015). The method (confirmation through the email / phone on record, verification questions, a document) depends on what the organization keeps. Asked together with Q-012 (alert channel) and Q-013 (erasure proof) at the interview.

## Q-016 · Where do staff land after login: the request register (DS-010) or a separate home page?
- **Status:** open
- **Blocks:** the redirect after login; whether a staff home / dashboard screen is listed
- **Who answers:** the project owner, at the interview
- **Context:** the brief asks for a register and statistics (M-08), not a dashboard. Provisionally (user, 2026-12-10) staff land on DS-010 RequestRegister, and the responsible finds what awaits approval through its status filter.
- **Confirmed:** 2026-12-16

## Q-017 · What happens to a request when identity cannot be verified or the request is unfounded?
- **Status:** open
- **Blocks:** a refusal value in the `requests.status` CHECK; a refusal status and screen, the requester's notice, its deadline; DS-010 / DS-011 states
- **Who answers:** the project owner, at the interview
- **Context:** the brief describes verification (M-02) but not the outcome when it fails, nor requests that are manifestly unfounded or excessive. No refusal page is drawn until this is answered (user, 2026-12-10).

## Q-018 · Which deadline rule applies while the requester's identity is not verified?
- **Status:** open
- **Blocks:** how the server fills `requests.deadline_on`; the deadline computation (M-06, T-06) and the deadline badge in DS-010 / DS-011
- **Who answers:** the project owner, at the interview
- **Context:** M-06 says "30 de zile calendaristice de la primire (cu regulă pentru identitate neverificată)" without stating the rule (e.g. the clock starts only after verification, or keeps running). The stage-A mocks count from receipt.

## Q-019 · Which pages and actions does each staff role (operator, responsible, admin) have?
- **Status:** open
- **Blocks:** the role navigation in DS-002, the actions in DS-011, DS-020 Forbidden
- **Who answers:** the project owner, at the interview
- **Context:** M-09 names the roles and gives approval to the responsible, nothing more. The stage-A mocks show, provisionally: operator → requests, audit log, statistics; responsible → also the compliance report; admin → also systems and users.
- **Confirmed:** 2026-12-16

## Q-020 · How long are closed requests, their identifiers and their audit log kept?
- **Status:** open
- **Confirmed:** 2026-12-13
- **Blocks:** any deletion or anonymization of `requests`, `request_identifiers` and the steps of a closed request; what the append-only `audit_log` may reference
- **Who answers:** the project owner, at the interview
- **Context:** raised by the schema plan (2026-12-13). The audit log is append-only (D-018) and every table that points to a request is `ON DELETE RESTRICT`, so today nothing about a request can be removed. The request record itself is personal data; how long it must be kept as proof of compliance is not in the brief.

## Q-021 · Should the app connect to Neon with a role that cannot alter tables or disable triggers?
- **Status:** open
- **Blocks:** a full guarantee for the append-only audit log (D-018); a change to the DB_* variables and `docs/DEPLOY.md`
- **Who answers:** the project owner (to discuss the week of 2026-12-14)
- **Context:** raised by the schema plan (2026-12-13). The app's Neon user owns the tables, so it could run `ALTER TABLE audit_log DISABLE TRIGGER`. An option: Flyway runs as the owner and the app as a role with only SELECT / INSERT (and UPDATE where needed); Render's free plan has no pre-deploy step, so the two would need two connections.
- **Confirmed:** 2026-12-16

## Q-022 · From which date does a retention period count, and is its last day still kept?
- **Status:** open
- **Blocks:** the "kept until" date in `ErasurePlanner` (RETAIN with `retain_years`); the boundary tests `ErasurePlannerTest.retentionBoundary*`; the real `retention_rules` values (D-014)
- **Who answers:** the project owner, at the interview
- **Context:** raised by the erasure planner plan (2026-12-13). The anchor could be the record's date (invoice issue date), the end of the financial year, or the end of the contract. Provisionally (user, 2026-12-13): counted from the record's `recordedOn`, and the last day is still KEEP; DELETE starts the day after. The 10 years for invoices comes from the brief's twist (TW-01) and is in the fixtures as test data until confirmed.

## Q-023 · How do you recognize a running contract ("contract în derulare") in the data?
- **Status:** open
- **Blocks:** evaluating a RETAIN rule's `condition`; today such a record is always KEEP with the condition named for the responsible
- **Who answers:** the project owner, at the interview ("cum recunoașteți un contract în derulare în date?")
- **Context:** raised by the erasure planner plan (2026-12-13). A pure function cannot evaluate a free-text condition. Candidate after the interview (user, 2026-12-13): the connector reports whether the condition holds, and the record goes as expired when it does not.

## Q-024 · Does every request on live carry a True-Client-IP that the client cannot forge?
- **Status:** open
- **Blocks:** the per-address login limits on live (D-020); without the header, production applies only the email limit
- **Who answers:** a manual check on live after the deploy of the roles and security PR
- **Context:** raised in the build of D-020 (2026-12-16). Render appends to the `X-Forwarded-For` the client sent, so its first value is forgeable; community posts (not Render's docs) say Render sits behind Cloudflare and sets `True-Client-IP`. Check (user, 2026-12-16): six failed logins for one email, each with a different forged `X-Forwarded-For` (and a forged `True-Client-IP`), must end on `/login?locked`; and the log must not show the "Login without a True-Client-IP header" warning for normal logins.
