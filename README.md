# social-to-sales-engine

Event-driven Java backend that turns Facebook and Instagram comments into replies, leads and a human-approval queue. Built for Dream Island Resort; most comments are in Hebrew.

Status: **phase 1 (infrastructure and ingestion)**. See the roadmap in [`docs/PLAN.md`](docs/PLAN.md) (Hebrew).

## What works today

```mermaid
flowchart LR
  M["Meta webhook<br/>FB Page feed / IG comments"] --> C["POST /webhooks/meta<br/>X-Hub-Signature-256 check"]
  C -- "bad signature" --> F["403"]
  C --> R{"Redis SET NX<br/>seen in 24h?"}
  R -- yes --> OK["200"]
  R -- no --> P[("Postgres social_events<br/>INSERT ... ON CONFLICT DO NOTHING")]
  P --> OK
  P -- "new row" --> V["Virtual thread<br/>EventProcessor"]
```

* `GET /webhooks/meta` answers Meta's subscription handshake (`hub.verify_token` → `hub.challenge`).
* `POST /webhooks/meta` verifies the HMAC-SHA256 signature in constant time before anything else, stores each new comment once, returns 200, and processes it asynchronously.
* Duplicates are stopped twice: a Redis key with a TTL, then a `UNIQUE` constraint in Postgres ([ADR 001](docs/decisions/001-two-layer-idempotency.md)).
* Processing runs on virtual threads with a status column instead of a queue ([ADR 002](docs/decisions/002-virtual-threads-instead-of-queue.md)). In phase 1 the processor only marks events `PROCESSED`; the agents arrive in phase 3.

## Stack

Java 21, Spring Boot 4.2, PostgreSQL 17 (pgvector image), Flyway, Redis 7, JUnit 5 and Testcontainers. Spring AI and Claude join in phase 2–3.

## Run locally

```bash
cp .env.example .env          # fill in the placeholders; .env is git-ignored
docker compose up -d postgres redis
set -a; . ./.env; set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Or everything in containers: `docker compose up --build`.

Send a signed test comment:

```bash
BODY=src/test/resources/fixtures/instagram-comment.json
SIG="sha256=$(openssl dgst -sha256 -hmac "$META_APP_SECRET" < $BODY | awk '{print $2}')"
curl -i -H "X-Hub-Signature-256: $SIG" -H 'Content-Type: application/json' \
     --data-binary @$BODY localhost:8080/webhooks/meta
```

## Configuration

All secrets come from environment variables. Nothing secret is committed.

| Variable | Purpose |
|---|---|
| `META_APP_SECRET` | Meta app secret, used to verify `X-Hub-Signature-256` |
| `META_VERIFY_TOKEN` | Token you enter in the Meta Webhooks settings |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Postgres connection |
| `REDIS_HOST`, `REDIS_PORT` | Redis connection |

## Tests

```bash
./mvnw verify    # unit tests + Testcontainers integration tests (needs Docker)
./mvnw test      # unit tests only
```

No paid API is called in tests. Fixtures use invented names and Hebrew comment text.

## Architecture decisions

* [001: Two-layer idempotency](docs/decisions/001-two-layer-idempotency.md)
* [002: Virtual threads instead of a message queue](docs/decisions/002-virtual-threads-instead-of-queue.md)
