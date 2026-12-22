# AGENTS.md — URL Shortener (Agentic Software Engineering Interview Assignment)

## Assignment

- Source requirements: the interview assignment brief provided by the human (not stored in this repo). Confirm the current requirements with the human before any work.
- Goal: a working URL shortener prototype (core APIs, analytics, reliability) built through an agentic SDLC with controlled autonomy — requirement understanding, task decomposition, an explicit orchestration layer (dependency graph, entry/exit gates, parallel paths, human approval checkpoints, bounded retries, fallback/rollback/safe-stop, policy guardrails, audit-grade observability, re-planning), production-quality code, tests, documentation, and a final engineering summary.
- Scenarios to demonstrate: greenfield, brownfield, and ambiguous requirements.
- Principle: agents execute under defined autonomy boundaries; humans own oversight, approvals, and final quality.

## Stack (fixed)

- Java 21 + Spring Boot 3.5, **Gradle** multi-project build (wrapper; no Maven)
- REST APIs (OpenAPI contract)
- PostgreSQL 17 (source of truth, Flyway migrations; Hibernate validate-only)
- Redis 7 (cache-aside, rate limiting, click counters)
- Docker / Docker Compose, GitHub Actions CI
- JUnit 5, Mockito/AssertJ, Testcontainers (real PostgreSQL/Redis in integration tests, run in CI)

Do not substitute another language, framework, build tool, or datastore without explicit human approval recorded as a decision in `docs/`.

## Layout (fixed)

- `apps/backend/` — the **only** application: Spring Boot subproject. There is **no frontend**; `apps/` contains exactly this one folder.
  - Packages: `com.urlshortener.{controller,service,repository,entity,config,model,shared}` (layered, interface-oriented packages: service interfaces in `service`, implementations in `service.impl`; controllers return model classes only, never entities).
- `docs/design/html/` — system design HTML (source of truth for behavior).
- `docs/implementation/` — 34 ordered tasks (TASK-01…34), per-task tests, scenarios, gates/tracking. Execute tasks in order.
- `docs/deploy/docker/` — **all** Docker files (Dockerfile, compose.yaml, .env.example) live here and nowhere else.
- `skills/` — downloaded agent skills; see `skills/SOURCES.md` for list, sources, commits, licenses (`skills/_licenses/`).
- Root: `settings.gradle`, `build.gradle` (shared config only), `gradlew`, `README.md`, `AGENTS.md`.

## Skill routing by SDLC stage — follow all skills

Load the skill(s) matching the current stage/task **before** starting it, and follow them.
Do not load all skills at once; do not skip a stage's skills because the work looks easy.

| Stage | Skills |
|---|---|
| Requirements / ambiguity | `requirements-engineering`, `sdlc-orchestrator` |
| Architecture / design | `software-architecture`, `detailed-design`, `rest-api-design`, `database-schema-designer`, `no-foreign-keys`, `threat-modeling` |
| Planning / decomposition | `implementation-planning`, `pipeline-verify` |
| Scaffolding | `project-scaffolding`, `spring-scaffold` |
| Implementation | `feature-implementation`, `java-springboot`, `api-design`, `spring-data-jpa`, `redis-setup`, `caching`, `postgres`, `postgresql-optimization` |
| Brownfield | `repository-exploration`, `refactoring`, `debugging`, `code-review` |
| Security | `spring-security`, `security-hardening`, `security-review` |
| Testing / validation | `test-strategy`, `spring-testing`, `java-junit`, `java-testcontainers`, `api-load-tester`, `acceptance-verification` |
| Observability / reliability | `otel-setup`, `site-reliability` |
| Deployment / release | `devops-scaffold`, `multi-stage-dockerfile`, `ci-cd`, `initial-deployment` |
| Documentation | `documentation-writer` |

Each task in `docs/implementation/task-details.html` names its skill(s); those are mandatory for that task.

## Working rules

- **Task order:** implement TASK-01 → TASK-34 in order (`docs/implementation/tasks.html`). One task at a time; commit per task on `dev_1`.
- **Tests after every task (mandatory):** write/run the task's tests, then re-run the full existing suite (`./gradlew :apps:backend:test`; Testcontainers integration in CI). Green → record evidence (command + result) in the commit and `docs/implementation/tracking.html` → next task. Red → fix within bounded retries or roll back; never stack the next task on a red suite.
- **Push cadence:** push `dev_1` to GitHub after every 5 completed tasks (and at the end).
- Follow the orchestration model: explicit dependency graph with entry/exit gates, sequential and parallel paths with synchronization, preserved cross-stage context and decision lineage (stable IDs, traceability), human approval checkpoints for high-impact actions, bounded retries, fallback, rollback, and safe-stop.
- Human approval is required before: changing the fixed stack/layout, destructive data/schema changes, adding paid/external services, deploying anywhere beyond local Docker, weakening a security control, or merging to `main`.
- Every stage produces a reviewable artifact in `docs/` (or code + tests) and states its validation evidence; "done" means demonstrated (tests run, output shown), not asserted.
- Track reliability of the process itself: success rate, retry/rollback frequency, MTTR, end-to-end latency, human interventions — record in the engineering summary.
- Secrets never go in code, docs, or logs; use environment variables. No hardcoded credentials, including in examples (use placeholders). `.env` is never committed.
- Keep changes small, modular, and testable; prefer the simplest design that satisfies the requirement and record trade-offs as decisions.
- When upstream outputs change, re-plan downstream work explicitly (update design/implementation HTML first) instead of silently diverging from approved artifacts.
- Environment honesty: this VM has no Docker/PostgreSQL/Redis; JDK 21 is at `~/.local/jdk`. Compose/Testcontainers validation runs in GitHub Actions CI; local tests use H2 + in-memory cache/rate-limit fallbacks behind the same interfaces. State this limitation plainly wherever results are reported.
