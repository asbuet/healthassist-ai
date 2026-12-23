$ErrorActionPreference = "Stop"

Set-Location (Join-Path $PSScriptRoot "..")

function Set-SecureEnvironmentVariable {
    param(
        [string]$Name,
        [string]$Prompt
    )

    if (-not [Environment]::GetEnvironmentVariable(
        $Name, "Process")) {

        $secret = Read-Host $Prompt -AsSecureString

        $value = [System.Net.NetworkCredential]::new(
            "", $secret
        ).Password

        if ([string]::IsNullOrWhiteSpace($value)) {
            throw "$Name cannot be empty"
        }

        [Environment]::SetEnvironmentVariable(
            $Name, $value, "Process"
        )
    }
}

Set-SecureEnvironmentVariable `
    "OPENAI_API_KEY" "Enter OpenAI API key"

Set-SecureEnvironmentVariable `
    "POSTGRES_PASSWORD" "Enter PostgreSQL password"

Set-SecureEnvironmentVariable `
    "MCP_DEV_PASSWORD" "Enter MCP development password"

docker compose config --quiet

if ($LASTEXITCODE -ne 0) {
    throw "Invalid Docker Compose configuration"
}

docker compose up -d --no-build

if ($LASTEXITCODE -ne 0) {
    throw "HealthAssist AI startup failed"
}

docker compose ps

Write-Host ""
Write-Host "HealthAssist AI containers started."
Write-Host "API: http://127.0.0.1:8080/api/v1/agent/ask"
Write-Host "MCP: http://127.0.0.1:8080/mcp"
Write-Host "Monitoring: http://127.0.0.1:8080/actuator/health"