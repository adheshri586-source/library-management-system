# Universal PowerShell script to run JavaFX Frontend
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

# Determine frontend directory
$current = Get-Location
if (Test-Path "$current\pom.xml") {
    # We are already in frontend directory
} elseif (Test-Path "$current\frontend\pom.xml") {
    Set-Location "$current\frontend"
} elseif (Test-Path "C:\Users\DELL\.gemini\antigravity\scratch\library-management-app\frontend") {
    Set-Location "C:\Users\DELL\.gemini\antigravity\scratch\library-management-app\frontend"
}

Write-Host "=============================================" -ForegroundColor Cyan
Write-Host "Starting Library Frontend (JavaFX Desktop)..." -ForegroundColor Cyan
Write-Host "Connecting to API at: http://localhost:8080/api" -ForegroundColor Gray
Write-Host "Location: $(Get-Location)" -ForegroundColor Gray
Write-Host "=============================================" -ForegroundColor Cyan

mvn javafx:run
