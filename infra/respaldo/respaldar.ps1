# Recuperabilidad (RPO <= 24 h): respaldo diario de la base de practicas en Windows.
# Programarlo con el Programador de tareas, por ejemplo a las 2:00 a. m.:
#   schtasks /Create /SC DAILY /ST 02:00 /TN "SGPP respaldo" /TR "powershell -File C:\Proyectos\gestion-de-practicas-2026-untels\infra\respaldo\respaldar.ps1"
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..\..')
$destino = 'respaldos'
New-Item -ItemType Directory -Force $destino | Out-Null
$archivo = Join-Path $destino ("sgpp_practicas-{0}.dump" -f (Get-Date -Format 'yyyyMMdd-HHmmss'))
# Se copia el respaldo desde el contenedor para no pasar binarios por la consola de PowerShell.
docker compose -f infra/docker-compose.yml exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -Fc -f /tmp/respaldo.dump sgpp_practicas'
docker compose -f infra/docker-compose.yml cp postgres:/tmp/respaldo.dump $archivo
Get-ChildItem $destino -Filter 'sgpp_practicas-*.dump' | Where-Object LastWriteTime -lt (Get-Date).AddDays(-14) | Remove-Item
Write-Host "Respaldo listo: $archivo"
