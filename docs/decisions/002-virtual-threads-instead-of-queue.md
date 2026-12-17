# 002: Virtual threads and a status column instead of a message queue

## Context

The webhook must verify the signature, store the event and return 200 fast. Classification and replies call an LLM and can take seconds. The original plan used Redis Streams between ingestion and processing.

## Decision

After the insert commits, the event id is submitted to an executor that starts one virtual thread per task (`AsyncConfig`). The processor moves `social_events.status` through `RECEIVED → PROCESSING → PROCESSED` (or `FAILED`).

## Trade-offs

* Fewer moving parts in phase 1: no consumer groups, acknowledgements or stream trimming.
* Work in flight is lost if the process dies. The raw event is already in Postgres with status `RECEIVED`, so a later recovery job can pick up stuck rows.
* No back-pressure. A viral post or a live broadcast can start many LLM calls at once. Rate limiting (phase 4) caps this. If it is not enough, Redis Streams can be added behind the same `EventProcessor` interface without changing the webhook API.
