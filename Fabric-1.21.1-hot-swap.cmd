@echo off
cd /d "%~dp0"
for /d %%J in ("%~dp0.tools\jdk-21*") do set "JAVA_HOME=%%~fJ"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0fabric\tools\Start-HotSwap.ps1"
pause
