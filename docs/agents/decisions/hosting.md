# Decisions · Hosting and storage

> Topic file of `docs/agents/DECISIONS.md` (the index). Entries keep their IDs.

## D-007 · Hosting: Render free web service (Docker) and Neon Postgres
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** the stack stays Spring Boot + Thymeleaf + PostgreSQL. The app runs on a Render free web service built from the repo's `Dockerfile` and described in `render.yaml` (auto-deploy from `main`, TLS by Render, `healthCheckPath: /health`). The database is Neon Postgres. Flyway applies migrations at app startup. Secrets live only in Render's environment variables (names in `docs/DEPLOY.md`), never in a file. A Cloudflare Worker cron (`ops/keepalive/`, every 10 minutes) pings `/health/liveness` to keep the service awake. Local development uses Postgres from `docker-compose.yml`; tests use Testcontainers (D-006).
- **Why:** the AWS Lightsail account (D-001) and the Azure for Students account could not be activated; Render + Neon have free plans that fit the deploy-on-merge rule (D-003). Approved by the user on 2026-12-09.
- **Rejected:** AWS Lightsail and Azure for Students (accounts could not be activated); Render `preDeployCommand` for migrations (paid plans only).
- **Evidence:** user, chat 2026-12-09 (deploy skeleton plan)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-09

## D-008 · Persistent files go to object storage, never to the container disk
- **Status:** proposed
- **Date:** 2026-12-09
- **Rule:** nothing that must persist is written to the container disk. Uploaded identity documents and export packages go to Cloudflare R2 (private bucket, encrypted by the app before upload, deleted on a retention schedule); the requester downloads only through the app (expiring, audited link), never a public bucket URL.
- **Why:** Render's disk is ephemeral (D-007); M-02 and M-04 need storage.
- **Rejected:** Render disk (ephemeral; persistent disks are paid-only). Postgres bytea in Neon is still to be compared (Q-008).
- **Evidence:** deploy skeleton plan, 2026-12-09; the user kept it as a proposal until the comparison on 2026-12-15
- **Source:** agent · confidence medium
