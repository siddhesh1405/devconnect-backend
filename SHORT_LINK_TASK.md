# Short-link service — learning and implementation plan

Started planning: 2026-12-20. Stack: Java, Spring Boot, PostgreSQL.

## Working agreement

Explain each small step before implementation. Learner writes or walks through each part and observes its behaviour; do not generate the entire finished assignment at once. Keep evidence of actual execution separate from proposed behaviour.

## Step 1: understand the data and request flow

Each link needs an ID, original URL, unique short code and visit count. Exact schema and code-generation method remain to be designed.

Proposed API (not implemented):

| Request | Behaviour |
| --- | --- |
| POST /api/v1/links | Validate URL, create link or reuse existing link |
| GET /r/{code} | Look up code, atomically increment visits, redirect |
| GET /api/v1/links/{code}/stats | Return visit count without incrementing it |

Short URLs may use /r/{code} independently of the versioned management API. These paths are design suggestions, not program requirements.

Proposed decisions to explain before coding:

- Start counts at zero. Count successful redirect requests reaching the service, not unique humans or proof the destination loaded.
- Prefer 302 with explicit cache policy for the counting requirement; explain cache implications before finalising.
- Repeated identical URL returns the existing code; database uniqueness must protect against concurrent duplicates. URL normalisation policy remains to be chosen.
- Validate required string URL, allowed http/https scheme, hostname and chosen length bound before storage. Do not fetch the destination merely to validate syntax.
- Unknown codes return 404; invalid input returns field-specific 400.

## Build checkpoints

- [ ] Explain the three actions and stored data.
- [ ] Align project JDK and Maven; choose supported Spring Boot version.
- [ ] Create minimal project and start server; explain generated files.
- [ ] Implement a small endpoint and observe request/response.
- [ ] Add PostgreSQL schema and persistence.
- [ ] Create links with validation and duplicate handling.
- [ ] Follow links with deliberate redirect/cache behaviour and safe increments.
- [ ] Read statistics and handle unknown codes.
- [ ] Test malformed JSON/URLs, repeat creates, redirects and counts, including relevant concurrency behaviour.
- [ ] Write README, verify clean setup and prepare review evidence.

## Status

Planning only. No project code, database, test result, public repository or task submission yet.
