# PowerShell script to run JavaFX Frontend
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# 1. Detect Maven if not in PATH
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $ideaMvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
    if (Test-Path $ideaMvn) {
        $env:PATH = "$ideaMvn;$env:PATH"
        Write-Host "[INFO] Added IntelliJ Maven to PATH: $ideaMvn" -ForegroundColor Cyan
    } else {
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

Write-Host "=============================================" -ForegroundColor Cyan
Write-Host "Starting Library Frontend (JavaFX Desktop)..." -ForegroundColor Cyan
Write-Host "Connecting to API at: http://localhost:8080/api" -ForegroundColor Gray
Write-Host "=============================================" -ForegroundColor Cyan

Set-Location "$scriptDir\frontend"
mvn javafx:run
