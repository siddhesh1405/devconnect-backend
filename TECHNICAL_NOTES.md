# Technical Notes

## Selected stack

Checkpoint 1 created 2026-12-20: Spring Boot 4.2.0, java.version 17, spring-boot-starter-webmvc, Maven packaging plugin. Commands explicitly select installed JDK 17 for consistency; no global changes. Dependencies downloaded into ignored short-link-service/.maven-cache. Package build and temporary startup on 127.0.0.1:18080 succeeded; server stopped afterwards.

- Java + Spring Boot + PostgreSQL.
- Maven for builds.
- JUnit and Spring Boot Test for testing.
- Git/GitHub for version control and PR evidence.
- Exact project dependency/runtime versions not selected yet.
- Earlier Python/FastAPI proposal was superseded by explicit user choice of Java/Spring Boot.
- Target job markets: Ireland and India. Java/Spring Boot was recommended as a useful enterprise backend path, not a proven highest junior vacancy count.

## Environment observations — 2026-12-17

- Workspace: `/Users/siddheshkamble/Documents/ChatGPT/DevConnect Internship`.
- Existing `.git` directory; no project files existed before these records.
- Terminal `java -version`: Oracle Java 17.0.12, arm64.
- `mvn -version`: Maven 3.9.16 using Homebrew OpenJDK 26.0.2.1.
- `/usr/libexec/java_home -V` lists Oracle JDK 17 at `/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home`.
- Java/Maven runtime alignment remains to be done. No global configuration changed.
- PostgreSQL installation/running status not checked.
- Learner's prior Java experience not established.

## Proposed first-project API — not implemented

| Endpoint | Purpose |
| --- | --- |
| `POST /links` | Validate URL and create/reuse a short code |
| `GET /{code}` | Redirect and increment visit count |
| `GET /links/{code}/stats` | Return visit count |

These are proposed routes, not prescribed dashboard paths. We will explain and test validation, duplicate handling, status codes and redirect behaviour during implementation.

## References

- [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html) — consult again when choosing versions.
- [PostgreSQL partial indexes](https://www.postgresql.org/docs/18/indexes-partial.html) — potential way to enforce one active loan per copy.
- [PostgreSQL query-plan inspection](https://www.postgresql.org/docs/17/indexes-examine.html).
