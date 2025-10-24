# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a multi-module Maven project for starters.app, containing multiple applications built with Quarkus and Java 21.
The project uses Lombok for reducing boilerplate code.

### Technology Stack

- Java 21
- Quarkus 3.28.4
- Lombok 1.18.38
- REST with Jackson
- Qute templating engine
- PostgreSQL 17.6
- Redis 8.2
- Keycloak 26.2

### Modules

- **core-service**: Backend service providing core functionality. Manages Guest entities for anonymous users, uses
  Flyway for database migrations, Panache for ORM, and OIDC-secured endpoints with role-based access control (
  `starters_app` role required)
- **kcal-app**: A calorie tracking application with web UI (Qute templates), OIDC authentication via Keycloak, and REST
  client integration with core-service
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

Starts all dependent infrastructure services (PostgreSQL, Redis, Keycloak) for running applications locally:

```bash
./localtesting.sh
```

This runs:

- PostgreSQL on port 5432 (user: starters, db: starters)
- Redis on port 6379
- Keycloak on port 8001 (admin/admin)

### Standalone Profile

Similar to localtesting but it starts all starters.app applications together with all dependent services:

```bash
./standalone.sh
```

### Database Access

Connect to PostgreSQL:

```bash
./psql_core.sh
./psql_kcal.sh
```

### Stopping Services

```bash
docker compose -f local-compose/compose.yaml --profile localtesting down -v
docker compose -f local-compose/compose.yaml --profile standalone down -v
```

## Architecture Notes

### Configuration Management

Quarkus applications use profile-based configuration:

- `application.yaml` - base configuration with environment variable placeholders
- `application-dev.yaml` - local development overrides
- `application-test.yaml` - test configuration

### Module Dependencies

- Module kcal-app depends on starters-schema
- All modules inherit from apps-parent POM
- Shared dependencies (Lombok, Quarkus core) are managed in parent POM

### Database Migrations

The project uses Flyway for database schema migrations:

- Migration files are located in `src/main/resources/db/migration/`
- **IMPORTANT**: Unless explicitly asked to create a new migration file, always update the latest existing migration file
- Only create a new migration file when specifically requested or when the latest migration has already been applied to production
- Migration files follow the naming pattern: `V{version}__{description}.sql`
- During development, it's preferred to iterate on the latest migration rather than creating many small migrations

### Authentication & Authorization

The application supports two authentication modes:

#### OIDC Authentication (Default)

- OIDC authentication via Keycloak
- Keycloak realm configuration in `local-compose/starters-realm.json`
- Role-based access using `realm_access/roles` claim path
- Protected paths require authentication (e.g., `/kcal/*`)
- Management endpoints (`/q/*`) are publicly accessible

#### Anonymous Authentication (Optional)

- Cookie-based anonymous sessions for guest users
- HMAC-SHA256 signed cookies to prevent tampering
- Anonymous users get unique UUID-based identifiers
- When enabled, OIDC authentication takes precedence if present

## Implementation Guides

### Adding a New Entity to the Project

Use the following classes as examples of what needs to be done to add a new entity.

- [NewProduct.java](starters-schema/src/main/java/app/starters/schema/kcal/product/NewProduct.java)
- [ProductDto.java](starters-schema/src/main/java/app/starters/schema/kcal/product/ProductDto.java)
- [Product.java](kcal-app/src/main/java/app/starters/kcal/product/Product.java)
- [ProductNotFound.java](kcal-app/src/main/java/app/starters/kcal/product/ProductNotFound.java)
- [ProductParamConverter.java](kcal-app/src/main/java/app/starters/kcal/product/ProductParamConverter.java)
- [ProductRepository.java](kcal-app/src/main/java/app/starters/kcal/product/ProductRepository.java)
- [ProductService.java](kcal-app/src/main/java/app/starters/kcal/product/ProductService.java)

### Implement entity filter mechanism

Use the following classes as examples of what needs to be done to add an entity filter.

- [ProductFilter.java](starters-schema/src/main/java/app/starters/schema/kcal/product/ProductFilter.java)
- [ProductSortBy.java](starters-schema/src/main/java/app/starters/schema/kcal/product/ProductSortBy.java)
- [ProductAuthorizationFilter.java](kcal-app/src/main/java/app/starters/kcal/product/ProductAuthorizationFilter.java)
- [ProductFilterRepository.java](kcal-app/src/main/java/app/starters/kcal/product/ProductFilterRepository.java)

### Adding a New Plain Page

Use the following classes as examples of what needs to be done to add a new page.

- [MainPage.java](kcal-app/src/main/java/app/starters/kcal/page/mainPage/MainPage.java)
- [MainPageData.java](kcal-app/src/main/java/app/starters/kcal/page/mainPage/MainPageData.java)
- [mainPage.html](kcal-app/src/main/resources/templates/MainPage/mainPage.html)

### Adding a New Form-Based Page

Use the following classes as examples of what needs to be done to add a new page.

- [NewProductData.java](kcal-app/src/main/java/app/starters/kcal/page/newProduct/NewProductData.java)
- [NewProductForm.java](kcal-app/src/main/java/app/starters/kcal/page/newProduct/NewProductForm.java)
- [NewProductPage.java](kcal-app/src/main/java/app/starters/kcal/page/newProduct/NewProductPage.java)
- [newProduct.html](kcal-app/src/main/resources/templates/NewProductPage/newProduct.html)

## Java Coding Best Practices

### Code Style

1. **No Comments in Code**
   - Remove all code comments
   - Code should be self-explanatory through clear naming and structure
   - Documentation should be external (in this CLAUDE.md file)

2. **Configuration Values**
   - Never set default values using `@WithDefault` in configuration interfaces
   - All configuration values must be explicitly set in YAML files (application.yaml, application-dev.yaml,
     application-test.yaml)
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
   - Leverage built-in utilities for common operations

6. **YAML Configuration**
   - Proper indentation (2 spaces per level)
   - No trailing colons in environment variable placeholders
