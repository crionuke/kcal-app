# Implementation of starters.app

## Applications

- kcal-app - everyday calorie tracker

## How to run it locally?

- `./maven_install.sh`
- `./docker_prod.sh`

Wait a moment for the services to start, then open:

- [http://localhost:8003/kcal](http://localhost:8003/kcal)

## Scripts

- `./maven_install.sh` - builds project artifacts using Maven
- `./docker_test.sh` - starts the test environment using Docker Compose
- `./docker_prod.sh` - starts the production-like environment using Docker Compose
- `./docker_down.sh` - stops and removes the local environment
- `./psql_core.sh` - instantly opens a psql session as the **core** user
- `./psql_kcal.sh` - instantly opens a psql session as the **kcal** user

## Release

- `mvn versions:set -DremoveSnapshot versions:commit` - to remove -SNAPSHOT from a Maven project version
- `mvn versions:set -DnextSnapshot=true versions:commit` - to set the next snapshot version automatically 
- `mvn versions:set -DnewVersion=1.1.0-SNAPSHOT versions:commit` - to set specific snapshot version

## Deployment (available in ./ansible-playbook)

- `./connect.sh` - connects to the server via SSH
- `./init.sh` - initializes the server from scratch
- `./deploy.sh` - deploys or redeploys the Docker Compose project
- `./reset.sh` - fully resets Docker Compose containers on the server (including volumes)

## Setup Keycloak Realm

- Manage realms -> Create realm, name=starters
- Clients -> Create client, `Client Id`=kcal-fit, `Name`=KCAL.FIT
    - `Client authentication`=On, `Standard Flow`=Enabled Service accounts roles=Enabled
    - `Valid redirect URIs`=https://kcal.fit/*