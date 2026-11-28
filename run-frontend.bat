@echo off
setlocal
set "IDEA_MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin"
if exist "%IDEA_MVN%" (
    set "PATH=%IDEA_MVN%;%PATH%"
)

cd /d "%~dp0frontend"
echo [INFO] Starting JavaFX Desktop Application ...
call mvn javafx:run
pause
