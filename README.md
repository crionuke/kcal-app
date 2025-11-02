# Implementation of starters.app

## Applications

- core-service - core logic that supports the apps 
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

`## Deployment (available in ./ansible-playbook)`

- `./connect.sh` - connects to the server via SSH
- `./init.sh` - initializes the server from scratch
- `./deploy.sh` - deploys or redeploys the Docker Compose project
- `./reset.sh` - fully resets Docker Compose containers on the server (including volumes)  