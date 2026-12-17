# 001: Two-layer idempotency for webhook events

## Context

Meta may deliver the same webhook notification more than once, and asks endpoints to handle duplicates. Duplicates are common on sponsored posts. A duplicate that slips through would create a second reply or a second lead.

## Decision

Every comment is keyed by its Meta comment id (`external_event_id`).

1. **Redis:** `SET idem:meta:<id> 1 NX EX <ttl>` (TTL 24h by default, `ingestion.idempotency-ttl`). If the key exists, the event is skipped without touching Postgres.
2. **Postgres:** `social_events.external_event_id` is `UNIQUE`, and the insert is `INSERT ... ON CONFLICT DO NOTHING RETURNING id`. Only a returned id is sent on for processing.

If Redis is down, the guard lets the event through and logs a warning. The database constraint still guarantees one row.

## Trade-offs

* Redis alone is not enough: two concurrent deliveries can both pass a check-then-set race on different instances, and keys expire. Postgres alone works, but every duplicate costs a write attempt on the request path, which matters during live broadcasts and viral posts.
* The Redis key is set before the insert. If the insert then fails, a redelivery within the TTL is skipped. This is acceptable because the webhook returns an error in that case, and the polling fallback (planned) re-reads recent comments.
* The comment id, not the webhook entry id, is the key, because one delivery can carry several comments.
