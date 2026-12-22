# URL Shortener — Agentic Software Engineering Interview Assignment

A URL shortener service (core APIs, analytics, reliability features) built through an
agentic SDLC with controlled autonomy: requirement understanding, task decomposition,
multi-step execution, and output generation/validation.

## Stack

- Java 21 + Spring Boot 3.5, **Gradle** (wrapper, multi-project build), REST APIs (OpenAPI contract)
- PostgreSQL 17 (source of truth, Flyway migrations)
- Redis 7 (cache-aside, rate limiting, click counters)
- Docker / Docker Compose, GitHub Actions CI
- JUnit 5, Mockito/AssertJ, Testcontainers (real PostgreSQL/Redis in CI)

> Version note: the design originally named Spring Boot 4; implementation uses the
> current stable 3.5.x line for dependency maturity (springdoc, Testcontainers).
> Recorded as a decision in `docs/implementation/tracking.html`; no design behavior changes.

## Layout

```
URL-Shortener/
├── apps/
│   └── backend/            # the only app: Spring Boot subproject (no frontend)
│       ├── build.gradle
│       └── src/main|test/java/com/urlshortener/{controller,service,repository,entity,config,model,shared}
├── docs/
│   ├── design/html/        # system design (start at index.html)
│   ├── implementation/     # 34 ordered tasks, tests after every task, gates/tracking
│   └── deploy/docker/      # ALL Docker files: Dockerfile, compose.yaml, .env.example
├── skills/                 # downloaded agent skills; see skills/SOURCES.md
├── settings.gradle         # includes apps:backend
├── build.gradle            # root build (shared config only)
├── gradlew / gradle/       # Gradle wrapper
├── AGENTS.md               # agent instructions: skill routing, gates, working rules
└── README.md
```

- There is **no frontend**; `apps/` contains exactly one subproject, `backend`.
- All Docker files live in `docs/deploy/docker/` — nowhere else.

## Build & test

```bash
./gradlew :apps:backend:test        # unit + web-slice tests (H2/in-memory fallbacks)
./gradlew :apps:backend:bootJar     # build the backend jar
```

Integration tests use Testcontainers (real PostgreSQL + Redis) and run in GitHub
Actions CI; locally without Docker they are skipped, never silently passed.
**Tests run after every implementation task**, plus the full suite, before the
next task starts (see `docs/implementation/task-details.html`).

## Run with Docker Compose

```bash
cd docs/deploy/docker
cp .env.example .env        # set real secrets locally; never commit .env
docker compose up --build   # app + PostgreSQL + Redis
curl localhost:8080/actuator/health
```

## Documentation

- Design: `docs/design/html/index.html` — architecture, APIs, algorithms, data model,
  cache, security & reliability, agentic orchestration
- Implementation: `docs/implementation/index.html` — all 34 tasks in build order,
  per-task tests, greenfield/brownfield/ambiguous scenarios, gates and tracking;
  every task links to the design page that specifies it, and design pages link back
- Skills: `skills/SOURCES.md` — full list, sources, commits, licenses
- Agent rules: `AGENTS.md`

## Demo (5 minutes)

```bash
cd docs/deploy/docker
cp .env.example .env   # set DB_PASSWORD, APP_BOOTSTRAP_API_KEY, APP_CLICK_IP_SALT
docker compose up --build -d
curl localhost:8080/actuator/health

KEY=<your APP_BOOTSTRAP_API_KEY>
# create
curl -s -X POST localhost:8080/api/v1/links -H "X-Api-Key: $KEY" \
  -H 'Content-Type: application/json' \
  -d '{"destinationUrl":"https://example.com/hello","alias":"hello"}'
# redirect (302)
curl -si localhost:8080/hello | head -5
# stats (after a click)
curl -s localhost:8080/api/v1/links/<id-from-create>/stats -H "X-Api-Key: $KEY"
# API docs
open http://localhost:8080/swagger-ui.html
```

More docs: `docs/security-review.html`, `docs/observability.html`,
`docs/load-test.html`, `docs/test-strategy.html`, `docs/traceability.html`,
`docs/runbook.html`, `docs/engineering-summary.html`.
