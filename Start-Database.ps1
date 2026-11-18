$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    docker compose up -d --wait --wait-timeout 300 mssql
    if ($LASTEXITCODE -ne 0) {
        throw 'SQL Server kon niet worden gestart. Controleer of Docker Desktop draait.'
    }
    Get-Content -LiteralPath (Join-Path $PSScriptRoot 'database/init.sql') -Raw |
        docker compose exec -T mssql bash -c 'export SQLCMDPASSWORD="$MSSQL_SA_PASSWORD"; exec /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -C -b'
    if ($LASTEXITCODE -ne 0) {
        throw 'De database kon niet worden aangemaakt.'
    }
    Write-Output 'SQL Server is bereikbaar op localhost,1433. Database spotify_clone is beschikbaar.'
} finally {
    Pop-Location
}
