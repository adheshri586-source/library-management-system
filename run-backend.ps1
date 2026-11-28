# PowerShell script to run Spring Boot Backend
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# 1. Detect Maven if not in PATH
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $ideaMvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
    if (Test-Path $ideaMvn) {
        $env:PATH = "$ideaMvn;$env:PATH"
        Write-Host "[INFO] Added IntelliJ Maven to PATH: $ideaMvn" -ForegroundColor Cyan
    } else {
        # Search for any installed mvn.cmd in Program Files
        $foundMvn = Get-ChildItem "C:\Program Files" -Filter "mvn.cmd" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($foundMvn) {
            $mvnDir = $foundMvn.DirectoryName
            $env:PATH = "$mvnDir;$env:PATH"
            Write-Host "[INFO] Found Maven at: $mvnDir" -ForegroundColor Cyan
        } else {
            Write-Host "[ERROR] Maven ('mvn') was not found on your system." -ForegroundColor Red
            Write-Host "Please install it with: winget install Apache.Maven" -ForegroundColor Yellow
            Exit 1
        }
    }
}

# 2. Database credentials (defaults to root / empty unless already set in environment)
if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = "" }

Write-Host "=============================================" -ForegroundColor Green
Write-Host "Starting Library Backend (Spring Boot 8080)..." -ForegroundColor Green
Write-Host "DB User: $env:DB_USERNAME" -ForegroundColor Gray
Write-Host "=============================================" -ForegroundColor Green

Set-Location "$scriptDir\backend"
mvn spring-boot:run
