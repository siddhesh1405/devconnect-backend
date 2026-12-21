# Short Link Service

A Java 17, Spring Boot 4.2.0 and PostgreSQL API. No account is needed to create or follow a link.

Live API: https://siddhesh-short-links-tfy7.onrender.com — use this host in the examples below for remote requests.

## Run locally

Prerequisites: JDK 17, Maven 3.9 (verified with 3.9.16), PostgreSQL 17 or Docker Compose v2, and curl.

From the repository root, set a local database password in your shell (do not commit it), then start PostgreSQL:

```sh
export DATABASE_PASSWORD='replace-with-your-local-password'
docker compose up -d --wait
cd short-link-service
mvn spring-boot:run
```

If PostgreSQL is already installed, create the `shortlinks` database and user, grant that user permission to create tables there, and provide its credentials instead. `schema.sql` creates the table if absent. For this single-table service, schema initialisation is intentionally simple; future schema changes need versioned migrations.

On macOS, if Maven selects a different JDK, first run:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"
```

Open http://localhost:8080/health. Stop Java with Ctrl+C. `docker compose stop` preserves the database volume; do not remove the volume if you want to retain links.

## Configuration

| Variable | Default | Source / requirement |
| --- | --- | --- |
| PORT | 8080 | Hosting platform or your shell; optional |
| DATABASE_URL | Built from host/port/name below | Optional complete **JDBC** URL, e.g. jdbc:postgresql://localhost:5432/shortlinks; not a postgres:// URL |
| DATABASE_HOST | localhost | PostgreSQL provider hostname; optional for local setup |
| DATABASE_PORT | 5432 | PostgreSQL provider port; optional |
| DATABASE_NAME | shortlinks | PostgreSQL database name; optional |
| DATABASE_USERNAME | shortlinks | Database user from provider or local setup |
| DATABASE_PASSWORD | empty | Database password from provider or local setup; required whenever the server requires password authentication |

The API requires reachable PostgreSQL and a user with schema/table permissions to start. An empty password default is not a production credential. Never put actual secrets in source, screenshots or README files. Provider-specific SSL requirements belong in the JDBC URL, e.g. `?sslmode=require`.

## Try the API

Create a link:

```sh
curl -i -X POST http://localhost:8080/api/v1/links \
  -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com/articles/java"}'
```

Response: `201 Created`, `Location: /api/v1/links/{code}/stats`, and:

```json
{
  "code": "generated-code",
  "url": "https://example.com/articles/java",
  "shortPath": "/r/generated-code",
  "statsPath": "/api/v1/links/generated-code/stats"
}
```

Use the actual generated code in subsequent requests:

```sh
curl -i http://localhost:8080/r/GENERATED_CODE
curl -i http://localhost:8080/api/v1/links/GENERATED_CODE/stats
```

The first response is `302` with a `Location` pointing to the original URL. Do not use `curl -L` when inspecting the redirect itself. The stats response is `200` with `code`, `url`, and numeric `visits`. After one redirect request, visits is 1. Reading stats does not increment it.

Malformed input example:

```sh
curl -i -X POST http://localhost:8080/api/v1/links \
  -H 'Content-Type: application/json' -d '{"url":"not a URL"}'
```

Returns `400` with a field-specific JSON error:

```json
{"error":"validation_failed","fields":{"url":"must be a valid HTTP or HTTPS URL"}}
```

The precise URL error text varies with which validation rule failed; all name `url`. Broken JSON or a non-object body names `body`. Unknown fields name the offending field. Invalid input is rejected before a database write.

## Endpoint reference

| Endpoint | Input | Success | Failures |
| --- | --- | --- | --- |
| POST /api/v1/links | JSON object with only a required `url` string, maximum 2048 characters; absolute HTTP(S), valid hostname, no embedded credentials | 201 and stable link representation; Location identifies stats | 400 invalid/missing body, field or unknown field; 415 unsupported media type; 503 database unavailable or allocation retries exhausted |
| GET /r/{code} | Code in path | 302, Location destination, empty body, Cache-Control: no-store; increments once per handled redirect request | 404 unknown code; 503 database failure |
| HEAD /r/{code} | Code in path | 302 and Location without a visit increment or body | 404 unknown code; 503 database failure |
| GET /api/v1/links/{code}/stats | Code in path | 200 with code, url and visits; Cache-Control: no-store | 404 unknown code; 503 database failure |
| GET /health and GET / | None | 200 with service and status | Process health only; does not probe database |

Unexpected internal failures may return a generic 500. Unmapped routes return 404; unsupported methods return 405. Default framework errors may use a different JSON shape; validation, link-not-found and database errors are handled explicitly. Responses never intentionally expose stack traces or credentials.

## Data model and correctness

`links`: identity primary key `id`, unique 12-character `code`, unique original `url`, non-negative `visits`, and `created_at` timestamp.

- **Repeat creates:** exact URL strings are deduplicated. PostgreSQL UNIQUE constraints and `INSERT ... ON CONFLICT DO NOTHING` prevent concurrent requests from creating duplicates. A losing request reads the winner's code. A rare code collision causes a bounded retry. The POST response deliberately excludes changing visit counts, so the same URL returns the same body and status even after visits. A repeat also returns 201 for a stable retry response; it does not mean another row was inserted.
- **URL identity:** no trimming, query reordering or normalisation is performed. Different strings can intentionally identify different resources. Leading/trailing spaces are invalid. Unicode domains should be submitted as ASCII/punycode; non-ASCII paths should be percent-encoded for portability.
- **Counting:** a single `UPDATE ... SET visits = visits + 1 RETURNING url` avoids lost updates. Statistics read without updating. HEAD /r/{code} inspects the redirect without incrementing. Counts reflect GET redirect requests reaching the API, not unique visitors or successful loading of the destination. A network retry, bot or preview may count again.
- **Redirect choice:** 302 does not declare the mapping permanent, unlike 301. `Cache-Control: no-store` explicitly discourages storage so later visits return to the service for counting. 302 alone does not guarantee absence of caching. The service does not fetch destination URLs.
- **Persistence:** links and counts survive API restarts because they live in PostgreSQL. Database deletion or expired hosting storage still loses them.
- **SQL safety:** all supplied values use JDBC bound parameters rather than concatenation into SQL.

## Verification

```sh
cd short-link-service
mvn verify
```

Tests start an isolated real PostgreSQL process using `embedded-postgres`, plus the application on a random HTTP port. No Docker or external database is required for tests; a compatible macOS/Linux host is needed and PostgreSQL cannot run as root. The test binary is downloaded on first use. Tests cover create/redirect/count, stable duplicate responses, invalid JSON/URLs/types/unknown fields with no stored rows, unknown-code 404s, 20 concurrent creates of one URL, and 40 concurrent visits. GitHub Actions runs the same suite.

## Deployment

See [DEPLOYMENT.md](../DEPLOYMENT.md). The Docker image runs as a non-root user and reads the platform's PORT. Never use GitHub Pages for this Java process.

## Limitations and future work

No authentication, ownership, editing, expiration, deletion, rate limiting, malicious-destination screening or custom aliases are implemented. Anyone with a code can view its destination and stats; codes are not access credentials. This is a small public demo API, not a production URL-shortening platform. Do not put private/token-bearing URLs into a public demo.

At ten times the traffic, measure database latency and pool saturation, add abuse controls, use versioned schema migrations and backup retention, and evaluate whether counter writes need batching. Keep deduplication and count updates database-enforced. Cache only where it does not compromise required counting behaviour. Known local functional test failures: none after verification; public smoke checks also passed on 21 December 2026 (see deployment document).
