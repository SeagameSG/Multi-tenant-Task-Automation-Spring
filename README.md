# Real-time Multi-tenant Task Automation Engine

A mini Zapier-like automation backend focused on practical SaaS engineering problems that recruiters care about: **concurrency**, **tenant isolation**, and **operational resilience**.


## What is implemented

- Multi-tenant workflow model with strict `tenant_id` ownership.
- OAuth2/JWT protected API and dashboard routes (`/api/**`, `/dashboard/**`).
- Ingest endpoint for webhooks (`POST /webhooks/{tenantId}/{webhookPath}`).
- Optional webhook shared-secret check via `X-Webhook-Secret`.
- Spring Integration dispatch pipeline.
- Redis Pub/Sub dispatch + local async fallback.
- Execution lifecycle persisted in DB (`QUEUED -> RUNNING -> SUCCESS/FAILED`).
- Built-in Thymeleaf UI for operations visibility and workflow creation.

## Architecture flow

1. Webhook request arrives at `/webhooks/{tenantId}/{webhookPath}`.
2. Tenant-scoped workflows are loaded by webhook path.
3. Matching workflows are sent to Integration input channel.
4. Dispatch service persists execution as `QUEUED`.
5. Job is published to Redis topic (or processed locally on fallback).
6. Worker atomically transitions state (`QUEUED -> RUNNING`).
7. Worker executes action (email action currently simulated by logs).
8. Worker marks `SUCCESS` or `FAILED`.
9. Dashboard/API show tenant-scoped workflow and execution data.

## Built-in frontend (Thymeleaf)

- `GET /dashboard`: tenant-scoped health and execution overview.
- `GET /dashboard/workflows/new`: create workflow form.
- `POST /dashboard/workflows`: creates workflow in current tenant context.

The UI is intentionally lightweight and operationally focused.

## Security baseline

- JWT resource-server protection for `/api/**` and `/dashboard/**`.
- Tenant is resolved from JWT claim `tenant_id` for protected routes.
- Tenant header fallback is only trusted on `/webhooks/**` paths.
- Optional webhook secret protects public webhook endpoints from anonymous abuse.

## Problem-solving highlights

### 1) Concurrency race control

**Problem**
- Duplicate deliveries or parallel workers can process one execution multiple times.

**Solution**
- Status transitions use atomic SQL update with expected-state checks.
- Worker proceeds only when `markRunning` succeeds.
- Duplicate deliveries are safely ignored (`skip_duplicate`).

**Impact**
- Prevents double processing without global locks.
- Maintains throughput under parallel workload.

### 2) Tenant isolation across sync + async paths

**Problem**
- Tenant context can be lost or mixed in async execution paths.

**Solution**
- Tenant context is extracted by filter and propagated through async task decorator.
- Data access is tenant-scoped by repository methods.
- Dashboard/API only expose tenant-local datasets.

**Impact**
- Reduces cross-tenant leakage risk.
- Keeps isolation model understandable and auditable.

### 3) Reliability under partial infrastructure failure

**Problem**
- Redis outage can break dispatch and stop automation.

**Solution**
- Primary dispatch through Redis Pub/Sub.
- Immediate fallback to local async worker on publish error.
- Structured logs + counters for visibility.

**Impact**
- Automation remains functional during Redis incidents.
- Faster incident triage from observable fallback signals.

### 4) Backpressure and fan-out safety

**Problem**
- Single webhook can fan out to too many workflows and overload workers.

**Solution**
- `max-fan-out-per-trigger` cap at ingestion time.
- Truncation is explicit and logged.

**Impact**
- Better resource protection during bursts.
- Predictable degradation behavior.

## Local run

```powershell
docker compose up -d
$env:WEBHOOK_SECRET="local-webhook-secret"
.\mvnw.cmd spring-boot:run
```

## Run tests

```powershell
.\mvnw.cmd test
```

## Key configuration

- `app.security.jwt-secret`: HMAC secret for JWT decoding.
- `app.security.webhook-secret`: optional shared secret for webhook ingestion.
- `app.dispatch.redis-enabled`: enable/disable Redis dispatch.
- `app.dispatch.max-fan-out-per-trigger`: protect worker pool during bursts.

## Suggested next steps

- Replace simulated email action with real SMTP/provider adapter.
- Add retries + DLQ (Redis Streams) for stronger durability.
- Add webhook signature verification and replay protection.
- Add tenant-level rate limits and idempotency keys.
