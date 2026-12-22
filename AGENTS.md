# AGENTS.md — URL Shortener (Agentic Software Engineering Interview Assignment)

## Assignment

- Source requirements: the interview assignment brief provided by the human (not stored in this repo). Confirm the current requirements with the human before any work.
- Goal: a working URL shortener prototype (core APIs, analytics, reliability) built through an agentic SDLC with controlled autonomy — requirement understanding, task decomposition, an explicit orchestration layer (dependency graph, entry/exit gates, parallel paths, human approval checkpoints, bounded retries, fallback/rollback/safe-stop, policy guardrails, audit-grade observability, re-planning), production-quality code, tests, documentation, and a final engineering summary.
- Scenarios to demonstrate: greenfield, brownfield, and ambiguous requirements.
- Principle: agents execute under defined autonomy boundaries; humans own oversight, approvals, and final quality.

## Stack (fixed)

- Java + Spring Boot, REST APIs (OpenAPI contract)
- PostgreSQL (source of truth, Flyway migrations)
- Redis (cache, rate limiting)
- Docker / Docker Compose, GitHub Actions CI
- JUnit, Mockito/AssertJ, Testcontainers (real PostgreSQL/Redis in integration tests)

Do not substitute another language, framework, or datastore without explicit human approval recorded as an ADR in `docs/`.

## Layout

- `docs/` — all project documentation goes here (requirements, architecture, ADRs, API contract, test plan, runbook, engineering summary). No design docs scattered elsewhere.
- `skills/` — downloaded agent skills for this project; see `skills/SOURCES.md` for the full list, sources, commits, and licenses (`skills/_licenses/`). Load the skill matching the current SDLC stage before starting that stage; do not load all skills at once.
- Application code, build files, and infra files are created only when the human asks to start a stage — not preemptively.

## Skill routing by SDLC stage

| Stage | Skills |
|---|---|
| Requirements / ambiguity | `requirements-engineering`, `sdlc-orchestrator` |
| Architecture / design | `software-architecture`, `detailed-design`, `rest-api-design`, `database-schema-designer`, `threat-modeling` |
| Planning / decomposition | `implementation-planning`, `pipeline-verify` |
| Scaffolding | `project-scaffolding`, `spring-scaffold` |
| Implementation | `feature-implementation`, `java-springboot`, `api-design`, `spring-data-jpa`, `redis-setup`, `caching`, `postgres`, `postgresql-optimization` |
| Brownfield | `repository-exploration`, `refactoring`, `debugging`, `code-review` |
| Security | `spring-security`, `security-hardening`, `security-review` |
| Testing / validation | `test-strategy`, `spring-testing`, `java-junit`, `java-testcontainers`, `api-load-tester`, `acceptance-verification` |
| Observability / reliability | `otel-setup`, `site-reliability` |
| Deployment / release | `devops-scaffold`, `multi-stage-dockerfile`, `ci-cd`, `initial-deployment` |
| Documentation | `documentation-writer` |

## Working rules

- Follow the orchestration model in the assignment: explicit dependency graph with entry/exit gates, sequential and parallel paths with synchronization, preserved cross-stage context and decision lineage (stable requirement/decision IDs, traceability), human approval checkpoints for high-impact actions, bounded retries, fallback, rollback, and safe-stop.
- Human approval is required before: changing the fixed stack, destructive data/schema changes, adding paid/external services, deploying anywhere beyond local Docker, or weakening a security control.
- Every stage produces a reviewable artifact in `docs/` (or code + tests) and states its validation evidence; "done" means demonstrated (tests run, output shown), not asserted.
- Track reliability of the process itself: success rate, retry/rollback frequency, MTTR, end-to-end latency — record these in the engineering summary.
- Secrets never go in code, docs, or logs; use environment variables. No hardcoded credentials, including in examples (use placeholders).
- Keep changes small, modular, and testable; prefer the simplest design that satisfies the requirement and record trade-offs as ADRs.
- When upstream outputs change, re-plan downstream work explicitly instead of silently diverging from approved artifacts.
