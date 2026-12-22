# Test strategy & acceptance mapping (TASK-27, gate G4)

Layers: unit (pure logic), web-slice/full-context MockMvc (API behavior),
Testcontainers integration in CI (real PostgreSQL migrations; Redis paths are
covered by interface-level fakes locally and by CI Docker build), contract
(OpenAPI vs implemented endpoints, TASK-31), load (k6, TASK-26).

| Acceptance criterion | Test evidence |
|---|---|
| Create generated/alias, conflict 409, invalid 400 | CreateLinkTest, ValidatorsTest |
| Redirect 302/404/410, cache behavior | RedirectTest, ResilienceTest |
| List/get ownership + pagination | ListGetLinkTest |
| Edit/disable/delete take effect | UpdateDeleteLinkTest |
| Idempotent create replay/mismatch | IdempotencyTest |
| Rate limits | RateLimiterTest |
| Click recording, bot/IP privacy | AnalyticsServiceTest, StatsApiTest |
| Aggregation idempotent | AggregationServiceTest |
| Stats totals/series/tops | StatsApiTest |
| Auth 401, revocation, actuator protection | ApiKeyAuthTest |
| Error shape + trace id | ErrorHandlerTest |
| Security headers | SecurityHeadersTest |
| Metrics/prometheus | ObservabilityTest |
| Migrations on real PostgreSQL | MigrationIT (CI) |
| Code uniqueness/non-enumerability | CodeGeneratorTest (1M codes) |

Coverage: JaCoCo report in CI artifacts; line-coverage floor 50% enforced by
`jacocoTestCoverageVerification` (raise as the suite grows).
