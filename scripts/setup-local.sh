#!/usr/bin/env bash
# Crée et démarre l'environnement LOCAL complet
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env}"
TEMPLATE="${2:-.env.local.example}"

echo "══════════════════════════════════════════"
echo "  Setup environnement LOCAL — Plateforme Douanes"
echo "══════════════════════════════════════════"

if [[ ! -f "$ENV_FILE" ]]; then
  if [[ -f "$TEMPLATE" ]]; then
    cp "$TEMPLATE" "$ENV_FILE"
    echo "✓ $ENV_FILE créé depuis $TEMPLATE"
  else
    cp .env.dev.example "$ENV_FILE" 2>/dev/null || cp .env.example "$ENV_FILE"
    echo "✓ $ENV_FILE créé"
  fi
fi

"$ROOT/scripts/stop-all-dev.sh" 8284 2>/dev/null || true

"$ROOT/scripts/init-dev.sh" "$ENV_FILE"

echo
echo "▶ Build et démarrage Docker..."
"$ROOT/scripts/start-dev.sh" --replace "$ENV_FILE"

echo
echo "══════════════════════════════════════════"
echo "  Environnement LOCAL prêt"
echo "══════════════════════════════════════════"
echo "  Portail  : http://localhost:8284"
echo "  SYREV    : http://localhost:8284/syrev/"
echo "  Keycloak : http://localhost:8284/admin"
echo "  Login    : admin / admin"
echo "  Realm    : douanes"
echo "  Arrêt    : ./scripts/stop-dev.sh"
echo "══════════════════════════════════════════"
