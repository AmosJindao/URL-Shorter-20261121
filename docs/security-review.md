# Security review (TASK-23)

Threat model source: `docs/design/html/security-reliability.html`.

| Threat | Control | Evidence |
|---|---|---|
| Open redirect to dangerous schemes | http/https allowlist, credentials in URL rejected | `ValidatorsTest` |
| Code enumeration | Feistel-scrambled codes; 404-probe rate limit per IP | `CodeGeneratorTest`, `RateLimiterTest` |
| Creation abuse / spam | API key required; per-key create rate limit, fail-closed | `ApiKeyAuthTest`, `RateLimiterTest` |
| API key leakage from DB | SHA-256 hashes only; prefix for display; raw key never logged | `ApiKeyService`, grep check below |
| Cross-owner data access | owner-scoped queries; cross-owner = 404 | `ListGetLinkTest` |
| Click privacy | salted IP hash, referrer host only, UA truncated | `AnalyticsServiceTest` |
| XSS / framing via API responses | CSP `default-src 'none'`, X-Frame-Options DENY, nosniff | `SecurityHeadersTest` |
| Actuator exposure | health public; metrics/prometheus require API key | `ApiKeyAuthTest` |
| SQL injection | JPA parameterized queries only; native query is a fixed sequence call | code review |
| Secrets in repo | env vars only; `.env` gitignored; placeholders in examples | grep check below |

Checks run at review time:

```bash
grep -rn "test-bootstrap" apps/backend/src/main/   # must be empty
grep -rniE "password\s*=\s*[^$]" apps/backend/src/main/resources/ docs/deploy/docker/compose.yaml
```

Accepted risks (recorded, not hidden): no anonymous-tier abuse ML; bot filter is
UA-based only; API keys are bearer secrets without rotation UI (revocation exists);
SSRF via destination is out of scope because the server never fetches destinations.
