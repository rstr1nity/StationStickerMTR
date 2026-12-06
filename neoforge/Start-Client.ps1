$ErrorActionPreference='Stop'
$projectRoot=Split-Path $PSScriptRoot -Parent
$bundledJava=Join-Path $projectRoot '.tools/jdk-21.0.13.1+2'
if(Test-Path -LiteralPath (Join-Path $bundledJava 'bin/java.exe')){$env:JAVA_HOME=$bundledJava}
Set-Location -LiteralPath $projectRoot
& ./fabric/gradlew.bat -p neoforge runClient --console=plain
exit $LASTEXITCODE