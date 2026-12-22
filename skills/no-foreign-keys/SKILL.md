---
name: no-foreign-keys
description: Database schema rule for this project — tables must not declare foreign-key constraints. Use when creating or reviewing migrations, entities, or table designs; relationships are plain ID columns with indexes, and referential integrity is enforced in application code.
---

# No Foreign Keys

## Rule

Tables in this project must **not** declare foreign-key constraints:

- No `REFERENCES other_table(id)` column clauses.
- No `FOREIGN KEY (...) REFERENCES ...` table constraints.
- No JPA relationship mappings that generate them (`@ManyToOne`, `@OneToMany`,
  `@OneToOne`, `@ManyToMany`, `@JoinColumn`). Entities hold plain ID fields
  (e.g. `UUID ownerKeyId`, `UUID linkId`).

## Why

- Decouples tables so services/modules can evolve, shard, or split later
  without cross-table constraint coupling.
- Avoids lock contention and delete-ordering problems on hot tables
  (e.g. append-only `click_events`).
- Migrations stay simple and reversible; backfills and bulk imports are not
  blocked by constraint checks.

## What to do instead

1. **Plain ID columns**: keep the referencing column with the same type as the
   referenced primary key (`UUID`), `NOT NULL` where the relationship is
   required.
2. **Index every referencing column** used for lookups or joins
   (e.g. `links(owner_key_id, created_at)`, `click_events(link_id, occurred_at)`).
   Without an FK, PostgreSQL creates no index automatically.
3. **Enforce integrity in application code**:
   - Validate the referenced row exists before insert where it matters
     (e.g. owner key comes from authenticated principal, link lookup before
     recording stats).
   - Handle orphans explicitly: queries must tolerate a missing parent
     (return 404/410 or skip), never assume the join always matches.
   - Deletion is soft-delete or application-ordered; there is no
     `ON DELETE CASCADE` to rely on.
4. **Uniqueness/identity still in DB**: primary keys, unique constraints,
   check constraints, and NOT NULL are still required — only foreign keys
   are banned.

## Review checklist

- [ ] `grep -rniE 'references|foreign key' apps/backend/src/main/resources/db/migration/`
      returns nothing.
- [ ] `grep -rn 'ManyToOne\|OneToMany\|OneToOne\|ManyToMany\|JoinColumn' apps/backend/src/main/java`
      returns nothing.
- [ ] Every `*_id` column has an index covering its main lookup pattern.
- [ ] Service code validates existence / handles missing parents.
- [ ] Tests cover the orphan case where relevant (unknown owner/link → 404).

## Example

```sql
-- WRONG
CREATE TABLE links (
    id           UUID PRIMARY KEY,
    owner_key_id UUID NOT NULL REFERENCES api_keys(id)
);

-- RIGHT
CREATE TABLE links (
    id           UUID PRIMARY KEY,
    owner_key_id UUID NOT NULL
);
CREATE INDEX idx_links_owner_created ON links (owner_key_id, created_at DESC, id DESC);
```
