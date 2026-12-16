# Architecture — gdportal

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
Spring Boot 4 web app (Thymeleaf views) on PostgreSQL. Today: the deploy skeleton
(form login, `/health`) and the database schema for requests, systems, retention rules
and the audit log (no Java code uses the new tables yet). Hosted on Render, database on
Neon (D-007).

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| Required secrets | `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java` | binds and checks DB_* and ADMIN_*; a missing or invalid one stops startup, named without its value | environment |
| Production check | `src/main/java/ro/p55/gdpr/config/ProductionProfileCheck.java` | on Render (`RENDER=true`) refuses to start without the `prod` profile | environment |
| DataSource | `src/main/java/ro/p55/gdpr/config/DataSourceConfig.java` | Hikari pool built from the validated DB_* values | PostgreSQL |
| Security | `src/main/java/ro/p55/gdpr/security/SecurityConfig.java` | form login (`/login`), bcrypt, users from the `users` table; roles per path, deny by default (D-019); 302 to login for browsers, 401 otherwise; security headers, CORS closed (D-021) | `users` |
| Login rate limit | `src/main/java/ro/p55/gdpr/security/LoginRateLimit.java`, `ClientAddress.java` | failures per email + address and per address, hashed, locked 15 min (D-020); the address is True-Client-IP (Q-024) | `rate_limits` |
| Admin bootstrap | `src/main/java/ro/p55/gdpr/security/AdminBootstrap.java` | creates the first admin from ADMIN_EMAIL + ADMIN_PASSWORD (bcrypt, login encoder) when `users` is empty | `users` |
| Web | `src/main/java/ro/p55/gdpr/web/HomeController.java`, `templates/` | login page, home page | — |
| Erasure planner | `src/main/java/ro/p55/gdpr/erasure/` | pure function: retention rules + records found for one requester → per system DELETE / ANONYMIZE / KEEP with reason; shared records are anonymized only for the requester; no DB, no I/O yet | — |
| Health | Actuator, `application.yml` | `/health` (with DB), `/health/liveness` (no DB); nothing else exposed | PostgreSQL |
| Keep-alive | `ops/keepalive/` | Cloudflare Worker cron, every 10 min, GET `/health/liveness` | the Render service |

## Data flow
Browser → Render (HTTPS) → app (`X-Forwarded-*`) → Neon Postgres.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| Login failure counters (SHA-256 keys only) | `rate_limits`, `V6__rate_limits.sql` | Login rate limit | rows deleted once their window and lock are over (D-020) |
| Staff users (email, bcrypt hash, role, enabled) | `users`, `V1__users.sql`, `V2__users_roles.sql` | Security | roles OPERATOR / RESPONSIBLE / ADMIN; the requester has no account (D-017) |
| Connected systems, retention rules | `connected_systems`, `retention_rules`, `V3__systems_and_retention.sql` | — | empty until the interview (D-014) |
| Requests and their work | `requests`, `request_identifiers`, `identity_verification_steps`, `connector_results`, `V4__requests.sql` | — | personal data (D-005); kept how long: Q-020 |
| Audit log | `audit_log`, `V5__audit_log.sql` | the database (triggers) | append-only, hash-chained (D-018) |
| Files that must persist | not decided | — | never the container disk (Render disk is ephemeral); D-008 proposed, Q-008 |

## Database schema
Flyway migrations in `src/main/resources/db/migration/`, applied at startup. Every foreign
key is `ON DELETE RESTRICT`. Fixed lists are CHECK constraints; values that wait for the
interview are left open or carry a `-- Q-` comment (PATTERN-006, candidate).

