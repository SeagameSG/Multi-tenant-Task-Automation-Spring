# Real-time Multi-tenant Task Automation Engine

This project is a compact automation platform inspired by Zapier, designed to show how to build a multi-tenant backend that stays safe under concurrency and partial infrastructure failures.

## Project scope

The current version focuses on backend architecture and operational visibility:

- Tenant-owned workflows (`tenant_id` is enforced across reads and writes)
- Protected API and dashboard routes with JWT-based auth
- Webhook ingestion endpoint for external trigger events
- Spring Integration-based dispatch handoff
- Redis Pub/Sub dispatch with local async fallback
- Execution tracking with lifecycle state (`QUEUED`, `RUNNING`, `SUCCESS`, `FAILED`)
- Built-in Thymeleaf dashboard for quick tenant-level monitoring and workflow creation

## End-to-end execution path

1. A webhook is received on `/webhooks/{tenantId}/{webhookPath}`.
2. The system loads workflows only for that tenant and webhook path.
3. Matching workflows are sent into the Integration channel.
4. A new execution is saved as `QUEUED`.
5. Dispatch publishes the job to Redis; if publish fails, local async execution is used.
6. Worker moves state atomically from `QUEUED` to `RUNNING`.
7. Action logic is executed (email action is currently simulated via logs).
8. Execution is finalized as `SUCCESS` or `FAILED`.
9. Dashboard and API expose recent tenant-scoped status.

## Frontend (Thymeleaf)

- `GET /dashboard`: tenant overview with workflow and execution signals
- `GET /dashboard/workflows/new`: workflow creation form
- `POST /dashboard/workflows`: validated workflow creation in current tenant context

The UI is intentionally minimal so the project remains centered on backend correctness and system behavior.

## Security baseline (Option A)

- `/api/**` and `/dashboard/**` are JWT-protected (resource server mode)
- Tenant context for protected routes comes from JWT claim `tenant_id`
- Header-based tenant fallback is accepted only for `/webhooks/**`
- Public webhooks can be guarded with optional shared secret `X-Webhook-Secret`

This baseline is intentionally pragmatic: simple to operate, easy to explain in interviews, and ready for stronger controls later (signatures, replay protection, rate limits).

## Engineering decisions that matter

### Concurrency control

Duplicate delivery and parallel workers are expected in event-driven systems. Instead of lock-heavy coordination, execution updates are performed with expected-state SQL transitions. A worker can continue only if `QUEUED -> RUNNING` succeeds, which naturally drops duplicate work without global locks.

### Tenant isolation in mixed sync/async flow

Tenant context is derived at request entry, then propagated into async execution using task decoration. Repositories are tenant-scoped so reads and writes stay local to one tenant boundary, including dashboard queries.

### Reliability during Redis issues

Redis is used as primary dispatch transport. If publish fails, dispatch immediately falls back to local async processing. This keeps automation alive during partial outages while preserving visibility through structured logs and counters.

### Backpressure at ingestion edge

Fan-out per webhook is capped by configuration (`max-fan-out-per-trigger`). This avoids pathological bursts where one trigger creates too many worker tasks and destabilizes the service.

## Configuration reference

- `app.security.jwt-secret`: HMAC key for JWT decoding
- `app.security.webhook-secret`: optional secret for webhook endpoint protection
- `app.dispatch.redis-enabled`: toggle Redis transport
- `app.dispatch.redis-topic`: Redis Pub/Sub topic name
- `app.dispatch.max-fan-out-per-trigger`: fan-out guardrail for burst protection

## Run and test

```powershell
docker compose up -d
$env:WEBHOOK_SECRET="local-webhook-secret"
.\mvnw.cmd spring-boot:run
```

```powershell
.\mvnw.cmd test
```