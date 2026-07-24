#!/usr/bin/env bash
# Démarre l'environnement PRODUCTION
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE=".env.production"
if [[ ! -f "$ENV_FILE" ]]; then
  echo "❌ $ENV_FILE absent."
  echo "   cp .env.production.example .env.production"
  echo "   puis éditez les mots de passe et PUBLIC_HOST."
  exit 1
fi

if grep -q "CHANGER_MOI" "$ENV_FILE"; then
  echo "❌ Mot de passe par défaut détecté dans $ENV_FILE — configurez-le avant le déploiement."
  exit 1
fi

echo "▶ Environnement PRODUCTION — $ENV_FILE (port $(grep GATEWAY_PORT "$ENV_FILE" | cut -d= -f2))"
docker compose --env-file "$ENV_FILE" up -d --build
