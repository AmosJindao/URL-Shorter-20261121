# Operations runbook (TASK-32)

## Deploy / rollback
- Deploy: `cd docs/deploy/docker && docker compose up --build -d`
- Rollback: check out the previous known-good commit/tag, rebuild, `docker compose up -d`.
  Flyway migrations are forward-only; never edit an applied migration. A rollback
  that crosses a migration requires a compensating forward migration.
- Decision point: if health is not UP within 2 minutes or error rate spikes,
  roll back first, diagnose second.

## Backup / restore (PostgreSQL)
```bash
docker compose exec postgres pg_dump -U urlshortener urlshortener > backup.sql
docker compose exec -T postgres psql -U urlshortener urlshortener < backup.sql
```
Restore drill: restore into a throwaway database and run the test suite's
MigrationIT shape checks (tables + sequence) before trusting a backup.

## API keys
- Bootstrap key comes from `APP_BOOTSTRAP_API_KEY` (created if absent).
- Revoke: set `revoked_at` for the key row; auth cache bounds lag to 60s.
- Rotate: create new key row (SHA-256 hash of the raw key), switch clients,
  then revoke the old key. Raw keys are never stored or logged.

## Retention / maintenance
- Daily aggregation runs 00:15 UTC (`AggregationService`).
- Raw `click_events` retention target 90 days: drop old monthly partitions
  (default partition in the prototype; add monthly partitions before scale).
- Redis is a cache: flushing it costs latency, not correctness. Rate-limit
  counters reset on flush (creation fails closed only while Redis is down).

## Incidents
- Redis down: redirects fall back to PostgreSQL; creation returns 503
  (fail-closed limiter). Check `redirect.cache` metrics.
- Analytics down: clicks drop, `click.record.dropped` rises; redirects unaffected.
- DB down: health DOWN; redirects serve from cache until TTL, then 500s.
