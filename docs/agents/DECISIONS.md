# Decisions — gdportal

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
### [Delivery](decisions/delivery.md)
- D-003 · Remote and release: public GitHub repo, deploy on merge to main
- D-004 · Every change after the initial commit goes through a branch and a PR
- D-006 · Build and test with the Maven wrapper (Java 21)
- D-010 · CI gates the deploy: verify, ledger lint, Trivy audit on HIGH/CRITICAL
- D-011 · After /build: push, PR to main, wait for CI, merge only on the user's "merge"

### [Design](decisions/design.md)
- D-002 · Screenshots with Playwright, light and dark
- D-012 · The product is named "GDPoRtal"
- D-013 · Design tokens: the values in docs/design/DESIGN.md → Tokens
- D-016 · The mocks show the logo as "GDPoRtal 365"; the app keeps "GDPoRtal"

### [Hosting](decisions/hosting.md)
- D-007 · Hosting: Render free web service (Docker) and Neon Postgres
- D-008 · Persistent files go to object storage, never to the container disk · _proposed_

### [Requests](decisions/requests.md)
- D-014 · Retention rules are data only, with no screen to edit them
- D-015 · The public request form: one type, email required, validated on the server, rate-limited, unguessable links
- D-017 · The requester has no account: staff roles are OPERATOR, RESPONSIBLE, ADMIN; the requester is a link

### [Security](decisions/security.md)
- D-005 · Personal data: security is priority 1
- D-009 · The first admin comes from ADMIN_EMAIL + ADMIN_PASSWORD, hashed by the app
- D-018 · The audit log is append-only and hash-chained in the database, not in the app
- D-019 · Staff authorization is per path, with no role hierarchy and deny by default
- D-020 · The login rate limit is kept in the app's database, per email + IP and per IP
- D-021 · Security headers on every response, and CORS closed
- D-022 · One test account per staff role comes from SEED_* variables; the admin types new passwords

