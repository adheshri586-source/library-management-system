@echo off
setlocal
set "IDEA_MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
if exist "%IDEA_MVN%" (
    set "PATH=%IDEA_MVN%;%PATH%"
)

if exist "%~dp0pom.xml" (
    cd /d "%~dp0"
) else (
    cd /d "%~dp0frontend"
)

echo [INFO] Starting JavaFX Desktop Frontend ...
call mvn javafx:run
pause
