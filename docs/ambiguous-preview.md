# Ambiguous-requirement exercise (TASK-29)

Vague request: "make links smarter."

## Interpretations considered
1. Link preview (show destination/title/status before clicking) — small, safe.
2. Destination metadata scraping (title/favicon/OG tags) — SSRF surface, slow.
3. Smart routing (geo/device-based destinations) — schema + redirect changes.
4. QR codes — explicitly out of scope in the design.

## Decision (assumption A7)
Build interpretation 1 as an owner-only `GET /api/v1/links/{id}/preview`
returning stored fields only. No outbound fetching (no SSRF), no schema change.
Reversal cost: delete one endpoint; interpretations 2/3 remain open.

## Explicitly NOT built (pinned by tests/review)
- Fetching or scraping destination URLs
- Public/anonymous preview
- Geo/device routing, QR codes
