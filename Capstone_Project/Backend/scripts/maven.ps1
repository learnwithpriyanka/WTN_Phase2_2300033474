$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$version = '3.9.16'
$homePath = Join-Path $root ".mvn\apache-maven-$version"
$executable = Join-Path $homePath 'bin\mvn.cmd'
if (-not (Test-Path $executable)) {
    $cache = Join-Path $root '.mvn'
    New-Item -ItemType Directory -Force -Path $cache | Out-Null
    $archive = Join-Path $cache "apache-maven-$version.zip"
    $url = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$version/apache-maven-$version-bin.zip"
    Write-Host "Downloading project-local Maven $version from Maven Central..."
    Invoke-WebRequest -Uri $url -OutFile $archive -UseBasicParsing
    $checksum = ((Invoke-WebRequest -Uri "$url.sha512" -UseBasicParsing).Content.Trim() -split '\s+')[0]
    if ((Get-FileHash -Path $archive -Algorithm SHA512).Hash.ToLowerInvariant() -ne $checksum.ToLowerInvariant()) {
        throw 'Maven download checksum mismatch.'
    }
    Expand-Archive -Path $archive -DestinationPath $cache -Force
}
& $executable '-f' (Join-Path $root 'pom.xml') @args
exit $LASTEXITCODE
