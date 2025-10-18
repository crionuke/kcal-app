#!/bin/bash
docker compose -f local-compose/compose.yaml --profile standalone down -v
docker compose -f local-compose/compose.yaml --profile standalone up -d
