@echo off
cd /d "%~dp0"
for /d %%J in ("%~dp0.tools\jdk-21*") do set "JAVA_HOME=%%~fJ"
cd fabric
call gradlew.bat runClient --console=plain
pause
