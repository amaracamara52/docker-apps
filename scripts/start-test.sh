#!/usr/bin/env bash
# Démarre l'environnement TEST / recette — port 8284, bases *_test
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE=".env.test"
if [[ ! -f "$ENV_FILE" ]]; then
  echo "⚠  $ENV_FILE absent — copie depuis .env.test.example"
  cp .env.test.example "$ENV_FILE"
fi

echo "▶ Environnement TEST — $ENV_FILE (port $(grep GATEWAY_PORT "$ENV_FILE" | cut -d= -f2))"
docker compose --env-file "$ENV_FILE" up -d --build
