# Universal PowerShell script to run Spring Boot Backend
$ErrorActionPreference = "Stop"

# Detect Maven if not in PATH
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $ideaMvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
    if (Test-Path $ideaMvn) {
        $env:PATH = "$ideaMvn;$env:PATH"
    } else {
        $foundMvn = Get-ChildItem "C:\Program Files" -Filter "mvn.cmd" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($foundMvn) {
            $env:PATH = "$($foundMvn.DirectoryName);$env:PATH"
        }
    }
}

# Determine backend directory
$current = Get-Location
if (Test-Path "$current\pom.xml") {
    # We are already in backend directory
} elseif (Test-Path "$current\backend\pom.xml") {
    Set-Location "$current\backend"
} elseif (Test-Path "C:\Users\DELL\.gemini\antigravity\scratch\library-management-app\backend") {
    Set-Location "C:\Users\DELL\.gemini\antigravity\scratch\library-management-app\backend"
}

if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = "" }

Write-Host "=============================================" -ForegroundColor Green
Write-Host "Starting Library Backend (Spring Boot 8080)..." -ForegroundColor Green
Write-Host "DB User: $env:DB_USERNAME" -ForegroundColor Gray
Write-Host "Location: $(Get-Location)" -ForegroundColor Gray
Write-Host "=============================================" -ForegroundColor Green

mvn spring-boot:run
