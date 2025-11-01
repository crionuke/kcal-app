#!/bin/bash

docker compose -f docker-compose/compose.yaml --profile localtesting down -v
docker compose -f docker-compose/compose.yaml --profile localtesting up -d
