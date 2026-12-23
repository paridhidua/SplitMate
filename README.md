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


## Boundaries

JWTs use HS256, expire after one hour and have no revocation list. Passwords use BCrypt cost 12. Serve behind HTTPS, protect signing material, restrict API docs and add abuse controls and operational monitoring before public deployment. There is no payment processing, currency conversion, or automatic retry deduplication. Check history before resending a request with an unknown outcome.
