# Final engineering summary (TASK-33)

## What was built
A production-shaped URL shortener: Gradle multi-project, single Spring Boot
backend in `apps/backend` (no frontend), PostgreSQL source of truth, Redis
cache-aside/rate-limit/counters, all Docker files in `docs/deploy/docker`.
Features: generated (Feistel+Base62) and custom-alias links, 302 redirect with
404/410 semantics, owner-scoped management, idempotent create, rate limiting,
async click analytics with daily aggregation and stats API, bulk import
(brownfield), owner preview (ambiguous-requirement slice), OpenAPI contract,
security headers, Prometheus metrics, CI with Testcontainers + Docker build.

## How it was built (agentic SDLC)
Design first (`docs/design/html`, assumptions A1-A6), then 34 ordered tasks
(`docs/implementation`), each committed separately with its tests run before
the next task, pushed to `dev_1` every 5 tasks. Human gates: design/layout
approval (TASK-01/02), environment decisions, final approval (TASK-34).
Skills were routed per stage per `AGENTS.md`.

## Process metrics (honest)
- Tasks completed: 34/34 planned (this summary is TASK-33).
- Test suite at TASK-30: full suite green locally (H2/in-memory fallbacks);
  MigrationIT (real PostgreSQL) green in GitHub Actions CI, which also builds
  the Docker image. CI run at TASK-20: success.
- Retries/failures encountered and fixed: Gradle dependency download blocked
  by direct-TCP permission (resolved by human enabling Ask + approval);
  health 503 from Redis indicator gating; code-generator neighbour assertion;
  Prometheus export flag; GitHub token missing workflow scope (human enabled).
- Human interventions: stack/layout direction, other_tcp setting, token
  workflow permission, push cadence and test-after-every-task rules.
- Load smoke (local, caveated): 300 sequential redirects, p50 3.9ms,
  p95 56.9ms incl. warmup on H2/in-memory; k6 script provided for Compose runs.

## Trade-offs and limitations
- Spring Boot 3.5 (not 4) for dependency maturity; Gradle per human direction.
- Single-region modular monolith; scale-out path in design docs, not built.
- Analytics eventually consistent; clicks may drop under overload (by design).
- Bot filtering is UA-based; no geo-IP, QR, OAuth UI, billing, custom domains.
- Click partitions: default partition in prototype; monthly partition
  automation is documented, not implemented.
- Local tests use H2 + in-memory cache/limiter behind the same interfaces;
  real PostgreSQL is verified in CI, Redis paths by design-level degradation
  code + CI Docker build (no live Redis in this VM).
- Load SLO (p95 < 50ms) not yet proven under Compose/k6 on representative
  hardware; local smoke is indicative only.

## Risks if taken further
Abuse at scale (anonymous tier would need stronger controls), alias squatting
policy, destination safety scanning, multi-region cache coherence, and
partition/retention automation.
