#!/bin/bash

docker compose -f docker-compose/compose.yaml --profile test down -v
docker compose -f docker-compose/compose.yaml --profile prod down -v
