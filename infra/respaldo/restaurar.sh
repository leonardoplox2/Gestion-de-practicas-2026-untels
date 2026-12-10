#!/usr/bin/env bash
# Recuperabilidad (RTO <= 4 h): restaura un respaldo sobre la base de practicas.
#   infra/respaldo/restaurar.sh respaldos/sgpp_practicas-20261210-020000.dump
set -euo pipefail
cd "$(dirname "$0")/../.."
ARCHIVO="${1:?Indica el archivo .dump}"
inicio=$(date +%s)
docker compose -f infra/docker-compose.yml stop practicas
docker compose -f infra/docker-compose.yml exec -T postgres \
  sh -c 'pg_restore -U "$POSTGRES_USER" -d sgpp_practicas --clean --if-exists --no-owner' < "$ARCHIVO"
docker compose -f infra/docker-compose.yml start practicas
echo "Restaurado en $(( $(date +%s) - inicio )) s. Espera unos 30 s a que practicas arranque."
