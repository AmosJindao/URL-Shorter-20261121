# Observability (TASK-25)

- **Metrics** (Micrometer → `/actuator/prometheus`, API-key protected):
  `redirect.success`, `redirect.cache{result=hit|miss|negative-hit}`,
  `click.recorded{bot}`, `click.record.dropped`, plus JVM/HTTP defaults.
- **Health**: `/actuator/health` public, probes enabled; Redis health gated by
  `APP_REDIS_ENABLED`.
- **Logs**: structured console logs with `traceId` in MDC; every response carries
  `X-Trace-Id` (echoed if the client sends one).
- **SLO mapping** (design: security-reliability.html): redirect p95 from HTTP
  server metrics; cache-hit ratio from `redirect.cache`; analytics loss from
  `click.record.dropped` vs `click.recorded`.
