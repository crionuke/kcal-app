# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a multi-module Maven project for starters.app, containing multiple applications built with Quarkus 3.28.4 and
Java 21. The project uses Lombok for reducing boilerplate code.

### Modules

- **core-service**: REST API backend service providing core functionality for user management. Manages Guest entities (user profiles for both anonymous and authenticated users), uses Flyway for database migrations, Panache for ORM, and OIDC-secured endpoints with role-based access control (`starters_app` role required)
- **kcal-app**: A calorie tracking application with web UI (Qute templates), OIDC authentication via Keycloak, and REST client integration with core-service
- **starters-schema**: Shared schema/models module used by applications, defining DTOs and API interfaces

## Development Commands

### Building the Project

```bash
# Build all modules
./mvnw clean install

# Build specific module
./mvnw clean install -pl kcal-app

# Build in native mode (GraalVM required)
./mvnw clean install -Pnative
```

### Running Applications

```bash
# Run kcal-app in dev mode
./mvnw quarkus:dev -pl kcal-app

# Run with specific profile
./mvnw quarkus:dev -pl kcal-app -Dquarkus.profile=dev
```

### Testing

```bash
# Run all tests
./mvnw test

# Run tests for specific module
./mvnw test -pl kcal-app

# Run integration tests
./mvnw verify
```

## Local Development Environment

The project uses Docker Compose for local infrastructure. Two profiles are available:

### Localtesting Profile

Starts all infrastructure services (PostgreSQL, Redis, Keycloak) for running applications locally:

```bash
./localtesting.sh
```

This runs:

- PostgreSQL on port 5432 (user: starters, db: starters)
- Redis on port 6379
- Keycloak on port 8001 (admin/admin)

### Standalone Profile

Similar to localtesting but for standalone deployments:

```bash
./standalone.sh
```

### Database Access

Connect to PostgreSQL:

```bash
./psql.sh
```

### Stopping Services

```bash
docker compose -f local-compose/compose.yaml --profile localtesting down -v
```

## Architecture Notes

### Authentication & Authorization

The application supports two authentication modes:

#### OIDC Authentication (Default)
- OIDC authentication via Keycloak
- Keycloak realm configuration in `local-compose/starters-realm.json`
- Role-based access using `realm_access/roles` claim path
- Protected paths require authentication (e.g., `/kcal/*`)
- Management endpoints (`/q/*`) are publicly accessible

#### Anonymous Authentication (Optional)
- Cookie-based anonymous sessions for unauthenticated users
- HMAC-SHA256 signed cookies to prevent tampering
- Anonymous users get unique UUID-based identifiers
- When enabled, OIDC authentication takes precedence if present
- Configuration via environment variables:
  - `ANONYMOUS_AUTH_ENABLED` - enable/disable anonymous auth (default: false)
  - `ANONYMOUS_COOKIE_NAME` - cookie name (default: anon-session)
  - `ANONYMOUS_COOKIE_MAX_AGE` - cookie lifetime in seconds (default: 2592000 = 30 days)
  - `ANONYMOUS_COOKIE_SECRET` - secret for HMAC signing (required when enabled)
- Implementation in `app.starters.kcal.security` package:
  - `AnonymousAuthenticationMechanism` - custom HTTP authentication mechanism
  - `CookieSignatureService` - HMAC-SHA256 cookie signing/verification
  - `AnonymousAuthConfig` - configuration properties

### Database Setup

PostgreSQL initialization creates separate schemas and users per application:

- Keycloak: schema `keycloak`, user `keycloak`
- kcal-app: schema `kcal`, user `kcal`

Each user's `search_path` is set to their respective schema.

### Configuration Management

Quarkus applications use profile-based configuration:

- `application.yaml` - base configuration with environment variable placeholders
- `application-dev.yaml` - local development overrides
- `application-test.yaml` - test configuration

Key environment variables for kcal-app:

- `AUTH_SERVER_URL`, `AUTH_REALM`, `AUTH_CLIENT_ID`, `AUTH_CLIENT_SECRET` - OIDC configuration
- `OMG_SERVICE_URL` - external service URL
- `LOG_LEVEL` - logging level (default: INFO)

### Module Dependencies

- kcal-app depends on starters-schema
- All modules inherit from apps-parent POM
- Shared dependencies (Lombok, Quarkus core) are managed in parent POM

### Build Artifacts

The project uses:

- Jandex Maven plugin for CDI bean indexing
- Quarkus Maven plugin for code generation and builds
- Docker image building via `quarkus-container-image-docker`
- Container images are tagged as `starters/kcal-app`

## Technology Stack

- Java 21
- Quarkus 3.28.4
- Lombok 1.18.38
- REST with Jackson
- Qute templating engine
- PostgreSQL 17.6
- Redis 8.2
- Keycloak 26.2

## Java Coding Best Practices

### Code Style

1. **No Comments in Code**
   - Remove all code comments
   - Code should be self-explanatory through clear naming and structure
   - Documentation should be external (in this CLAUDE.md file)

2. **Configuration Values**
   - Never set default values using `@WithDefault` in configuration interfaces
   - All configuration values must be explicitly set in YAML files (application.yaml, application-dev.yaml, application-test.yaml)
   - Use environment variable placeholders in application.yaml with defaults if needed
   - Dev and test profiles should have concrete values, not rely on annotations

3. **Logging**
   - Use Lombok's `@Slf4j` annotation for logger injection (not manual Logger.getLogger())
   - Use `log.info()` for important events (user authentication, system state changes)
   - Use `log.warn()` for warnings (invalid signatures, failed operations)
   - Use `log.debug()` for detailed debugging information
   - Use SLF4J parameterized logging: `log.info("Message: {}", value)` instead of string concatenation

4. **Variable Declaration**
   - Use `final var` pattern for all local variables
   - Example: `final var userId = getUserId();`
   - This makes code more concise while maintaining immutability

5. **Framework APIs**
   - Always prefer framework-provided APIs over manual implementation
   - Use Vert.x `context.request().getCookie(name)` instead of manual cookie header parsing
   - Leverage built-in utilities for common operations

6. **YAML Configuration**
   - Proper indentation (2 spaces per level)
   - No trailing colons in environment variable placeholders
   - Correct: `secret: ${ANONYMOUS_COOKIE_SECRET}`
   - Incorrect: `secret: ${ANONYMOUS_COOKIE_SECRET:}`