```mermaid
erDiagram
    users ||--o{ requests : "assigned_to"
    users ||--o{ identity_verification_steps : "performed_by"
    users ||--o{ audit_log : "actor_user_id"
    requests ||--|{ request_identifiers : "has"
    requests ||--o{ identity_verification_steps : "verified by"
    requests ||--o{ connector_results : "answered by"
    requests ||--o{ audit_log : "logged in"
    connected_systems ||--o{ connector_results : "gives"
    connected_systems ||--o{ retention_rules : "has"

    users {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar role "OPERATOR | RESPONSIBLE | ADMIN"
        boolean enabled
    }
    requests {
        bigint id PK
        varchar public_number UK "display only"
        bytea access_token_hash UK "sha256 of the link token"
        varchar type "ACCESS | RECTIFICATION | ERASURE | PORTABILITY | OBJECTION"
        varchar status "NEW .. COMPLETED (Q-017)"
        timestamptz received_at
        date deadline_on "set by the server (Q-018)"
        date extended_deadline_on "needs extension_reason"
        bigint assigned_to FK
    }
    request_identifiers {
        bigint request_id FK
        varchar kind "EMAIL | PHONE | CLIENT_NUMBER (Q-015)"
        varchar value
    }
    identity_verification_steps {
        bigint request_id FK
        varchar method "open (Q-015)"
        varchar outcome "PENDING | PASSED | FAILED"
        bigint performed_by FK
    }
    connected_systems {
        bigint id PK
        varchar code UK
        varchar connector_kind "OWN_DB | CSV_EXPORT | API | MAILER"
    }
    retention_rules {
        bigint system_id FK
        varchar data_category
        varchar action "ERASE | ANONYMIZE | RETAIN"
        int retain_years
        text legal_basis
    }
    connector_results {
        bigint request_id FK
        bigint system_id FK
        varchar operation "FIND | EXPORT | ERASE"
        varchar outcome "OK | NO_DATA | FAILED"
        jsonb summary "counts only"
    }
    audit_log {
        bigint id PK "contiguous, set by trigger"
        bigint request_id FK
        varchar actor_kind "STAFF | REQUESTER | SYSTEM"
        bigint actor_user_id FK
        varchar action
        jsonb details "ids, no names or emails"
        bytea prev_hash
        bytea hash UK
    }
```

**Audit log (D-018).** A `BEFORE INSERT` trigger takes an advisory lock, sets `id`,
`occurred_at`, `prev_hash` and `hash = sha256(prev_hash || canonical row)`; UPDATE, DELETE and
TRUNCATE raise "audit_log is append-only". To check the chain, recompute each hash in `id`
order (as `SchemaTest.everyAuditEntryChainsToThePreviousOne` does). The table owner can still
disable the triggers: Q-021.

**Waiting for the interview:** documents and packages (Q-008), alerts (Q-012), the erasure
proof (Q-013), the verification method and more identifiers (Q-015), a refusal status (Q-017),
the deadline rule (Q-018), role permissions (Q-019), how long requests are kept (Q-020).

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Render env; shell locally | DataSource, Flyway | JDBC URL to Neon (direct, not pooler) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Render env; shell locally | AdminBootstrap | password ≥ 12 chars; hashed with the login encoder; applied only while `users` is empty |
| `PORT` | Render | server | default 8080 |
| `SPRING_PROFILES_ACTIVE` | `render.yaml` | ProductionProfileCheck | must be `prod` on Render |
| `RENDER` | Render (always `true`) | ProductionProfileCheck | detects production |
| `JAVA_TOOL_OPTIONS` | `render.yaml` | JVM | memory for 512 MB |
| `HEALTH_URL` | `ops/keepalive/wrangler.toml` | Worker | public URL only |
<!-- names only, never values -->

## Build, deploy, runtime
Maven wrapper on Java 21 (D-006). `Dockerfile` builds the jar without tests (they need
Docker) and runs it as a non-root user. Render deploys a commit on `main` once CI passes
(D-003, D-010, `render.yaml`: `checksPass`); CI is `.github/workflows/ci.yml`. Flyway migrates
at startup. Live check: `scripts/smoke.sh <url>`. Steps: `docs/DEPLOY.md`.

## Boundaries
Personal data: security first (D-005). Secrets live only in environment variables.
Actuator exposes only `health`, without details.
