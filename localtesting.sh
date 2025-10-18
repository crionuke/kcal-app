#!/bin/bash
docker compose -f local-compose/compose.yaml --profile localtesting down -v
docker compose -f local-compose/compose.yaml --profile localtesting up -d
