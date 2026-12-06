@echo off
cd /d "%~dp0"
call fabric\gradlew.bat -p forge-1.20.4 runClient --console=plain
pause
