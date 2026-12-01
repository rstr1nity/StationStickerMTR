@echo off
cd /d "%~dp0fabric"
call gradlew.bat build --console=plain
if errorlevel 1 goto end
call gradlew.bat -p repro-1.20.4 runClient -Pfixed --console=plain
:end
pause
