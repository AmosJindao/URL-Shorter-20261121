# Load test (TASK-26)

Script: `apps/backend/load/k6-redirect.js` (redirect p95 threshold 50ms per
design SLO, create arrival rate, failure-rate threshold).

Local smoke run (this VM, H2 + in-memory cache, single instance — indicative
only, not a production benchmark): see engineering summary for numbers.
Production-shaped numbers require Docker Compose (PostgreSQL + Redis) on
representative hardware; run:

```bash
cd docs/deploy/docker && docker compose up --build -d
BASE_URL=http://localhost:8080 API_KEY=<key> CODE=<code> k6 run apps/backend/load/k6-redirect.js
```

Local smoke result (2026-12-21, this VM, H2 + in-memory cache, sequential
300 redirect requests incl. warmup): p50 3.9ms, p95 56.9ms, max 72.0ms.
Indicative only; the 50ms p95 SLO must be re-measured under Compose/k6.
