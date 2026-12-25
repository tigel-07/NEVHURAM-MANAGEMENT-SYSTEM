param(
    [ValidateRange(1, 65535)] [int]$BackendPort = 8081,
    [ValidateRange(1, 65535)] [int]$FrontendPort = 5173
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Net.Http
$client = [System.Net.Http.HttpClient]::new()
$client.Timeout = [TimeSpan]::FromSeconds(10)
try {
    foreach ($origin in @("http://127.0.0.1:$BackendPort", "http://127.0.0.1:$FrontendPort")) {
        $health = $client.GetAsync("$origin/api/health").GetAwaiter().GetResult()
        try {
            $body = $health.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            if ([int]$health.StatusCode -ne 200 -or $health.Content.Headers.ContentType.MediaType -ne 'application/json') {
                throw "Health check failed at $origin (expected HTTP 200 JSON)."
            }
            if (($body | ConvertFrom-Json).status -ne 'UP') { throw "Unexpected health response at $origin." }
        } finally { $health.Dispose() }

        $denied = $client.GetAsync("$origin/api/clients").GetAwaiter().GetResult()
        try {
            $body = $denied.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            if ([int]$denied.StatusCode -ne 401 -or $denied.Content.Headers.ContentType.MediaType -ne 'application/problem+json') {
                throw "Business denial check failed at $origin (expected HTTP 401 problem JSON)."
            }
            if (($body | ConvertFrom-Json).status -ne 401) { throw "Unexpected denial response at $origin." }
        } finally { $denied.Dispose() }
        Write-Output "PASS: health and unimplemented business API denial at $origin"
    }

    $documentation = $client.GetAsync("http://127.0.0.1:$BackendPort/v3/api-docs").GetAwaiter().GetResult()
    try {
        $body = $documentation.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        if ([int]$documentation.StatusCode -ne 200) { throw 'Local OpenAPI endpoint did not return HTTP 200.' }
        $schema = $body | ConvertFrom-Json
        if (-not $schema.openapi -or -not $schema.paths.'/api/health') { throw 'Local OpenAPI schema is missing the health endpoint.' }
    } finally { $documentation.Dispose() }
    Write-Output 'PASS: local OpenAPI describes the health endpoint.'
    Write-Output 'HTTP foundation checks passed. Run Start-Backend.ps1 -Action Verify for database checks; browser layout requires separate inspection.'
} finally { $client.Dispose() }
