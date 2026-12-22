# Brownfield exercise: bulk import (TASK-28)

## Exploration (before touching code)
- Create flow: `LinkController.create` -> rate limit -> `LinkService.createIdempotent`
  -> `LinkService.create` (validation, code allocation, cache write-through).
- Contracts that must not change: POST /api/v1/links request/response, error shape,
  auth, rate-limit semantics for single create.
- Reuse point: `LinkService.create(owner, request)` already encapsulates validation,
  alias conflict, and caching; import must call it per row, not duplicate logic.

## Impact analysis
- New endpoint only: `POST /api/v1/links/import` (1..100 rows).
- No schema change, no existing endpoint behavior change.
- Transactionality: per-row (each create is its own transaction via the service),
  so partial success is reported per row instead of rolling back the batch.
- Regression risk: route ordering vs `GET /{id}` (POST /import is distinct),
  auth filter already covers /api/v1/**.

## Validation
- New `ImportLinkTest`: mixed valid/invalid rows, batch size limits.
- Entire pre-existing suite re-run unchanged: green = no regression.
