param([switch]$InfrastructureOnly)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    if (-not (Test-Path '.env')) { Copy-Item '.env.example' '.env'; Write-Host 'Created .env with LOCAL demo credentials. Do not use these in production.' }
    & docker info *> $null
    if ($LASTEXITCODE -ne 0) { throw 'Start Docker Desktop and wait for the engine to be ready, then run this script again.' }
    if ($InfrastructureOnly) { & docker compose up -d mysql kafka }
    else {
        & docker compose build gateway
        if ($LASTEXITCODE -ne 0) { throw 'Application image build failed.' }
        & docker compose up --no-build -d
    }
    if ($LASTEXITCODE -ne 0) { throw 'Docker Compose did not start successfully. Read the output above.' }
    if (-not $InfrastructureOnly) { Write-Host 'Evently: http://localhost:4000  |  Health: http://localhost:4000/api/health' }
} finally { Pop-Location }
