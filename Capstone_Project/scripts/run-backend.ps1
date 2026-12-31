$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
$processes = @()
try {
    if (Test-Path '.env') {
        foreach ($line in Get-Content '.env') {
            if ($line -match '^([A-Z_]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process') }
        }
    }
    & "$root\Backend\mvnw.cmd" '-B' 'package' '-DskipTests'
    if ($LASTEXITCODE -ne 0) { throw 'Java build failed.' }
    foreach ($name in @('auth-service','event-service','organizer-service','ticket-service','payment-service','checkin-service','notification-service','api-gateway')) {
        $jar = Join-Path $root "Backend\$name\target\$name-1.0.0.jar"
        $processes += Start-Process -FilePath 'java' -ArgumentList @('-Xms64m','-Xmx320m','-jar',"`"$jar`"") -NoNewWindow -PassThru
    }
    Write-Host 'Spring services starting. Gateway: http://localhost:4000. Ctrl+C stops this launcher.'
    Wait-Process -Id $processes.Id
} finally {
    foreach ($process in $processes) { if (-not $process.HasExited) { Stop-Process -Id $process.Id -ErrorAction SilentlyContinue } }
    Pop-Location
}
