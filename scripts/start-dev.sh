#!/usr/bin/env bash
# Démarre l'environnement DEV (local) — port 8284
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env}"
echo "▶ Environnement DEV — $ENV_FILE"
docker compose --env-file "$ENV_FILE" up -d --build
