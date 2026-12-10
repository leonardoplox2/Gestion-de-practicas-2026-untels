#!/usr/bin/env bash
# Recuperabilidad (RPO <= 24 h): respaldo de la base de practicas. Programarlo una vez al día (cron).
#   0 2 * * * /ruta/al/repo/infra/respaldo/respaldar.sh
set -euo pipefail
cd "$(dirname "$0")/../.."
DESTINO="${DESTINO:-respaldos}"
DIAS="${DIAS:-14}"
mkdir -p "$DESTINO"
ARCHIVO="$DESTINO/sgpp_practicas-$(date +%Y%m%d-%H%M%S).dump"
docker compose -f infra/docker-compose.yml exec -T postgres \
  sh -c 'pg_dump -U "$POSTGRES_USER" -Fc sgpp_practicas' > "$ARCHIVO"
# Se conservan los respaldos de los últimos $DIAS días.
find "$DESTINO" -name 'sgpp_practicas-*.dump' -mtime +"$DIAS" -delete
echo "Respaldo listo: $ARCHIVO ($(du -h "$ARCHIVO" | cut -f1))"
