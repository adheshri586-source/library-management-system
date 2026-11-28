@echo off
setlocal
set "IDEA_MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
if exist "%IDEA_MVN%" (
    set "PATH=%IDEA_MVN%;%PATH%"
)

if "%DB_USERNAME%"=="" set DB_USERNAME=root
if "%DB_PASSWORD%"=="" set DB_PASSWORD=

if exist "%~dp0pom.xml" (
    cd /d "%~dp0"
) else (
    cd /d "%~dp0backend"
)

echo [INFO] Starting Spring Boot Backend on http://localhost:8080 ...
call mvn spring-boot:run
pause
