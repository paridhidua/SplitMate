# SplitMate

Java 21 / Spring Boot 3.5 REST backend for sharing group expenses in INR. See [low-level design, schema and sequence diagrams](LLD.md) and [API guide](API.md). No frontend or external services needed.

## Run locally (PowerShell)

Use JDK 21 and Maven 3.9+ (or substitute .\mvnw.cmd for mvn). From the project directory:

```powershell
mvn test
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

The local profile creates a file-backed H2 database under data/. It uses a temporary signing key unless JWT_SECRET is set, so log in again after restarting. Do not expose this development profile publicly. Visit [Swagger UI](http://localhost:8080/swagger-ui/index.html) or [OpenAPI JSON](http://localhost:8080/v3/api-docs). Register two users and use the returned access tokens in Authorize, one at a time.

If your Maven home cache is not writable, append `"-Dmaven.repo.local=.maven-cache"` to Maven commands. This directory and local data are ignored by Git.

## PostgreSQL (default)

Create a dedicated database and role, e.g. in psql as an administrator:

```sql
CREATE ROLE splitmate LOGIN;
\password splitmate
CREATE DATABASE splitmate OWNER splitmate;
```

Supply credentials in the current terminal. The following generates a new signing key; for retained sessions supply a stable random secret from protected storage instead.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/splitmate'
$env:DB_USER = 'splitmate'
$env:DB_PASSWORD = Read-Host 'Database password' -MaskInput
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
mvn spring-boot:run
```

The example uses PowerShell 7.2+. Flyway applies migrations on startup, then Hibernate validates the schema. Never point tests at an existing application database.

## Verification

The 11-test suite passed on H2 and on an isolated PostgreSQL 18.4 instance. The Spring Boot-managed Flyway version warns that its tested PostgreSQL range ends at 17. Migration and schema validation succeeded on 18.4 in this run.

On Windows, if the editor locks target/classes during clean, run `mvn test "-Dbuild.output=target/verification"` with a fresh output name instead.

`mvn clean test` runs JUnit 5 strategy and debt tests, Mockito service checks, MockMvc with real authentication and embedded Tomcat, and database integration tests. The test profile uses in-memory H2 by default. Race tests use a barrier and independent transactions for first inserts, competing payments and stale edits. The rollback test forces an exception after reading pending expense, balance and receipt changes.

To repeat against PostgreSQL, set SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD to a **new disposable database** before running Maven in a separate shell. Tests commit rows and expect a fresh database each run.

## Boundaries

JWTs use HS256, expire after one hour and have no revocation list. Passwords use BCrypt cost 12. Serve behind HTTPS, protect signing material, restrict API docs and add abuse controls and operational monitoring before public deployment. There is no payment processing, currency conversion, or automatic retry deduplication. Check history before resending a request with an unknown outcome.
