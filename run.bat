@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -File "BACKEND\scripts\run-kidstyle-local.ps1"
if errorlevel 1 pause
