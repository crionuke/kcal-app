# Operations

## Scripts

- `./maven_install.sh` - builds the project artifacts and the kcal-app Docker image with Maven
- `./docker_test.sh` - starts the test environment (PostgreSQL, Redis, Keycloak) with Docker Compose
- `./docker_prod.sh` - starts the production-like environment (test environment and kcal-app) with Docker Compose
- `./docker_down.sh` - stops and removes the local environment, with its volumes
- `./psql_kcal.sh` - opens a psql session as the **kcal** user
- `cd docker-compose && ./export_realm.sh` - exports the `starters` realm from the local Keycloak to
  `docker-compose/starters-realm.json`, which the local stack imports

## Release

- `mvn versions:set -DremoveSnapshot versions:commit` - removes `-SNAPSHOT` from the Maven project version
- `mvn versions:set -DnextSnapshot=true versions:commit` - sets the next snapshot version
- `mvn versions:set -DnewVersion=1.1.0-SNAPSHOT versions:commit` - sets a specific snapshot version

## Keycloak realm

The local stack imports the realm `starters` (client `kcal-app`) from `docker-compose/starters-realm.json`.
