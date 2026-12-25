param(
    [ValidateSet('Run', 'Verify', 'Bootstrap')]
    [string]$Action = 'Run',
    [int]$Port = 8080
)

$ErrorActionPreference = 'Stop'
$backendRoot = Split-Path -Parent $PSScriptRoot
$environmentFile = Join-Path $backendRoot '.env'
if (-not (Test-Path -LiteralPath $environmentFile)) {
    throw 'Create the backend/.env using .env.example and supply local database values first.'
}

# Read only the documented Compose keys as literal values. Never execute .env content.
$database = @{}
foreach ($line in [System.IO.File]::ReadAllLines($environmentFile)) {
    if ($line -match '^\s*(POSTGRES_DB|POSTGRES_USER|POSTGRES_PASSWORD|POSTGRES_PORT)=(.*)$') {
        $database[$Matches[1]] = $Matches[2].Trim()
    }
}
foreach ($key in @('POSTGRES_DB', 'POSTGRES_USER', 'POSTGRES_PASSWORD')) {
    if (-not $database[$key] -or $database[$key] -match '[<>]') {
        throw "Set a real local value for $key in backend/.env. Values will not be displayed."
    }
}
if ($database.POSTGRES_DB -notmatch '^[A-Za-z0-9_]+$') {
    throw 'This local helper requires a database name containing only letters, numbers and underscores.'
}
$databasePort = 5432
if ($database.POSTGRES_PORT) {
    if ($database.POSTGRES_PORT -notmatch '^\d+$') { throw 'POSTGRES_PORT must be a port number.' }
    $databasePort = [int]$database.POSTGRES_PORT
}
if ($databasePort -lt 1 -or $databasePort -gt 65535 -or $Port -lt 1 -or $Port -gt 65535) {
    throw 'Ports must be between 1 and 65535.'
}

$keys = @('DB_URL', 'DB_USERNAME', 'DB_PASSWORD', 'SPRING_PROFILES_ACTIVE', 'SERVER_PORT', 'RUN_DB_TESTS', 'MAVEN_USER_HOME')
$previous = @{}
foreach ($key in $keys) { $previous[$key] = [Environment]::GetEnvironmentVariable($key, 'Process') }
try {
    $env:DB_URL = "jdbc:postgresql://127.0.0.1:$databasePort/$($database.POSTGRES_DB)"
    $env:DB_USERNAME = $database.POSTGRES_USER
    $env:DB_PASSWORD = $database.POSTGRES_PASSWORD
    $env:SPRING_PROFILES_ACTIVE = 'local'
    $env:SERVER_PORT = "$Port"
    $env:MAVEN_USER_HOME = Join-Path $backendRoot '.m2'
    Push-Location $backendRoot
    try {
        if ($Action -eq 'Verify') {
            $env:RUN_DB_TESTS = 'true'
            & .\mvnw.cmd '-Dmaven.repo.local=.m2' --batch-mode --no-transfer-progress verify
        } elseif ($Action -eq 'Bootstrap') {
            $jar = Join-Path (Get-Location) 'target/management-0.1.0-SNAPSHOT.jar'
            if (-not (Test-Path -LiteralPath $jar)) { throw 'Run -Action Verify first to build the executable JAR.' }
            & java -jar $jar --app.bootstrap-admin=true
        } else {
            & .\mvnw.cmd '-Dmaven.repo.local=.m2' spring-boot:run
        }
        if ($LASTEXITCODE -ne 0) { throw 'Backend command failed; review the preceding output.' }
    } finally { Pop-Location }
} finally {
    foreach ($key in $keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key], 'Process') }
}
