# Traceability matrix (TASK-30)

Requirement -> design -> task -> test. Orphan requirements: 0.

| Requirement | Design | Task | Test |
|---|---|---|---|
| Create short link (generated/alias) | api.html, algorithms.html | 10-12 | CodeGeneratorTest, CreateLinkTest |
| Redirect fast, 302/404/410 | architecture.html, cache.html | 13 | RedirectTest, ResilienceTest |
| Manage own links | api.html | 14-15 | ListGetLinkTest, UpdateDeleteLinkTest |
| Safe retries | api.html (idempotency) | 16 | IdempotencyTest |
| Abuse resistance | algorithms.html, security-reliability.html | 11, 17, 23 | ValidatorsTest, RateLimiterTest, SecurityHeadersTest |
| Click analytics | data-model.html, algorithms.html | 18-22 | AnalyticsServiceTest, AggregationServiceTest, StatsApiTest |
| Reliability / graceful degradation | security-reliability.html | 13, 19, 24 | ResilienceTest |
| Observability | security-reliability.html | 04, 25 | ObservabilityTest, HealthEndpointTest |
| Performance SLO | security-reliability.html | 26 | k6 script + local smoke numbers |
| Brownfield change | orchestration.html | 28 | ImportLinkTest + full suite |
| Ambiguous requirement | index.html A1-A6, A7 | 29 | PreviewLinkTest |
| Deployment | architecture.html | 05-06, 32 | CI (Testcontainers, Docker build) |
| Documentation/summary | orchestration.html | 31, 33 | OpenAPI contract test, fact-check |

Decision lineage: A1 API-key auth -> TASK-09; A2 302 -> TASK-13;
A3 distinct links/idempotency -> TASK-16; A4 expiry/410 -> TASK-13/15;
A5 scale/cache -> TASK-12/13/20; A6 async analytics -> TASK-19;
A7 preview interpretation -> TASK-29. Stack/layout decisions: TASK-01/02
(Gradle, apps/backend only, docs/deploy/docker, Boot 3.5).
