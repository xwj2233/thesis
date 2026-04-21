@echo off
setlocal

set SCRIPT_DIR=%~dp0
powershell -ExecutionPolicy Bypass -File "%SCRIPT_DIR%run-ui-smoke-test.ps1"

echo.
echo Frontend smoke test finished.
pause
