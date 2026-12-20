# Short-link service

Learning checkpoint 1: minimal Spring Boot application. No short-link endpoints or database yet.

## Prerequisites

- JDK 17 (local check: 17.0.12).
- Maven 3.9.16 installed locally.
- Spring Boot 4.2.0 specified in pom.xml.

## Run on this Mac

From this directory:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"
mvn -Dmaven.repo.local=.maven-cache spring-boot:run
```

The exports affect this terminal session only. The local Maven cache stays in this ignored project directory. First run requires downloading dependencies.

The embedded web server normally listens on port 8080. With no controller yet, requesting `/` should return 404: the server can be running without a route for that path. Stop with Ctrl+C.

## Files

- `pom.xml`: Maven build/dependency configuration.
- `src/main/java/com/siddhesh/shortlinks/ShortLinkApplication.java`: Java entry point and Spring Boot startup.
- `src/main/resources/application.properties`: application configuration.
- `.gitignore`: prevents build output, cache and local environment files being committed.
- `target/`: generated build output, created by Maven; not handwritten source.

## Current limits

This checkpoint does not implement any assignment functionality. No database or credentials are configured. Build/startup verification is tracked in the workspace progress notes.
