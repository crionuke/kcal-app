# kcal-app

Everyday calorie tracker. A server-rendered web app on Java 21 and Quarkus.

kcal-app lets a person log food by day and meal and compare the calories with a daily goal. A visitor can start as a
guest with no account. After sign-in through Keycloak (OIDC), the app offers to move the guest data to the account.

## Features

- Day view with six meals (breakfast to evening snack) and navigation to the previous and next day.
- Daily calorie goal for each day: consumed and remaining kcal, and carbs/proteins/fats in grams and as a share of kcal.
- Own products: energy per 100 g, per 100 ml or as total energy, with optional brand and macros.
- Product search by title and brand (PostgreSQL full-text search with prefix match and ranking).
- Records: add a product with a quantity, add a quick record with only a title and kcal, edit, delete, or copy one
  of the 50 most recent records.
- Guest mode, and a transfer of guest records and products to the account after sign-in.
- English and Russian UI.

## Engineering highlights

- Guest identity in an HMAC-SHA256 signed, `HttpOnly`, `SameSite=Lax` cookie. One transaction moves the guest data.
- Record and product lookups filter by owner. All entities use soft delete and optimistic locking (`@Version`).
- Post/Redirect/Get forms: validation errors go back in a short-lived cookie, and Redis keeps a form draft for 1 hour.
- Full-text search: a generated `tsvector` column, a GIN index and `ts_rank` order. `BigDecimal` for all kcal math.
- Each log line has a request ID (from `X-Request-ID` or generated) and the user name. Health checks are at `/q/health`.

## Architecture

```
Browser ──HTML forms──▶ kcal-app (Quarkus REST + Qute) ──JDBC──▶ PostgreSQL 17 (Flyway)
                           │                 │
                    OIDC   ▼                 ▼
                     Keycloak 26          Redis 8 (form drafts)
```

- `kcal-app` – the application: JAX-RS page resources, services, Hibernate ORM with Panache repositories, Qute
  templates with Bootstrap 5. No SPA framework.
- `starters-schema` – shared DTOs, filters and enums.
- `products-database` – the sources of the product data.
- `docker-compose` – local stack and the Keycloak dev realm. `ansible-playbook` – production deploy.

## Stack

Java 21, Quarkus 3.28, Hibernate ORM Panache, Qute, Quarkus OIDC, Flyway, Lombok, PostgreSQL 17, Redis 8, Keycloak 26,
Bootstrap 5, Maven, Docker Compose, GitHub Actions, Ansible, Envoy.

## Run locally

```bash
# needs JDK 21 and Docker
./maven_install.sh   # build all modules and the kcal-app Docker image (tests skipped)
./docker_prod.sh     # start PostgreSQL, Redis, Keycloak and kcal-app
```

Open <http://localhost:8002/kcal> and click "Try as Guest" (the guest cookie is `Secure`: use a browser that accepts it
on `localhost` over HTTP, such as Chrome or Firefox). Keycloak is on <http://localhost:8001>. `./docker_down.sh` stops
the stack. For dev mode, run `./docker_test.sh` (no app container) and `./mvnw quarkus:dev -pl kcal-app`. More scripts
and the release and deploy steps are in [docs/operations.md](docs/operations.md).

## Release and deploy

GitHub Actions builds each push and runs the tests with PostgreSQL, Redis and Keycloak in Docker Compose. For `main`,
`release/*` and tags, it pushes the image to GHCR. An Ansible playbook deploys one Docker Compose stack to a server:
Envoy (TLS), Keycloak, PostgreSQL, Redis and kcal-app. Ansible Vault keeps the secrets.
