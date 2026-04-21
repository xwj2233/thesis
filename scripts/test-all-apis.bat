@echo off
setlocal

set SCRIPT_DIR=%~dp0
powershell -ExecutionPolicy Bypass -File "%SCRIPT_DIR%test-all-apis.ps1"

echo.
echo Test run finished.
pause
