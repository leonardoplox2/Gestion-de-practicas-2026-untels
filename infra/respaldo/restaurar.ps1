# Recuperabilidad (RTO <= 4 h): restaura un respaldo.  .\infra\respaldo\restaurar.ps1 respaldos\sgpp_practicas-....dump
param([Parameter(Mandatory)] [string] $Archivo)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..\..')
$inicio = Get-Date
docker compose -f infra/docker-compose.yml stop practicas
docker compose -f infra/docker-compose.yml cp $Archivo postgres:/tmp/restaurar.dump
docker compose -f infra/docker-compose.yml exec -T postgres sh -c 'pg_restore -U "$POSTGRES_USER" -d sgpp_practicas --clean --if-exists --no-owner /tmp/restaurar.dump'
docker compose -f infra/docker-compose.yml start practicas
Write-Host ("Restaurado en {0:N0} s. Espera unos 30 s a que practicas arranque." -f ((Get-Date) - $inicio).TotalSeconds)
