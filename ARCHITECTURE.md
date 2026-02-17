# Architecture & Design Decisions

## Overview

This is a single Spring Boot app that can run as either a CLI or a REST API. CLI and API share business logic and models.
Separation of concerns was achieved through package structure instead of models to keep things simple.
## Key Design Decisions

### Rate Limiting

**Decision:** Requests to Analytics are spaced out using a calculated delay and Thread.sleep. The delay comes from application properties (permits + period), so it can be tweaked without changing code.

**Known Limitation:** the limiter only runs on successful enrichments. If several enrichments fail, the next successful ones can bunch up slightly. In a real production system, we’d track actual request timestamps instead.

### Error Handling

**Decision:** Retries are handled with Resilience4j, but only for the Enrichment Service. It retries three times with backoff because that service is known to be flaky.

**Rationale:** Analytics errors aren’t retried, as they’re usually rate limit responses and need a cool-down, not an immediate retry.

**Known Limitation:** Currently retries are attempted on all exceptions including 400 Bad Request, which is a data quality issue. In production, retry logic would be configured to only trigger on 5xx responses.

### Data Quality

**Decision:** Records with malformed or misspelled categories are rejected by the Enrichment Service and logged as failures. I made no attempt to correct or guess the intended value.

**Rationale:** The CSV data contains intentional inconsistencies (such as "phising", "valida_accounts", "explaoit-public facing"). Correcting these would be making assumptions about the data. Failures are instead logged with the HTTP status code for visibility.

### No Batching

**Decision:** Records are processed one at a time.

**Rationale:** It’s easier to read, easier to debug, and avoids burst traffic. Earlier batching attempts caused too many 429 errors, so removed it to keep things simple.

## Assumptions

1. Rate limits are strict with no grace period (20 requests per 10-second window). I halved these numbers to be sure.
2. CSV format is always semicolon or comma-delimited with a header row
3. Category values require normalisation to match the Enrichment API enum (spaces, hyphens, underscores removed)
4. Bad data such as mispelled categories are the responsibility of the data source, not this application.
5. Runs as single instance & synchronous processing is acceptable for this use case.

## Given more time

- More robust approach to rate limiting & retry - still too many 429 responses.
- Retry only on 5xx responses from Enrichment Service
- Async processing improved throughput
- Database persistence to track processing status and enable resume on failure
- Circuit breakers to prevent cascading failures
- Better testing