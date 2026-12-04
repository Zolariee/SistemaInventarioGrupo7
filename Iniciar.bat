@echo off
cd /d "%~dp0"
java -jar "dist\SistemaInventarioGrupo7.jar"
if errorlevel 1 pause
