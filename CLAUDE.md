# Social-to-Sales Engine — Dream Island Resort

Event-driven Java backend that turns Facebook/Instagram comments into replies, leads and a human-approval queue. Full architecture plan: `docs/PLAN.md` (Hebrew). Read it before starting a new phase.

## Stack

* Java 21+, Spring Boot 4.x, Spring AI (Anthropic chat model, PgVectorStore)
* PostgreSQL + pgvector, Flyway, Redis
* Embeddings: Voyage AI (Anthropic has no embeddings model)
* Tests: JUnit 5, Mockito, Testcontainers
* Build: Maven. Local run: `docker compose up`
* Before adding a dependency, check the current stable version (start.spring.io / Maven Central). Do not guess versions.

## Commands

* Build + tests: `./mvnw verify`
* Unit tests only: `./mvnw test`
* Local infra: `docker compose up -d postgres redis`
* Run app (dev profile): `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`

## Package layout

`com.dreamisland.socialsales` → config, controller, dto, entity, repository, service, agent, tool, client, security, exception. DTOs are Java records. Controllers stay thin; logic lives in services.

## Hard rules

1. No secrets in git. Meta App Secret, verify token, Anthropic/Voyage keys come from env vars only. Keep `.env` in `.gitignore`; maintain `.env.example` with placeholder values.
2. No real resort business data in this repo. Prices, packages, brand-voice docs and customer comments are loaded at runtime. The repo ships only fake sample data under `src/main/resources/sample-data/`.
3. No real customer PII in code, tests, fixtures or logs. Use invented names and handles.
4. The LLM never invents prices or availability. They come only from `@Tool` methods backed by the service layer.
5. Nothing is posted to Meta without passing the Policy Engine. COMPLAINT, `containsPii`, or confidence below the configured threshold → `approval_queue`, never auto-send.
6. Webhook endpoint: verify `X-Hub-Signature-256` (constant-time compare) before anything else, return 200 fast, process async.
7. Idempotency is two-layer: Redis key with TTL + UNIQUE `external_event_id` in Postgres.
8. In tests and CI, the LLM and embeddings are mocked. No paid API calls in `./mvnw verify`.
9. Do not send `temperature` / `top_p` / `top_k` to the Claude Messages API (current API version rejects them).
10. Comments are mostly Hebrew. Every prompt, classifier test and RAG test must include Hebrew examples.

## Workflow

* One phase from `docs/PLAN.md` section 8 at a time. Start each phase in plan mode and propose the plan before editing.
* Work on a branch `phase-N-short-name`, open a PR, keep commits small with clear messages.
* A phase is done only when its Definition of Done from the plan passes and `./mvnw verify` is green.
* Update `README.md` when behavior, setup or architecture changes.
* Record each non-obvious architecture decision in `docs/decisions/NNN-title.md` (short ADR: context, decision, trade-offs). These feed the README and interviews.

## Evaluation

`src/test/resources/eval/comments.jsonl` holds labeled Hebrew/English comments (text, expected intent, expected route). `EvalRunner` reports router accuracy and routing correctness against the real model; it runs manually, not in CI.
