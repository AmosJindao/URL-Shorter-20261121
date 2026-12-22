# URL Shortener — Agentic Software Engineering Interview Assignment

A URL shortener service (core APIs, analytics, reliability features) built through an
agentic SDLC with controlled autonomy: requirement understanding, task decomposition,
multi-step execution, and output generation/validation.


## Stack

- Java + Spring Boot, REST APIs (OpenAPI contract)
- PostgreSQL (source of truth, Flyway migrations)
- Redis (cache, rate limiting)
- Docker / Docker Compose, GitHub Actions CI
- JUnit, Mockito/AssertJ, Testcontainers

## Layout

- `docs/` — all project documentation: requirements, architecture and ADRs, API
  contract, test plan, deployment runbook, final engineering summary
  - `docs/design/html/` — system design as standalone HTML pages (start at `index.html`):
    architecture, APIs, key algorithms, data model, cache design, security & reliability,
    agentic orchestration
- `skills/` — downloaded agent skills for this project; see `skills/SOURCES.md`
  for the full list, sources, commits, and licenses
- `AGENTS.md` — agent instructions: skill routing by SDLC stage, approval gates,
  working rules
