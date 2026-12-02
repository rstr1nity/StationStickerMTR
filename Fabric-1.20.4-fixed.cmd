@echo off
cd /d "%~dp0fabric"
call gradlew.bat runClient -PtargetMinecraft=1.20.4 --console=plain
pause
