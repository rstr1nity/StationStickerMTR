@echo off
cd /d "%~dp0fabric"
call gradlew.bat -p repro-1.20.4 runClient --console=plain
pause
