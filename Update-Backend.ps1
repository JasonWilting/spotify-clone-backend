param(
    [Parameter(Mandatory = $true)]
    [ValidatePattern('^sha256:[a-f0-9]{64}$')]
    [string]$Digest
)

$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot '.env'))) {
    throw 'Maak eerst .env aan zoals beschreven in DOCKER.md.'
}
$previousImage = $env:BACKEND_IMAGE
try {
    $env:BACKEND_IMAGE = "ghcr.io/jasonwilting/spotify-clone-backend@$Digest"
    $composeArguments = @('--project-directory', $PSScriptRoot,
        '-f', (Join-Path $PSScriptRoot 'compose.yaml'),
        '-f', (Join-Path $PSScriptRoot 'compose.release.yaml'))
    & docker compose @composeArguments pull backend
    if ($LASTEXITCODE -ne 0) { throw 'Image ophalen mislukt. Controleer Docker en eventuele GHCR-login.' }
    & docker compose @composeArguments up -d --no-build --wait --wait-timeout 240 backend
    if ($LASTEXITCODE -ne 0) { throw 'Backend starten of healthcheck mislukt. Bekijk docker compose logs backend.' }
    Write-Host "Backend gestart met $env:BACKEND_IMAGE"
} finally {
    $env:BACKEND_IMAGE = $previousImage
}
