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
