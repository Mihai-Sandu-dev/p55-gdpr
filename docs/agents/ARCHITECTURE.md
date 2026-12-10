# Architecture — gdportal

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
Spring Boot 4 web app (Thymeleaf views) on PostgreSQL. Today: the deploy skeleton:
form login, a `users` table, `/health`. Hosted on Render, database on Neon (D-007).

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| Required secrets | `src/main/java/ro/p55/gdpr/config/RequiredSecrets.java` | binds and checks DB_* and ADMIN_*; a missing or invalid one stops startup, named without its value | environment |
| Production check | `src/main/java/ro/p55/gdpr/config/ProductionProfileCheck.java` | on Render (`RENDER=true`) refuses to start without the `prod` profile | environment |
| DataSource | `src/main/java/ro/p55/gdpr/config/DataSourceConfig.java` | Hikari pool built from the validated DB_* values | PostgreSQL |
| Security | `src/main/java/ro/p55/gdpr/security/SecurityConfig.java` | form login (`/login`), bcrypt, users from the `users` table; `/health/**` public | `users` |
| Admin bootstrap | `src/main/java/ro/p55/gdpr/security/AdminBootstrap.java` | creates the first admin from ADMIN_EMAIL + ADMIN_PASSWORD (bcrypt, login encoder) when `users` is empty | `users` |
| Web | `src/main/java/ro/p55/gdpr/web/HomeController.java`, `templates/` | login page, home page | — |
| Health | Actuator, `application.yml` | `/health` (with DB), `/health/liveness` (no DB); nothing else exposed | PostgreSQL |
| Keep-alive | `ops/keepalive/` | Cloudflare Worker cron, every 10 min, GET `/health/liveness` | the Render service |

## Data flow
Browser → Render (HTTPS) → app (`X-Forwarded-*`) → Neon Postgres.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| Users (email, bcrypt hash, role) | `users` table, migration `V1__users.sql` | Security | revisited in the schema plan |
| Files that must persist | not decided | — | never the container disk (Render disk is ephemeral); D-008 proposed, Q-008 |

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
